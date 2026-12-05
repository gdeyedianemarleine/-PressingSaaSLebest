package com.example.core.database

import com.example.core.network.CloudLaundryOrder
import com.example.core.network.LaundryOrderCloudGateway
import com.example.core.network.OperationType
import com.example.core.network.handleFirestoreError
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed interface LaundryCloudSyncState {
    data object LocalOnly : LaundryCloudSyncState
    data object Syncing : LaundryCloudSyncState
    data class Synced(val syncedCount: Int, val lastSyncedAtMs: Long) : LaundryCloudSyncState
    data class Error(val message: String) : LaundryCloudSyncState
}

class LaundryOrdersRepository(
    private val laundryOrderDao: LaundryOrderDao,
    private val cloudGateway: LaundryOrderCloudGateway? = null
) {
    private val pendingDeletedCloudIds: MutableSet<String> =
        java.util.Collections.synchronizedSet(mutableSetOf())

    fun observeAllOrders(): Flow<List<LaundryOrderEntity>> = laundryOrderDao.observeAllOrders()

    fun observeOrdersForUser(userId: String): Flow<List<LaundryOrderEntity>> =
        if (userId.isBlank()) {
            laundryOrderDao.observeAllOrders()
        } else {
            laundryOrderDao.observeOrdersForUser(userId)
        }

    fun observeOrdersByStatus(status: LaundryOrderStatus): Flow<List<LaundryOrderEntity>> =
        laundryOrderDao.observeOrdersByStatus(status.name)

    suspend fun getOrderById(orderId: Long): LaundryOrderEntity? =
        laundryOrderDao.getOrderById(orderId)

    /**
     * Subscribes to the user's cloud laundry orders in Firestore and reconciles
     * remote updates from other devices directly into the local Room database.
     */
    fun observeAndSyncFromCloud(userId: String): Flow<LaundryCloudSyncState> {
        val gateway = cloudGateway
        if (gateway == null || userId.isBlank()) {
            return flowOf(LaundryCloudSyncState.LocalOnly)
        }
        val path = "users/$userId/laundryOrders"
        return gateway.observeUserOrders(userId)
            .map<List<CloudLaundryOrder>, LaundryCloudSyncState> { cloudOrders ->
                reconcileCloudSnapshot(userId, cloudOrders)
                LaundryCloudSyncState.Synced(
                    syncedCount = cloudOrders.size,
                    lastSyncedAtMs = System.currentTimeMillis()
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (error is CancellationException && firestoreError == null) {
                    throw error
                }
                val root = firestoreError ?: error
                handleFirestoreError(root, OperationType.LIST, path)
                emit(
                    LaundryCloudSyncState.Error(
                        root.localizedMessage ?: "Erreur de synchronisation cloud."
                    )
                )
            }
    }

    /**
     * Uploads any local-only or failed orders to Firestore for the signed-in Google user.
     */
    suspend fun pushPendingLocalOrders(userId: String): Result<Int> {
        val gateway = cloudGateway ?: return Result.success(0)
        if (userId.isBlank()) return Result.success(0)

        var syncedCount = 0
        var lastError: Throwable? = null
        val pending = laundryOrderDao.getPendingSyncOrders(userId)
        for (order in pending) {
            val cloudId = order.cloudId.ifBlank { newCloudOrderId() }
            val now = System.currentTimeMillis()
            val prepared = order.copy(
                cloudId = cloudId,
                userId = userId,
                syncState = LaundryOrderSyncState.SYNCING.name,
                updatedAtMs = now
            )
            laundryOrderDao.updateSyncMetadata(
                orderId = order.id,
                cloudId = cloudId,
                userId = userId,
                syncState = LaundryOrderSyncState.SYNCING.name,
                updatedAtMs = now
            )

            val result = if (order.cloudId.isNotBlank() && order.userId == userId) {
                val updateRes = gateway.updateCloudOrderStatus(
                    userId = userId,
                    cloudId = cloudId,
                    status = LaundryOrderStatus.fromRaw(order.status)
                )
                if (updateRes.isSuccess) updateRes else gateway.createCloudOrder(userId, cloudId, prepared)
            } else {
                gateway.createCloudOrder(userId, cloudId, prepared)
            }

            if (result.isSuccess) {
                laundryOrderDao.updateSyncMetadata(
                    orderId = order.id,
                    cloudId = cloudId,
                    userId = userId,
                    syncState = LaundryOrderSyncState.SYNCED.name,
                    updatedAtMs = System.currentTimeMillis()
                )
                syncedCount++
            } else {
                lastError = result.exceptionOrNull()
                laundryOrderDao.updateSyncMetadata(
                    orderId = order.id,
                    cloudId = cloudId,
                    userId = userId,
                    syncState = LaundryOrderSyncState.SYNC_ERROR.name,
                    updatedAtMs = System.currentTimeMillis()
                )
            }
        }
        return if (lastError != null && syncedCount == 0) {
            Result.failure(lastError)
        } else {
            Result.success(syncedCount)
        }
    }

    suspend fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        serviceNames: List<String>,
        serviceIds: List<String>,
        priceXof: Long,
        notes: String = "",
        status: LaundryOrderStatus = LaundryOrderStatus.PENDING,
        userId: String = "",
        nowMs: Long = System.currentTimeMillis()
    ): Long {
        val gateway = cloudGateway
        val canSync = gateway != null && userId.isNotBlank()
        val cloudId = if (canSync) newCloudOrderId() else ""
        val initialSyncState = if (canSync) {
            LaundryOrderSyncState.SYNCING.name
        } else {
            LaundryOrderSyncState.LOCAL_ONLY.name
        }

        val entity = LaundryOrderEntity(
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            customerAddress = customerAddress.trim(),
            servicesSummary = serviceNames.joinToString(" • "),
            serviceIdsCsv = serviceIds.joinToString(","),
            status = status.name,
            priceXof = priceXof.coerceAtLeast(0L),
            notes = notes.trim(),
            createdAtMs = nowMs,
            updatedAtMs = nowMs,
            cloudId = cloudId,
            userId = userId,
            syncState = initialSyncState
        )
        val localId = laundryOrderDao.insertOrder(entity)

        if (canSync) {
            val uploadResult = gateway.createCloudOrder(
                userId = userId,
                cloudId = cloudId,
                entity = entity.copy(id = localId)
            )
            val finalState = if (uploadResult.isSuccess) {
                LaundryOrderSyncState.SYNCED.name
            } else {
                LaundryOrderSyncState.SYNC_ERROR.name
            }
            laundryOrderDao.updateSyncMetadata(
                orderId = localId,
                cloudId = cloudId,
                userId = userId,
                syncState = finalState,
                updatedAtMs = System.currentTimeMillis()
            )
        }
        return localId
    }

    suspend fun updateOrder(order: LaundryOrderEntity) {
        laundryOrderDao.updateOrder(order.copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun updateOrderStatus(
        orderId: Long,
        status: LaundryOrderStatus,
        userId: String = "",
        nowMs: Long = System.currentTimeMillis()
    ) {
        val existing = laundryOrderDao.getOrderById(orderId)
        val gateway = cloudGateway
        val effectiveUid = userId.ifBlank { existing?.userId.orEmpty() }
        val canSync = gateway != null && effectiveUid.isNotBlank()

        if (!canSync || existing == null) {
            laundryOrderDao.updateOrderStatus(
                orderId = orderId,
                status = status.name,
                updatedAtMs = nowMs
            )
            return
        }

        val cloudId = existing.cloudId.ifBlank { newCloudOrderId() }
        laundryOrderDao.updateOrderStatusAndSync(
            orderId = orderId,
            status = status.name,
            syncState = LaundryOrderSyncState.SYNCING.name,
            updatedAtMs = nowMs
        )
        val updatedEntity = existing.copy(
            status = status.name,
            cloudId = cloudId,
            userId = effectiveUid,
            updatedAtMs = nowMs
        )
        val cloudResult = if (existing.cloudId.isNotBlank()) {
            gateway.updateCloudOrderStatus(effectiveUid, cloudId, status)
        } else {
            gateway.createCloudOrder(effectiveUid, cloudId, updatedEntity)
        }
        laundryOrderDao.updateSyncMetadata(
            orderId = orderId,
            cloudId = cloudId,
            userId = effectiveUid,
            syncState = if (cloudResult.isSuccess) {
                LaundryOrderSyncState.SYNCED.name
            } else {
                LaundryOrderSyncState.SYNC_ERROR.name
            },
            updatedAtMs = System.currentTimeMillis()
        )
    }

    suspend fun deleteOrder(orderId: Long, userId: String = "") {
        val existing = laundryOrderDao.getOrderById(orderId)
        val cloudId = existing?.cloudId.orEmpty()
        if (cloudId.isNotBlank()) {
            pendingDeletedCloudIds += cloudId
        }
        laundryOrderDao.deleteOrderById(orderId)
        val gateway = cloudGateway
        val effectiveUid = userId.ifBlank { existing?.userId.orEmpty() }
        if (gateway != null && effectiveUid.isNotBlank() && cloudId.isNotBlank()) {
            gateway.deleteCloudOrder(effectiveUid, cloudId)
        }
    }

    private suspend fun reconcileCloudSnapshot(
        userId: String,
        cloudOrders: List<CloudLaundryOrder>
    ) {
        val incomingCloudIds = mutableSetOf<String>()
        for (remote in cloudOrders) {
            if (remote.id.isBlank()) continue
            if (remote.id in pendingDeletedCloudIds) continue
            incomingCloudIds += remote.id
            val local = laundryOrderDao.getOrderByCloudId(userId, remote.id)
            val createdMs = remote.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            val updatedMs = remote.updatedAt?.toDate()?.time ?: createdMs
            val remoteStatus = LaundryOrderStatus.fromRaw(remote.status).name
            val serviceIdsCsv = remote.serviceIds.joinToString(",")

            if (local == null) {
                laundryOrderDao.insertOrder(
                    LaundryOrderEntity(
                        customerName = remote.customerName,
                        customerPhone = remote.customerPhone,
                        customerAddress = remote.customerAddress,
                        servicesSummary = remote.servicesSummary,
                        serviceIdsCsv = serviceIdsCsv,
                        status = remoteStatus,
                        priceXof = remote.priceXof.coerceAtLeast(0L),
                        notes = remote.notes,
                        createdAtMs = createdMs,
                        updatedAtMs = updatedMs,
                        cloudId = remote.id,
                        userId = userId,
                        syncState = LaundryOrderSyncState.SYNCED.name
                    )
                )
            } else if (local.syncState == LaundryOrderSyncState.SYNCED.name) {
                laundryOrderDao.updateOrder(
                    local.copy(
                        customerName = remote.customerName,
                        customerPhone = remote.customerPhone,
                        customerAddress = remote.customerAddress,
                        servicesSummary = remote.servicesSummary,
                        serviceIdsCsv = serviceIdsCsv,
                        status = remoteStatus,
                        priceXof = remote.priceXof.coerceAtLeast(0L),
                        notes = remote.notes,
                        updatedAtMs = updatedMs,
                        syncState = LaundryOrderSyncState.SYNCED.name
                    )
                )
            }
        }

        // Clear deletion tombstones once confirmed absent from remote snapshot
        val remoteIdsSet = cloudOrders.mapTo(mutableSetOf()) { it.id }
        pendingDeletedCloudIds.removeAll { it !in remoteIdsSet }

        // Remove local synced orders that were deleted on another device
        val localSynced = laundryOrderDao.getSyncedOrdersForUser(userId)
        for (item in localSynced) {
            if (item.cloudId.isNotBlank() && item.cloudId !in incomingCloudIds) {
                laundryOrderDao.deleteOrderById(item.id)
            }
        }
    }

    private fun newCloudOrderId(): String =
        "lo_${UUID.randomUUID().toString().replace("-", "")}"
}
