package com.example.core.network

import android.util.Log
import com.example.core.accounting.SyscohadaEngine
import com.example.core.database.LocalPhotoEntity
import com.example.core.database.OrderDraftEntity
import com.example.core.database.PressingLocalDatabase
import com.example.core.database.SyncOperationEntity
import com.example.core.model.Agency
import com.example.core.model.CatalogItem
import com.example.core.model.Customer
import com.example.core.model.Garment
import com.example.core.model.GarmentStage
import com.example.core.model.Membership
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.OrderStatus
import com.example.core.model.PaymentStatus
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.Tenant
import com.example.core.model.TenantLink
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.serverTimestampMap
import com.example.core.security.RbacGuard
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed class RepoResource<out T> {
    data object Loading : RepoResource<Nothing>()
    data class Success<T>(val data: T) : RepoResource<T>()
    data class Error(val message: String) : RepoResource<Nothing>()
}

data class OrderLineDraftInput(
    val catalogItemId: String,
    val articleName: String,
    val serviceType: String,
    val quantity: Long,
    val unitPriceXof: Long,
    val supplementsXof: Long,
    val color: String = "",
    val brand: String = "",
    val size: String = "",
    val material: String = "",
    val initialState: String = "Bon état",
    val accessories: String = "",
    val stainsNote: String = "",
    val tearsNote: String = "",
    val specialInstructions: String = "",
    val beforePhotoUri: String = ""
)

class PressingRepository(
    private val firestore: FirebaseFirestore,
    private val localDb: PressingLocalDatabase
) {
    private val localDao = localDb.localDao()

    private fun <T> observeTenantCollection(
        tenantId: String,
        collection: String,
        uid: String,
        includeAllForSuperAdmin: Boolean = false,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<RepoResource<List<T>>> {
        val path = "tenants/$tenantId/$collection"
        val baseRef = firestore.collection("tenants").document(tenantId).collection(collection)
        val query = if (includeAllForSuperAdmin) baseRef else baseRef.whereArrayContains("memberUids", uid)
        return query
            .snapshots()
            .map<_, RepoResource<List<T>>> { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        mapper(doc)
                    } catch (e: Exception) {
                        Log.e("PressingRepo", "Mapping error in $path/${doc.id}", e)
                        null
                    }
                }
                RepoResource.Success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val jsonErr = handleFirestoreError(e, OperationType.LIST, path)
                emit(RepoResource.Error(jsonErr))
            }
    }

    fun observeUserProfile(uid: String): Flow<RepoResource<UserProfile?>> =
        firestore.collection("users").document(uid)
            .snapshots()
            .map<_, RepoResource<UserProfile?>> { snap ->
                val profile = if (snap.exists()) snap.toObject(UserProfile::class.java) else null
                RepoResource.Success(profile)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.GET, "users/$uid")))
            }

    fun observeTenantLinks(uid: String): Flow<RepoResource<List<TenantLink>>> =
        firestore.collection("users").document(uid).collection("tenantLinks")
            .snapshots()
            .map<_, RepoResource<List<TenantLink>>> { snap ->
                RepoResource.Success(snap.documents.mapNotNull { it.toObject(TenantLink::class.java) })
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.LIST, "users/$uid/tenantLinks")))
            }

    fun observeTenant(tenantId: String): Flow<RepoResource<Tenant?>> =
        firestore.collection("tenants").document(tenantId)
            .snapshots()
            .map<_, RepoResource<Tenant?>> { snap ->
                RepoResource.Success(if (snap.exists()) snap.toObject(Tenant::class.java) else null)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.GET, "tenants/$tenantId")))
            }

    fun observeAgencies(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "agencies", uid, includeAllForSuperAdmin) { it.toObject(Agency::class.java) }

    fun observeMemberships(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "memberships", uid, includeAllForSuperAdmin) { it.toObject(Membership::class.java) }

    fun observeCustomers(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "customers", uid, includeAllForSuperAdmin) { it.toObject(Customer::class.java) }

    fun observeCatalogItems(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "catalogItems", uid, includeAllForSuperAdmin) { it.toObject(CatalogItem::class.java) }

    fun observeOrders(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "orders", uid, includeAllForSuperAdmin) { it.toObject(Order::class.java) }

    fun observeOrderLines(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "orderLines", uid, includeAllForSuperAdmin) { it.toObject(OrderLine::class.java) }

    fun observeGarments(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "garments", uid, includeAllForSuperAdmin) { it.toObject(Garment::class.java) }

    fun observeLocalDrafts(tenantId: String): Flow<List<OrderDraftEntity>> =
        localDao.observeDrafts(tenantId)

    fun observeSyncOperations(tenantId: String): Flow<List<SyncOperationEntity>> =
        localDao.observeSyncOperations(tenantId)

    fun observeLocalPhotos(tenantId: String): Flow<List<LocalPhotoEntity>> =
        localDao.observeLocalPhotos(tenantId)

    suspend fun ensureUserProfile(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> = runSafeWrite(OperationType.WRITE, "users/$uid") {
        val ref = firestore.collection("users").document(uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            ref.set(
                serverTimestampMap(
                    "uid" to uid,
                    "displayName" to displayName.ifBlank { "Utilisateur Pressing Pro" }.take(100),
                    "email" to email.take(160),
                    "activeTenantId" to "",
                    "activeAgencyId" to "",
                    "biometricLockEnabled" to false,
                    "darkModePref" to "system",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateUserPreferences(
        uid: String,
        biometricLockEnabled: Boolean? = null,
        darkModePref: String? = null,
        activeTenantId: String? = null,
        activeAgencyId: String? = null
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "users/$uid") {
        val updates = serverTimestampMap(
            "biometricLockEnabled" to biometricLockEnabled,
            "darkModePref" to darkModePref,
            "activeTenantId" to activeTenantId,
            "activeAgencyId" to activeAgencyId,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid).update(updates).await()
    }

    suspend fun createTenantWithDefaults(
        uid: String,
        ownerName: String,
        ownerEmail: String,
        companyName: String,
        agencyName: String,
        address: String,
        phone: String,
        taxRatePercent: Double,
        receiptPrefix: String,
        defaultDelayHours: Long,
        confirmCatalogImmediately: Boolean
    ): Result<Pair<String, String>> = runSafeWrite(OperationType.CREATE, "tenants") {
        val tenantId = "ten_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val agencyId = "ag_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val cleanPrefix = receiptPrefix.trim().ifBlank { "PP-" }.take(16)
        val cleanOwnerName = ownerName.trim().ifBlank { "Propriétaire" }.take(100)
        val cleanCompany = companyName.trim().take(120)
        val cleanAgency = agencyName.trim().ifBlank { "Agence Principale" }.take(120)
        val members = listOf(uid)
        val initialRole = if (RbacGuard.isDefaultSuperAdminEmail(ownerEmail)) UserRole.SUPER_ADMIN else UserRole.OWNER

        // Batch 1: Core tenant, membership, link, agency, user profile pointer
        val batch1 = firestore.batch()
        val tenantRef = firestore.collection("tenants").document(tenantId)
        batch1.set(
            tenantRef,
            serverTimestampMap(
                "ownerUid" to uid,
                "name" to cleanCompany,
                "legalName" to cleanCompany,
                "address" to address.trim().take(250),
                "phone" to phone.trim().take(40),
                "currency" to "XOF",
                "timezone" to "Africa/Abidjan",
                "taxRatePercent" to taxRatePercent.coerceIn(0.0, 50.0),
                "receiptPrefix" to cleanPrefix,
                "defaultDelayHours" to defaultDelayHours.coerceIn(1L, 720L),
                "subscriptionPlan" to SaasPlanDefaults.PLAN_8000_CODE,
                "status" to "ACTIVE",
                "catalogConfirmed" to confirmCatalogImmediately,
                "photoRetentionDays" to 365L,
                "enabledModules" to com.example.core.model.FeatureModule.entries.map { it.code },
                "memberUids" to members,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val memberRef = tenantRef.collection("memberships").document(uid)
        batch1.set(
            memberRef,
            serverTimestampMap(
                "tenantId" to tenantId,
                "uid" to uid,
                "email" to ownerEmail.take(160),
                "displayName" to cleanOwnerName,
                "roleId" to initialRole.name,
                "agencyIds" to listOf(agencyId),
                "active" to true,
                "memberUids" to members,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val linkRef = firestore.collection("users").document(uid).collection("tenantLinks").document(tenantId)
        batch1.set(
            linkRef,
            serverTimestampMap(
                "userId" to uid,
                "tenantId" to tenantId,
                "tenantName" to cleanCompany,
                "roleId" to initialRole.name,
                "agencyIds" to listOf(agencyId),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val agencyRef = tenantRef.collection("agencies").document(agencyId)
        batch1.set(
            agencyRef,
            serverTimestampMap(
                "tenantId" to tenantId,
                "name" to cleanAgency,
                "address" to address.trim().take(250),
                "phone" to phone.trim().take(40),
                "openingHours" to "",
                "active" to true,
                "memberUids" to members,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val userRef = firestore.collection("users").document(uid)
        val userSnap = userRef.get().await()
        if (!userSnap.exists()) {
            batch1.set(
                userRef,
                serverTimestampMap(
                    "uid" to uid,
                    "displayName" to cleanOwnerName,
                    "email" to ownerEmail.take(160),
                    "activeTenantId" to tenantId,
                    "activeAgencyId" to agencyId,
                    "biometricLockEnabled" to false,
                    "darkModePref" to "system",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            batch1.update(
                userRef,
                serverTimestampMap(
                    "activeTenantId" to tenantId,
                    "activeAgencyId" to agencyId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch1.commit().await()

        // Batch 2: Initialize SYSCOHADA chart of accounts, owner profile record, and creation audit event
        val batch2 = firestore.batch()

        SyscohadaEngine.defaultAccounts.forEach { acc ->
            batch2.set(
                tenantRef.collection("accounts").document("acc_${acc.code}"),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "code" to acc.code,
                    "label" to acc.label,
                    "accountType" to acc.type,
                    "active" to true,
                    "memberUids" to members,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch2.set(
            tenantRef.collection("employees").document("emp_${uid.take(16)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "name" to cleanOwnerName,
                "phone" to phone.trim().take(30),
                "roleId" to UserRole.OWNER.name,
                "schedule" to "",
                "presentToday" to true,
                "lastCheckInText" to "Initialisation",
                "tasksCompleted" to 0L,
                "absencesCount" to 0L,
                "leaveDays" to 0L,
                "bonusXof" to 0L,
                "memberUids" to members,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch2.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "TENANT_CREATED",
                "entityType" to "tenant",
                "entityId" to tenantId,
                "summary" to "Création pressing $cleanCompany & agence $cleanAgency",
                "memberUids" to members,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch2.commit().await()
        tenantId to agencyId
    }

    suspend fun updateTenantSettings(
        tenantId: String,
        uid: String,
        name: String,
        address: String,
        phone: String,
        taxRatePercent: Double,
        receiptPrefix: String,
        defaultDelayHours: Long,
        catalogConfirmed: Boolean,
        photoRetentionDays: Long,
        enabledModules: List<String>
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId") {
        firestore.collection("tenants").document(tenantId).update(
            serverTimestampMap(
                "name" to name.trim().take(120),
                "legalName" to name.trim().take(120),
                "address" to address.trim().take(250),
                "phone" to phone.trim().take(40),
                "taxRatePercent" to taxRatePercent.coerceIn(0.0, 50.0),
                "receiptPrefix" to receiptPrefix.trim().ifBlank { "PP-" }.take(16),
                "defaultDelayHours" to defaultDelayHours.coerceIn(1L, 720L),
                "catalogConfirmed" to catalogConfirmed,
                "photoRetentionDays" to photoRetentionDays.coerceIn(1L, 3650L),
                "enabledModules" to enabledModules.take(60),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun createAgency(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        name: String,
        address: String,
        phone: String,
        openingHours: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/agencies") {
        val id = "ag_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val safeMembers = (memberUids + uid).distinct().take(25)
        firestore.collection("tenants").document(tenantId).collection("agencies").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "name" to name.trim().take(120),
                    "address" to address.trim().take(250),
                    "phone" to phone.trim().take(40),
                    "openingHours" to openingHours.trim().take(120),
                    "active" to true,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun upsertMembershipAndMemberUids(
        tenantId: String,
        actorUid: String,
        targetUid: String,
        displayName: String,
        email: String,
        role: UserRole,
        agencyIds: List<String>,
        active: Boolean,
        currentMemberUids: List<String>
    ): Result<Unit> = runSafeWrite(OperationType.WRITE, "tenants/$tenantId/memberships/$targetUid") {
        val safeTarget = targetUid.trim()
        val updatedMembers = if (active) {
            (currentMemberUids + actorUid + safeTarget).distinct().take(25)
        } else {
            currentMemberUids.filter { it != safeTarget }.ifEmpty { listOf(actorUid) }
        }
        val docRef = firestore.collection("tenants").document(tenantId).collection("memberships").document(safeTarget)
        val snap = docRef.get().await()
        val batch = firestore.batch()
        if (!snap.exists()) {
            batch.set(
                docRef,
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "uid" to safeTarget,
                    "email" to email.trim().take(160),
                    "displayName" to displayName.trim().ifBlank { "Collaborateur" }.take(120),
                    "roleId" to role.name,
                    "agencyIds" to agencyIds.take(20),
                    "active" to active,
                    "memberUids" to updatedMembers,
                    "createdBy" to actorUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            batch.update(
                docRef,
                serverTimestampMap(
                    "displayName" to displayName.trim().take(120),
                    "email" to email.trim().take(160),
                    "roleId" to role.name,
                    "agencyIds" to agencyIds.take(20),
                    "active" to active,
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.update(
            firestore.collection("tenants").document(tenantId),
            serverTimestampMap(
                "memberUids" to updatedMembers,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun upsertCustomer(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        existingId: String?,
        name: String,
        phonePrimary: String,
        phoneSecondary: String,
        address: String,
        quarter: String,
        email: String,
        customerType: String,
        preferences: String,
        consentSms: Boolean,
        consentWhatsapp: Boolean,
        archived: Boolean = false
    ): Result<String> = runSafeWrite(OperationType.WRITE, "tenants/$tenantId/customers") {
        val safeMembers = (memberUids + uid).distinct().take(25)
        val id = existingId ?: "cust_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val ref = firestore.collection("tenants").document(tenantId).collection("customers").document(id)
        if (existingId == null) {
            ref.set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "name" to name.trim().take(120),
                    "phonePrimary" to phonePrimary.trim().take(30),
                    "phoneSecondary" to phoneSecondary.trim().take(30),
                    "address" to address.trim().take(250),
                    "quarter" to quarter.trim().take(80),
                    "email" to email.trim().take(160),
                    "customerType" to customerType,
                    "preferences" to preferences.trim().take(300),
                    "consentSms" to consentSms,
                    "consentWhatsapp" to consentWhatsapp,
                    "loyaltyPoints" to 0L,
                    "balanceDueXof" to 0L,
                    "claimsCount" to 0L,
                    "archived" to false,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.update(
                serverTimestampMap(
                    "name" to name.trim().take(120),
                    "phonePrimary" to phonePrimary.trim().take(30),
                    "phoneSecondary" to phoneSecondary.trim().take(30),
                    "address" to address.trim().take(250),
                    "quarter" to quarter.trim().take(80),
                    "email" to email.trim().take(160),
                    "customerType" to customerType,
                    "preferences" to preferences.trim().take(300),
                    "consentSms" to consentSms,
                    "consentWhatsapp" to consentWhatsapp,
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        id
    }

    suspend fun mergeCustomers(
        tenantId: String,
        uid: String,
        primary: Customer,
        duplicate: Customer
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/customers/${primary.id}") {
        val batch = firestore.batch()
        val col = firestore.collection("tenants").document(tenantId).collection("customers")
        batch.update(
            col.document(primary.id),
            serverTimestampMap(
                "phoneSecondary" to primary.phoneSecondary.ifBlank { duplicate.phonePrimary }.take(30),
                "loyaltyPoints" to (primary.loyaltyPoints + duplicate.loyaltyPoints).coerceAtMost(10_000_000L),
                "balanceDueXof" to (primary.balanceDueXof + duplicate.balanceDueXof).coerceAtMost(1_000_000_000L),
                "claimsCount" to (primary.claimsCount + duplicate.claimsCount).coerceAtMost(10_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            col.document(duplicate.id),
            serverTimestampMap(
                "archived" to true,
                "preferences" to "Fusionné vers ${primary.name} (${primary.phonePrimary})".take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun confirmAllCatalogItems(
        tenantId: String,
        items: List<CatalogItem>
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/catalogItems") {
        val batch = firestore.batch()
        val tenantRef = firestore.collection("tenants").document(tenantId)
        batch.update(
            tenantRef,
            serverTimestampMap(
                "catalogConfirmed" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        items.forEach { item ->
            batch.update(
                tenantRef.collection("catalogItems").document(item.id),
                serverTimestampMap(
                    "active" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun upsertCatalogItem(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        existing: CatalogItem?,
        name: String,
        category: String,
        pricingMode: String,
        washPriceXof: Long,
        ironPriceXof: Long,
        dryCleanPriceXof: Long,
        expressExtraXof: Long,
        stainExtraXof: Long,
        proPriceXof: Long,
        active: Boolean,
        imageKey: String = existing?.imageKey.orEmpty(),
        customPhotoUri: String = existing?.customPhotoUri.orEmpty()
    ): Result<String> = runSafeWrite(OperationType.WRITE, "tenants/$tenantId/catalogItems") {
        val safeMembers = (memberUids + uid).distinct().take(25)
        val id = existing?.id?.takeIf { it.isNotBlank() }
            ?: "cat_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val ref = firestore.collection("tenants").document(tenantId).collection("catalogItems").document(id)
        val cleanImageKey = imageKey.trim().take(80)
        val cleanPhotoUri = customPhotoUri.trim().take(500)
        if (existing == null) {
            ref.set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "name" to name.trim().take(100),
                    "category" to category.trim().take(60),
                    "pricingMode" to pricingMode,
                    "washPriceXof" to washPriceXof.coerceAtLeast(0L),
                    "ironPriceXof" to ironPriceXof.coerceAtLeast(0L),
                    "dryCleanPriceXof" to dryCleanPriceXof.coerceAtLeast(0L),
                    "expressExtraXof" to expressExtraXof.coerceAtLeast(0L),
                    "stainExtraXof" to stainExtraXof.coerceAtLeast(0L),
                    "proPriceXof" to proPriceXof.coerceAtLeast(0L),
                    "taxPercent" to 0.0,
                    "imageKey" to cleanImageKey,
                    "customPhotoUri" to cleanPhotoUri,
                    "active" to active,
                    "version" to 1L,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.update(
                serverTimestampMap(
                    "name" to name.trim().take(100),
                    "category" to category.trim().take(60),
                    "pricingMode" to pricingMode,
                    "washPriceXof" to washPriceXof.coerceAtLeast(0L),
                    "ironPriceXof" to ironPriceXof.coerceAtLeast(0L),
                    "dryCleanPriceXof" to dryCleanPriceXof.coerceAtLeast(0L),
                    "expressExtraXof" to expressExtraXof.coerceAtLeast(0L),
                    "stainExtraXof" to stainExtraXof.coerceAtLeast(0L),
                    "proPriceXof" to proPriceXof.coerceAtLeast(0L),
                    "imageKey" to cleanImageKey,
                    "customPhotoUri" to cleanPhotoUri,
                    "active" to active,
                    "version" to (existing.version + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        id
    }

    suspend fun createValidatedOrderAtomic(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        orderNumber: String,
        customer: Customer,
        lines: List<OrderLineDraftInput>,
        express: Boolean,
        promisedAtEpochMs: Long,
        discountXof: Long,
        taxXof: Long,
        deliveryFeeXof: Long,
        paidXof: Long,
        paymentMethod: String,
        paymentRef: String,
        notes: String,
        activeCashSessionId: String?,
        currentCashInXof: Long,
        currentExpectedCashXof: Long,
        idempotencyKey: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/orders") {
        require(lines.isNotEmpty()) { "La commande doit contenir au moins un article." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val subtotal = lines.sumOf { (it.unitPriceXof * it.quantity) + it.supplementsXof }
        val total = (subtotal - discountXof + taxXof + deliveryFeeXof).coerceAtLeast(0L)
        val safePaid = paidXof.coerceIn(0L, total)
        val balance = (total - safePaid).coerceAtLeast(0L)
        val totalPieces = lines.sumOf { it.quantity }.coerceAtLeast(1L)

        val batch = firestore.batch()
        val orderRef = tenantRef.collection("orders").document(orderId)
        batch.set(
            orderRef,
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "number" to orderNumber,
                "customerId" to customer.id,
                "customerName" to customer.name.take(120),
                "customerPhone" to customer.phonePrimary.take(30),
                "status" to OrderStatus.VALIDEE.name,
                "express" to express,
                "promisedAtEpochMs" to promisedAtEpochMs,
                "subtotalXof" to subtotal,
                "discountXof" to discountXof.coerceAtLeast(0L),
                "taxXof" to taxXof.coerceAtLeast(0L),
                "deliveryFeeXof" to deliveryFeeXof.coerceAtLeast(0L),
                "totalXof" to total,
                "paidXof" to safePaid,
                "balanceXof" to balance,
                "itemCount" to totalPieces,
                "notes" to notes.take(500),
                "cancelReason" to "",
                "pickupSignatureNote" to "",
                "idempotencyKey" to idempotencyKey,
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        var pieceCursor = 1L
        lines.forEachIndexed { idx, line ->
            val lineId = "ol_${orderId}_${idx + 1}"
            val lineTotal = (line.unitPriceXof * line.quantity) + line.supplementsXof
            batch.set(
                tenantRef.collection("orderLines").document(lineId),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to orderId,
                    "catalogItemId" to line.catalogItemId,
                    "articleName" to line.articleName.take(100),
                    "serviceType" to line.serviceType,
                    "quantity" to line.quantity,
                    "unitPriceXof" to line.unitPriceXof,
                    "supplementsXof" to line.supplementsXof,
                    "lineTotalXof" to lineTotal,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            for (q in 1..line.quantity.toInt()) {
                val garmentId = "gar_${orderId}_$pieceCursor"
                val garmentCode = "$orderNumber-P$pieceCursor"
                batch.set(
                    tenantRef.collection("garments").document(garmentId),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to agencyId,
                        "orderId" to orderId,
                        "orderNumber" to orderNumber,
                        "lineId" to lineId,
                        "code" to garmentCode,
                        "pieceRank" to pieceCursor,
                        "pieceTotal" to totalPieces,
                        "articleName" to line.articleName.take(100),
                        "serviceType" to line.serviceType,
                        "color" to line.color.take(50),
                        "brand" to line.brand.take(60),
                        "size" to line.size.take(30),
                        "material" to line.material.take(60),
                        "initialState" to line.initialState.take(120),
                        "accessories" to line.accessories.take(200),
                        "stainsNote" to line.stainsNote.take(200),
                        "tearsNote" to line.tearsNote.take(200),
                        "specialInstructions" to line.specialInstructions.take(300),
                        "stage" to GarmentStage.RECUE.name,
                        "assignedOperatorUid" to "",
                        "assignedOperatorName" to "",
                        "batchId" to "",
                        "rackLocation" to "",
                        "beforePhotoUri" to line.beforePhotoUri.take(500),
                        "afterPhotoUri" to "",
                        "damagedBlocked" to false,
                        "express" to express,
                        "qualityPassed" to false,
                        "reworkReason" to "",
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                pieceCursor++
            }
        }

        // Update customer balance & loyalty
        batch.update(
            tenantRef.collection("customers").document(customer.id),
            serverTimestampMap(
                "balanceDueXof" to (customer.balanceDueXof + balance).coerceAtMost(1_000_000_000L),
                "loyaltyPoints" to (customer.loyaltyPoints + (total / 500L)).coerceAtMost(10_000_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        // Payment + Cash movement if paidXof > 0
        if (safePaid > 0L) {
            val payId = "pay_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            batch.set(
                tenantRef.collection("payments").document(payId),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to orderId,
                    "orderNumber" to orderNumber,
                    "customerId" to customer.id,
                    "amountXof" to safePaid,
                    "method" to paymentMethod,
                    "providerRef" to paymentRef.take(120),
                    "status" to PaymentStatus.CONFIRME.name,
                    "refund" to false,
                    "refundReason" to "",
                    "idempotencyKey" to "${idempotencyKey}_pay",
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (paymentMethod == "ESPECES" && !activeCashSessionId.isNullOrBlank()) {
                val mvId = "cmv_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                batch.set(
                    tenantRef.collection("cashMovements").document(mvId),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to agencyId,
                        "sessionId" to activeCashSessionId,
                        "direction" to "ENTREE",
                        "amountXof" to safePaid,
                        "reason" to "Acompte commande $orderNumber".take(200),
                        "sourceId" to payId,
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    tenantRef.collection("cashSessions").document(activeCashSessionId),
                    serverTimestampMap(
                        "cashInXof" to (currentCashInXof + safePaid),
                        "expectedXof" to (currentExpectedCashXof + safePaid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        // Balanced SYSCOHADA sale recognition entry
        if (total > 0L) {
            val jeLines = SyscohadaEngine.buildSaleRecognitionLines(
                totalXof = total,
                taxXof = taxXof,
                paidXof = safePaid,
                paymentMethodCode = paymentMethod
            )
            val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(jeLines)
            val jeId = "je_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            batch.set(
                tenantRef.collection("journalEntries").document(jeId),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "journalType" to "VENTES",
                    "reference" to orderNumber,
                    "description" to "Dépôt client ${customer.name} ($orderNumber)".take(300),
                    "periodKey" to SyscohadaEngine.currentPeriodKey(),
                    "status" to "VALIDE",
                    "totalDebitXof" to td,
                    "totalCreditXof" to tc,
                    "reversalOfId" to "",
                    "sourceId" to orderId,
                    "linesSummary" to SyscohadaEngine.formatLinesSummary(jeLines),
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        // Queue thermal receipt job + notification + audit
        batch.set(
            tenantRef.collection("printJobs").document("pj_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "orderId" to orderId,
                "documentType" to "RECU_DEPOT",
                "protocol" to "ESC_POS",
                "paperWidthMm" to 58L,
                "copies" to 1L,
                "duplicate" to false,
                "state" to "EN_FILE",
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.set(
            tenantRef.collection("notifications").document("not_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "customerId" to customer.id,
                "customerName" to customer.name.take(120),
                "channel" to "IN_APP",
                "category" to "DEPOT",
                "message" to "Commande $orderNumber enregistrée ($totalPieces articles, total $total FCFA).".take(500),
                "status" to "ENVOYE",
                "rating" to 0L,
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "ORDER_VALIDATED",
                "entityType" to "order",
                "entityId" to orderId,
                "summary" to "Commande $orderNumber validée ($total FCFA, versé $safePaid FCFA)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.commit().await()
        orderId
    }

    suspend fun updateOrderStatusAndPickup(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        order: Order,
        newStatus: OrderStatus,
        pickupSignatureNote: String = "",
        cancelReason: String = ""
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/orders/${order.id}") {
        val batch = firestore.batch()
        val tenantRef = firestore.collection("tenants").document(tenantId)
        batch.update(
            tenantRef.collection("orders").document(order.id),
            serverTimestampMap(
                "status" to newStatus.name,
                "pickupSignatureNote" to pickupSignatureNote.ifBlank { order.pickupSignatureNote }.take(300),
                "cancelReason" to cancelReason.ifBlank { order.cancelReason }.take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to order.agencyId,
                "actorUid" to uid,
                "action" to "ORDER_STATUS_${newStatus.name}",
                "entityType" to "order",
                "entityId" to order.id,
                "summary" to "Commande ${order.number} -> ${newStatus.labelFr}".take(400),
                "memberUids" to (memberUids + uid).distinct().take(25),
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun advanceGarmentStage(
        tenantId: String,
        uid: String,
        operatorName: String,
        garment: Garment,
        newStage: GarmentStage,
        orderGarments: List<Garment>,
        order: Order?,
        rackLocation: String? = null,
        batchId: String? = null,
        afterPhotoUri: String? = null,
        qualityPassed: Boolean? = null,
        damagedBlocked: Boolean? = null,
        reworkReason: String? = null
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/garments/${garment.id}") {
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("garments").document(garment.id),
            serverTimestampMap(
                "stage" to newStage.name,
                "assignedOperatorUid" to uid,
                "assignedOperatorName" to operatorName.take(100),
                "rackLocation" to (rackLocation ?: garment.rackLocation).take(40),
                "batchId" to (batchId ?: garment.batchId).take(60),
                "afterPhotoUri" to (afterPhotoUri ?: garment.afterPhotoUri).take(500),
                "qualityPassed" to (qualityPassed ?: garment.qualityPassed),
                "damagedBlocked" to (damagedBlocked ?: garment.damagedBlocked),
                "reworkReason" to (reworkReason ?: garment.reworkReason).take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        if (order != null && order.status != OrderStatus.ANNULEE.name && order.status != OrderStatus.REMISE.name) {
            val projectedStages = orderGarments.map {
                if (it.id == garment.id) newStage else GarmentStage.fromRaw(it.stage)
            }
            val nextOrderStatus = when {
                projectedStages.all { it == GarmentStage.REMISE } -> OrderStatus.REMISE
                projectedStages.any { it == GarmentStage.REMISE } -> OrderStatus.PARTIELLEMENT_REMISE
                projectedStages.all { it in setOf(GarmentStage.EMBALLEE, GarmentStage.RANGEE, GarmentStage.REMISE) } -> OrderStatus.PRETE
                projectedStages.any { it != GarmentStage.RECUE } -> OrderStatus.EN_TRAITEMENT
                else -> OrderStatus.fromRaw(order.status)
            }
            if (nextOrderStatus.name != order.status) {
                batch.update(
                    tenantRef.collection("orders").document(order.id),
                    serverTimestampMap(
                        "status" to nextOrderStatus.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }
        batch.commit().await()
    }

    // --- Offline Room Drafts & Sync Queue (M17: F299-F304) ---
    suspend fun saveOrderDraftLocally(
        tenantId: String,
        agencyId: String,
        customerId: String,
        customerName: String,
        customerPhone: String,
        lines: List<OrderLineDraftInput>,
        express: Boolean,
        discountXof: Long,
        deliveryFeeXof: Long,
        paidXof: Long,
        notes: String
    ): String {
        val id = "draft_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val arr = JSONArray()
        lines.forEach { line ->
            arr.put(
                JSONObject().apply {
                    put("catalogItemId", line.catalogItemId)
                    put("articleName", line.articleName)
                    put("serviceType", line.serviceType)
                    put("quantity", line.quantity)
                    put("unitPriceXof", line.unitPriceXof)
                    put("supplementsXof", line.supplementsXof)
                    put("color", line.color)
                    put("material", line.material)
                    put("stainsNote", line.stainsNote)
                }
            )
        }
        val now = System.currentTimeMillis()
        localDao.upsertDraft(
            OrderDraftEntity(
                id = id,
                tenantId = tenantId,
                agencyId = agencyId,
                customerId = customerId,
                customerName = customerName,
                customerPhone = customerPhone,
                itemsJson = arr.toString(),
                express = express,
                discountXof = discountXof,
                deliveryFeeXof = deliveryFeeXof,
                paidXof = paidXof,
                notes = notes,
                updatedAtMs = now
            )
        )
        localDao.upsertSyncOperation(
            SyncOperationEntity(
                operationId = "sync_$id",
                tenantId = tenantId,
                entityType = "ORDER_DRAFT",
                payloadJson = "Brouillon $customerName (${lines.size} lignes)",
                state = "PENDING",
                attempts = 0,
                lastError = "",
                createdAtMs = now
            )
        )
        return id
    }

    suspend fun deleteLocalDraft(tenantId: String, draftId: String) {
        localDao.deleteDraft(draftId)
        localDao.upsertSyncOperation(
            SyncOperationEntity(
                operationId = "sync_$draftId",
                tenantId = tenantId,
                entityType = "ORDER_DRAFT",
                payloadJson = "Synchronisé",
                state = "SYNCED",
                attempts = 1,
                lastError = "",
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun queueLocalPhoto(
        tenantId: String,
        orderId: String,
        garmentCode: String,
        localUri: String,
        phase: String,
        annotationNote: String
    ) {
        localDao.upsertLocalPhoto(
            LocalPhotoEntity(
                id = "ph_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                tenantId = tenantId,
                orderId = orderId,
                garmentCode = garmentCode,
                localUri = localUri,
                phase = phase,
                annotationNote = annotationNote,
                uploadState = "QUEUED",
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    protected suspend fun <T> runSafeWrite(
        opType: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, opType, path)
            Result.failure(Exception(e.localizedMessage ?: formatted))
        }
    }
}
