package com.example.core.network

import androidx.annotation.Keep
import com.example.core.database.LaundryOrderEntity
import com.example.core.database.LaundryOrderStatus
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudLaundryOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val servicesSummary: String = "",
    val serviceIds: List<String> = emptyList(),
    val status: String = LaundryOrderStatus.PENDING.name,
    val priceXof: Long = 0L,
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

interface LaundryOrderCloudGateway {
    fun observeUserOrders(userId: String): Flow<List<CloudLaundryOrder>>
    suspend fun createCloudOrder(userId: String, cloudId: String, entity: LaundryOrderEntity): Result<Unit>
    suspend fun updateCloudOrderStatus(userId: String, cloudId: String, status: LaundryOrderStatus): Result<Unit>
    suspend fun deleteCloudOrder(userId: String, cloudId: String): Result<Unit>
}

class FirestoreLaundryOrderCloudGateway(
    private val firestore: FirebaseFirestore
) : LaundryOrderCloudGateway {

    private fun collectionPath(userId: String): String = "users/$userId/laundryOrders"

    private fun ordersCollection(userId: String) =
        firestore.collection("users").document(userId).collection("laundryOrders")

    override fun observeUserOrders(userId: String): Flow<List<CloudLaundryOrder>> {
        require(userId.isNotBlank()) { "Authenticated userId is required for cloud order sync." }
        return ordersCollection(userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudLaundryOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
    }

    override suspend fun createCloudOrder(
        userId: String,
        cloudId: String,
        entity: LaundryOrderEntity
    ): Result<Unit> {
        val path = "${collectionPath(userId)}/$cloudId"
        return try {
            require(userId.isNotBlank()) { "Authentication required before cloud sync." }
            require(cloudId.isNotBlank()) { "Cloud order document ID is required." }

            val serviceIds = entity.serviceIdsCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .take(20)
                .ifEmpty { listOf("washing") }

            val payload = linkedMapOf<String, Any>(
                "userId" to userId,
                "customerName" to entity.customerName.trim().take(120).ifEmpty { "Client" },
                "servicesSummary" to entity.servicesSummary.trim().take(400).ifEmpty { "Lavage" },
                "serviceIds" to serviceIds,
                "status" to LaundryOrderStatus.fromRaw(entity.status).name,
                "priceXof" to entity.priceXof.coerceIn(0L, 1_000_000_000L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (entity.customerPhone.isNotBlank()) {
                payload["customerPhone"] = entity.customerPhone.trim().take(40)
            }
            if (entity.customerAddress.isNotBlank()) {
                payload["customerAddress"] = entity.customerAddress.trim().take(250)
            }
            if (entity.notes.isNotBlank()) {
                payload["notes"] = entity.notes.trim().take(500)
            }

            ordersCollection(userId).document(cloudId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateCloudOrderStatus(
        userId: String,
        cloudId: String,
        status: LaundryOrderStatus
    ): Result<Unit> {
        val path = "${collectionPath(userId)}/$cloudId"
        return try {
            require(userId.isNotBlank()) { "Authentication required before cloud update." }
            require(cloudId.isNotBlank()) { "Cloud order document ID is required." }
            val updates = mapOf<String, Any>(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ordersCollection(userId).document(cloudId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteCloudOrder(userId: String, cloudId: String): Result<Unit> {
        val path = "${collectionPath(userId)}/$cloudId"
        return try {
            require(userId.isNotBlank()) { "Authentication required before cloud delete." }
            require(cloudId.isNotBlank()) { "Cloud order document ID is required." }
            ordersCollection(userId).document(cloudId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
