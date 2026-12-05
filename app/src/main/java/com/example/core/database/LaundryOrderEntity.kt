package com.example.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

enum class LaundryOrderStatus(val labelFr: String) {
    PENDING("En attente"),
    IN_PROGRESS("En cours"),
    READY("Prête"),
    DELIVERED("Livrée"),
    CANCELLED("Annulée");

    fun nextStatus(): LaundryOrderStatus? = when (this) {
        PENDING -> IN_PROGRESS
        IN_PROGRESS -> READY
        READY -> DELIVERED
        DELIVERED, CANCELLED -> null
    }

    fun nextActionLabel(): String? = when (this) {
        PENDING -> "Démarrer"
        IN_PROGRESS -> "Marquer prête"
        READY -> "Marquer livrée"
        DELIVERED, CANCELLED -> null
    }

    companion object {
        fun fromRaw(raw: String): LaundryOrderStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class LaundryOrderSyncState(val labelFr: String) {
    LOCAL_ONLY("Local"),
    SYNCING("Synchronisation..."),
    SYNCED("Synchronisé"),
    SYNC_ERROR("En attente");

    companion object {
        fun fromRaw(raw: String): LaundryOrderSyncState =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LOCAL_ONLY
    }
}

@Entity(tableName = "orders")
data class LaundryOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String = "",
    val servicesSummary: String,
    val serviceIdsCsv: String,
    val status: String = LaundryOrderStatus.PENDING.name,
    val priceXof: Long,
    val notes: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val cloudId: String = "",
    val userId: String = "",
    val syncState: String = LaundryOrderSyncState.LOCAL_ONLY.name
)

@Dao
interface LaundryOrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMs DESC, id DESC")
    fun observeAllOrders(): Flow<List<LaundryOrderEntity>>

    @Query("SELECT * FROM orders WHERE userId = :userId OR userId = '' ORDER BY createdAtMs DESC, id DESC")
    fun observeOrdersForUser(userId: String): Flow<List<LaundryOrderEntity>>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAtMs DESC, id DESC")
    fun observeOrdersByStatus(status: String): Flow<List<LaundryOrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): LaundryOrderEntity?

    @Query("SELECT * FROM orders WHERE cloudId = :cloudId AND userId = :userId LIMIT 1")
    suspend fun getOrderByCloudId(userId: String, cloudId: String): LaundryOrderEntity?

    @Query("SELECT * FROM orders WHERE (userId = :userId OR userId = '') AND syncState != 'SYNCED' ORDER BY createdAtMs ASC")
    suspend fun getPendingSyncOrders(userId: String): List<LaundryOrderEntity>

    @Query("SELECT * FROM orders WHERE userId = :userId AND syncState = 'SYNCED'")
    suspend fun getSyncedOrdersForUser(userId: String): List<LaundryOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: LaundryOrderEntity): Long

    @Update
    suspend fun updateOrder(order: LaundryOrderEntity)

    @Query("UPDATE orders SET status = :status, syncState = :syncState, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun updateOrderStatusAndSync(orderId: Long, status: String, syncState: String, updatedAtMs: Long)

    @Query("UPDATE orders SET status = :status, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String, updatedAtMs: Long)

    @Query("UPDATE orders SET cloudId = :cloudId, userId = :userId, syncState = :syncState, updatedAtMs = :updatedAtMs WHERE id = :orderId")
    suspend fun updateSyncMetadata(
        orderId: Long,
        cloudId: String,
        userId: String,
        syncState: String,
        updatedAtMs: Long
    )

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)
}
