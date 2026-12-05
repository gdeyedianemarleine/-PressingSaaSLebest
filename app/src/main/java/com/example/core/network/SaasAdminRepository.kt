package com.example.core.network

import android.util.Log
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.SaasSubscriptionPlan
import com.example.core.model.Tenant
import com.example.core.model.serverTimestampMap
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SaasAdminRepository(
    private val firestore: FirebaseFirestore
) {
    fun observeSaasPlans(): Flow<RepoResource<List<SaasSubscriptionPlan>>> =
        firestore.collection("saasPlans")
            .snapshots()
            .map<_, RepoResource<List<SaasSubscriptionPlan>>> { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(
                            SaasSubscriptionPlan::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } catch (e: Exception) {
                        Log.e("SaasAdminRepo", "Mapping error in saasPlans/${doc.id}", e)
                        null
                    }
                }.sortedBy { it.monthlyPriceXof }
                RepoResource.Success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.LIST, "saasPlans")))
            }

    fun observeAllTenantsForSuperAdmin(): Flow<RepoResource<List<Tenant>>> =
        firestore.collection("tenants")
            .snapshots()
            .map<_, RepoResource<List<Tenant>>> { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(
                            Tenant::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } catch (e: Exception) {
                        Log.e("SaasAdminRepo", "Mapping error in tenants/${doc.id}", e)
                        null
                    }
                }.sortedBy { it.name.lowercase() }
                RepoResource.Success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.LIST, "tenants")))
            }

    suspend fun seedDefaultPlansIfMissing(actorUid: String): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "saasPlans") {
            val col = firestore.collection("saasPlans")
            val defaults = SaasPlanDefaults.defaultPlans()
            val batch = firestore.batch()
            var hasWrites = false
            for (plan in defaults) {
                val docRef = col.document(plan.id)
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    hasWrites = true
                    batch.set(
                        docRef,
                        serverTimestampMap(
                            "code" to plan.code,
                            "name" to plan.name,
                            "monthlyPriceXof" to plan.monthlyPriceXof,
                            "billingCycle" to plan.billingCycle,
                            "description" to plan.description.take(300),
                            "maxAgencies" to plan.maxAgencies,
                            "maxStaff" to plan.maxStaff,
                            "enabledFeatures" to plan.enabledFeatures.take(60),
                            "customFeatures" to plan.customFeatures.take(40),
                            "active" to plan.active,
                            "updatedBy" to actorUid.take(128),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (hasWrites) {
                batch.commit().await()
            }
        }

    suspend fun upsertSaasPlan(
        actorUid: String,
        plan: SaasSubscriptionPlan
    ): Result<Unit> = runSafeWrite(OperationType.WRITE, "saasPlans/${plan.id}") {
        val docId = plan.id.trim().ifBlank {
            if (plan.monthlyPriceXof <= 5000L) SaasPlanDefaults.PLAN_5000_ID else SaasPlanDefaults.PLAN_8000_ID
        }.take(64)
        val docRef = firestore.collection("saasPlans").document(docId)
        val snap = docRef.get().await()
        val cleanEnabled = plan.enabledFeatures.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(60)
        val cleanCustom = plan.customFeatures.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(40)

        if (!snap.exists()) {
            docRef.set(
                serverTimestampMap(
                    "code" to plan.code.trim().ifBlank { docId.uppercase() }.take(40),
                    "name" to plan.name.trim().ifBlank { "Abonnement" }.take(100),
                    "monthlyPriceXof" to plan.monthlyPriceXof.coerceIn(0L, 10_000_000L),
                    "billingCycle" to plan.billingCycle.ifBlank { "MENSUEL" }.take(20),
                    "description" to plan.description.trim().take(300),
                    "maxAgencies" to plan.maxAgencies.coerceIn(1L, 500L),
                    "maxStaff" to plan.maxStaff.coerceIn(1L, 1000L),
                    "enabledFeatures" to cleanEnabled,
                    "customFeatures" to cleanCustom,
                    "active" to plan.active,
                    "updatedBy" to actorUid.take(128),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.update(
                serverTimestampMap(
                    "name" to plan.name.trim().ifBlank { "Abonnement" }.take(100),
                    "monthlyPriceXof" to plan.monthlyPriceXof.coerceIn(0L, 10_000_000L),
                    "description" to plan.description.trim().take(300),
                    "maxAgencies" to plan.maxAgencies.coerceIn(1L, 500L),
                    "maxStaff" to plan.maxStaff.coerceIn(1L, 1000L),
                    "enabledFeatures" to cleanEnabled,
                    "customFeatures" to cleanCustom,
                    "active" to plan.active,
                    "updatedBy" to actorUid.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateTenantSubscriptionAndStatus(
        tenantId: String,
        subscriptionPlan: String,
        status: String,
        enabledModules: List<String>
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId") {
        val safeStatus = if (status in setOf("ACTIVE", "SUSPENDED")) status else "ACTIVE"
        val cleanModules = enabledModules.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(60)
        firestore.collection("tenants").document(tenantId).update(
            serverTimestampMap(
                "subscriptionPlan" to subscriptionPlan.trim().take(30),
                "status" to safeStatus,
                "enabledModules" to cleanModules,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun applyPlanFeaturesToTenants(
        planCode: String,
        enabledFeatures: List<String>,
        tenants: List<Tenant>
    ): Result<Int> = runSafeWrite(OperationType.UPDATE, "tenants") {
        val targets = tenants.filter { it.subscriptionPlan.equals(planCode, ignoreCase = true) && it.status != "ARCHIVED" }
        if (targets.isEmpty()) return@runSafeWrite 0
        val cleanFeatures = enabledFeatures.map { it.trim().take(80) }.filter { it.isNotBlank() }.distinct().take(60)
        val batch = firestore.batch()
        targets.forEach { t ->
            batch.update(
                firestore.collection("tenants").document(t.id),
                serverTimestampMap(
                    "enabledModules" to cleanFeatures,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        targets.size
    }

    fun observeRolePolicies(): Flow<RepoResource<Map<com.example.core.model.UserRole, com.example.core.model.RoleAccessPolicy>>> =
        firestore.collection("saasRolePolicies")
            .snapshots()
            .map<_, RepoResource<Map<com.example.core.model.UserRole, com.example.core.model.RoleAccessPolicy>>> { snap ->
                val merged = com.example.core.security.RbacGuard.defaultPolicies().toMutableMap()
                snap.documents.forEach { doc ->
                    try {
                        val policy = doc.toObject(
                            com.example.core.model.RoleAccessPolicy::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        if (policy != null) {
                            val role = policy.resolvedRole()
                            if (role != com.example.core.model.UserRole.SUPER_ADMIN) {
                                merged[role] = com.example.core.security.RbacGuard.resolvePolicy(role, mapOf(role to policy))
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("SaasAdminRepo", "Mapping error in saasRolePolicies/${doc.id}", e)
                    }
                }
                RepoResource.Success(merged)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.LIST, "saasRolePolicies")))
            }

    suspend fun seedDefaultRolePoliciesIfMissing(actorUid: String): Result<Unit> =
        runSafeWrite(OperationType.WRITE, "saasRolePolicies") {
            val col = firestore.collection("saasRolePolicies")
            val defaults = com.example.core.security.RbacGuard.defaultPolicies().values
            val batch = firestore.batch()
            var hasWrites = false
            for (policy in defaults) {
                val docRef = col.document(policy.roleId)
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    hasWrites = true
                    batch.set(
                        docRef,
                        serverTimestampMap(
                            "roleId" to policy.roleId,
                            "enabled" to policy.enabled,
                            "permissions" to policy.permissions.take(40),
                            "allowedModules" to policy.allowedModules.take(30),
                            "maxDiscountPercent" to policy.maxDiscountPercent.coerceIn(0L, 100L),
                            "strictDashboardIsolation" to policy.strictDashboardIsolation,
                            "notes" to policy.notes.take(300),
                            "updatedBy" to actorUid.take(128),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (hasWrites) {
                batch.commit().await()
            }
        }

    suspend fun upsertRolePolicy(
        actorUid: String,
        policy: com.example.core.model.RoleAccessPolicy
    ): Result<Unit> = runSafeWrite(OperationType.WRITE, "saasRolePolicies/${policy.roleId}") {
        val role = policy.resolvedRole()
        val sanitized = com.example.core.security.RbacGuard.resolvePolicy(role, mapOf(role to policy))
        val docRef = firestore.collection("saasRolePolicies").document(role.name)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            docRef.set(
                serverTimestampMap(
                    "roleId" to role.name,
                    "enabled" to sanitized.enabled,
                    "permissions" to sanitized.permissions.take(40),
                    "allowedModules" to sanitized.allowedModules.take(30),
                    "maxDiscountPercent" to sanitized.maxDiscountPercent.coerceIn(0L, 100L),
                    "strictDashboardIsolation" to sanitized.strictDashboardIsolation,
                    "notes" to sanitized.notes.trim().take(300),
                    "updatedBy" to actorUid.take(128),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.update(
                serverTimestampMap(
                    "enabled" to sanitized.enabled,
                    "permissions" to sanitized.permissions.take(40),
                    "allowedModules" to sanitized.allowedModules.take(30),
                    "maxDiscountPercent" to sanitized.maxDiscountPercent.coerceIn(0L, 100L),
                    "strictDashboardIsolation" to sanitized.strictDashboardIsolation,
                    "notes" to sanitized.notes.trim().take(300),
                    "updatedBy" to actorUid.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun resetRolePolicyToDefault(
        actorUid: String,
        role: com.example.core.model.UserRole
    ): Result<Unit> = upsertRolePolicy(
        actorUid = actorUid,
        policy = com.example.core.security.RbacGuard.defaultPolicyFor(role)
    )

    private suspend fun <T> runSafeWrite(
        op: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val errMsg = handleFirestoreError(e, op, path)
        Result.failure(IllegalStateException(errMsg, e))
    }
}
