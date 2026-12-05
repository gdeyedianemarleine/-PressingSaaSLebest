package com.example.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "order_drafts")
data class OrderDraftEntity(
    @PrimaryKey val id: String,
    val tenantId: String,
    val agencyId: String,
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val itemsJson: String,
    val express: Boolean,
    val discountXof: Long,
    val deliveryFeeXof: Long,
    val paidXof: Long,
    val notes: String,
    val updatedAtMs: Long
)

@Entity(tableName = "sync_operations")
data class SyncOperationEntity(
    @PrimaryKey val operationId: String,
    val tenantId: String,
    val entityType: String,
    val payloadJson: String,
    val state: String, // PENDING, SYNCED, CONFLICT, FAILED
    val attempts: Int,
    val lastError: String,
    val createdAtMs: Long
)

@Entity(tableName = "local_photos")
data class LocalPhotoEntity(
    @PrimaryKey val id: String,
    val tenantId: String,
    val orderId: String,
    val garmentCode: String,
    val localUri: String,
    val phase: String, // BEFORE, AFTER
    val annotationNote: String,
    val uploadState: String, // QUEUED, SYNCED
    val createdAtMs: Long
)

@Dao
interface PressingLocalDao {
    @Query("SELECT * FROM order_drafts WHERE tenantId = :tenantId ORDER BY updatedAtMs DESC")
    fun observeDrafts(tenantId: String): Flow<List<OrderDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: OrderDraftEntity)

    @Query("DELETE FROM order_drafts WHERE id = :id")
    suspend fun deleteDraft(id: String)

    @Query("SELECT * FROM sync_operations WHERE tenantId = :tenantId ORDER BY createdAtMs DESC")
    fun observeSyncOperations(tenantId: String): Flow<List<SyncOperationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncOperation(op: SyncOperationEntity)

    @Query("UPDATE sync_operations SET state = :state, attempts = attempts + 1, lastError = :lastError WHERE operationId = :operationId")
    suspend fun updateSyncOperationState(operationId: String, state: String, lastError: String)

    @Query("DELETE FROM sync_operations WHERE operationId = :operationId")
    suspend fun deleteSyncOperation(operationId: String)

    @Query("SELECT * FROM local_photos WHERE tenantId = :tenantId ORDER BY createdAtMs DESC")
    fun observeLocalPhotos(tenantId: String): Flow<List<LocalPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalPhoto(photo: LocalPhotoEntity)

    @Query("UPDATE local_photos SET uploadState = :uploadState WHERE id = :id")
    suspend fun updateLocalPhotoState(id: String, uploadState: String)
}

@Database(
    entities = [
        OrderDraftEntity::class,
        SyncOperationEntity::class,
        LocalPhotoEntity::class,
        LaundryOrderEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PressingLocalDatabase : RoomDatabase() {
    abstract fun localDao(): PressingLocalDao
    abstract fun laundryOrderDao(): LaundryOrderDao

    companion object {
        @Volatile
        private var INSTANCE: PressingLocalDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `orders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `customerPhone` TEXT NOT NULL,
                        `customerAddress` TEXT NOT NULL,
                        `servicesSummary` TEXT NOT NULL,
                        `serviceIdsCsv` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `priceXof` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `orders` ADD COLUMN `cloudId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `orders` ADD COLUMN `userId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `orders` ADD COLUMN `syncState` TEXT NOT NULL DEFAULT 'LOCAL_ONLY'")
            }
        }

        fun getInstance(context: Context): PressingLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PressingLocalDatabase::class.java,
                    "pressing_pro_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
