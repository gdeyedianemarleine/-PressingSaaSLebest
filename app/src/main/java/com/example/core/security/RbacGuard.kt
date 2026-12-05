package com.example.core.security

import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.UserRole

object RbacGuard {
    const val DEFAULT_SUPER_ADMIN_HANDLE = "lebest2london"
    const val DEFAULT_SUPER_ADMIN_EMAIL = "lebest2london@gmail.com"

    fun isDefaultSuperAdminEmail(email: String?): Boolean {
        val normalized = email?.trim()?.lowercase().orEmpty()
        if (normalized.isBlank()) return false
        return normalized == DEFAULT_SUPER_ADMIN_EMAIL ||
            normalized == DEFAULT_SUPER_ADMIN_HANDLE ||
            normalized.substringBefore("@") == DEFAULT_SUPER_ADMIN_HANDLE
    }

    private val defaultRolePermissions: Map<UserRole, Set<AppPermission>> = mapOf(
        UserRole.SUPER_ADMIN to AppPermission.entries.toSet(),
        UserRole.OWNER to (AppPermission.entries.toSet() - AppPermission.MANAGE_SUPER_ADMIN),
        UserRole.ADMIN to setOf(
            AppPermission.MANAGE_TENANT_SETTINGS,
            AppPermission.MANAGE_AGENCIES,
            AppPermission.MANAGE_STAFF_RBAC,
            AppPermission.MANAGE_CATALOG,
            AppPermission.CONFIRM_CATALOG,
            AppPermission.MANAGE_CUSTOMERS,
            AppPermission.MERGE_CUSTOMERS,
            AppPermission.CREATE_ORDER,
            AppPermission.CANCEL_ORDER,
            AppPermission.APPLY_HIGH_DISCOUNT,
            AppPermission.WORKSHOP_TRANSITION,
            AppPermission.QUALITY_CONTROL,
            AppPermission.DELIVER_ORDER,
            AppPermission.COLLECT_PAYMENT,
            AppPermission.REFUND_PAYMENT,
            AppPermission.MANAGE_CASH_SESSION,
            AppPermission.VIEW_ACCOUNTING,
            AppPermission.MANAGE_STOCK,
            AppPermission.MANAGE_MACHINES,
            AppPermission.VIEW_REPORTS,
            AppPermission.USE_AI_ASSISTANT,
            AppPermission.VIEW_AUDIT_LOG
        ),
        UserRole.AGENCY_MANAGER to setOf(
            AppPermission.MANAGE_CUSTOMERS,
            AppPermission.MERGE_CUSTOMERS,
            AppPermission.CREATE_ORDER,
            AppPermission.CANCEL_ORDER,
            AppPermission.APPLY_HIGH_DISCOUNT,
            AppPermission.WORKSHOP_TRANSITION,
            AppPermission.QUALITY_CONTROL,
            AppPermission.DELIVER_ORDER,
            AppPermission.COLLECT_PAYMENT,
            AppPermission.REFUND_PAYMENT,
            AppPermission.MANAGE_CASH_SESSION,
            AppPermission.MANAGE_STOCK,
            AppPermission.MANAGE_MACHINES,
            AppPermission.VIEW_REPORTS,
            AppPermission.USE_AI_ASSISTANT
        ),
        UserRole.RECEPTIONIST to setOf(
            AppPermission.MANAGE_CUSTOMERS,
            AppPermission.CREATE_ORDER,
            AppPermission.DELIVER_ORDER,
            AppPermission.COLLECT_PAYMENT,
            AppPermission.USE_AI_ASSISTANT
        ),
        UserRole.CASHIER to setOf(
            AppPermission.COLLECT_PAYMENT,
            AppPermission.MANAGE_CASH_SESSION,
            AppPermission.DELIVER_ORDER,
            AppPermission.VIEW_REPORTS
        ),
        UserRole.SORTER to setOf(AppPermission.WORKSHOP_TRANSITION),
        UserRole.WASHER to setOf(AppPermission.WORKSHOP_TRANSITION, AppPermission.MANAGE_MACHINES),
        UserRole.PRESSER to setOf(AppPermission.WORKSHOP_TRANSITION),
        UserRole.QUALITY_CONTROLLER to setOf(AppPermission.WORKSHOP_TRANSITION, AppPermission.QUALITY_CONTROL),
        UserRole.STOCK_MANAGER to setOf(AppPermission.MANAGE_STOCK, AppPermission.USE_AI_ASSISTANT),
        UserRole.ACCOUNTANT to setOf(
            AppPermission.VIEW_ACCOUNTING,
            AppPermission.POST_JOURNAL_ENTRY,
            AppPermission.CLOSE_ACCOUNTING_PERIOD,
            AppPermission.VIEW_REPORTS,
            AppPermission.USE_AI_ASSISTANT,
            AppPermission.VIEW_AUDIT_LOG
        ),
        UserRole.DRIVER to setOf(AppPermission.DELIVER_ORDER),
        UserRole.AUDITOR to setOf(AppPermission.VIEW_ACCOUNTING, AppPermission.VIEW_REPORTS, AppPermission.VIEW_AUDIT_LOG),
        UserRole.CLIENT to emptySet()
    )

    private val allModuleCodes: List<String> = FeatureModule.entries.map { it.code }
    private val nonSuperAdminModules: List<String> = FeatureModule.entries.filter { it != FeatureModule.M17 }.map { it.code }

    private val defaultRoleModules: Map<UserRole, List<String>> = mapOf(
        UserRole.SUPER_ADMIN to allModuleCodes,
        UserRole.OWNER to allModuleCodes,
        UserRole.ADMIN to nonSuperAdminModules + FeatureModule.M17.code,
        UserRole.AGENCY_MANAGER to listOf("M01", "M02", "M03", "M04", "M05", "M06", "M07", "M08", "M09", "M10", "M12", "M13", "M14", "M15", "M16"),
        UserRole.ACCOUNTANT to listOf("M01", "M05", "M10", "M11", "M14", "M16", "M17"),
        UserRole.AUDITOR to listOf("M01", "M05", "M10", "M11", "M14", "M17"),
        UserRole.STOCK_MANAGER to listOf("M01", "M12", "M13", "M14", "M16"),
        UserRole.QUALITY_CONTROLLER to listOf("M01", "M05", "M06", "M08", "M14"),
        UserRole.CASHIER to listOf("M01", "M03", "M05", "M07", "M09", "M10", "M14"),
        UserRole.RECEPTIONIST to listOf("M01", "M03", "M04", "M05", "M06", "M07", "M09", "M10", "M14", "M15", "M16"),
        UserRole.SORTER to listOf("M01", "M05", "M06", "M08", "M14"),
        UserRole.WASHER to listOf("M01", "M05", "M08", "M13", "M14"),
        UserRole.PRESSER to listOf("M01", "M05", "M08", "M14"),
        UserRole.DRIVER to listOf("M01", "M05", "M09", "M14"),
        UserRole.CLIENT to listOf("M01", "M05", "M14", "M15")
    )

    private fun defaultMaxDiscountFor(role: UserRole): Int = when (role) {
        UserRole.SUPER_ADMIN, UserRole.OWNER, UserRole.ADMIN -> 50
        UserRole.AGENCY_MANAGER -> 25
        UserRole.RECEPTIONIST, UserRole.CASHIER -> 10
        else -> 0
    }

    fun defaultPolicyFor(role: UserRole): RoleAccessPolicy = RoleAccessPolicy(
        id = role.name,
        roleId = role.name,
        enabled = true,
        permissions = (defaultRolePermissions[role] ?: emptySet()).map { it.name },
        allowedModules = defaultRoleModules[role] ?: listOf(FeatureModule.M01.code, FeatureModule.M14.code),
        maxDiscountPercent = defaultMaxDiscountFor(role).toLong(),
        strictDashboardIsolation = true,
        notes = role.missionSummaryFr
    )

    fun defaultPolicies(): Map<UserRole, RoleAccessPolicy> =
        UserRole.entries.associateWith { defaultPolicyFor(it) }

    fun readOnlyPolicyFor(role: UserRole): RoleAccessPolicy {
        if (role == UserRole.SUPER_ADMIN) return defaultPolicyFor(UserRole.SUPER_ADMIN)
        val readOnlyPerms = buildSet {
            if (role in setOf(UserRole.OWNER, UserRole.ADMIN, UserRole.AGENCY_MANAGER, UserRole.ACCOUNTANT, UserRole.AUDITOR, UserRole.CASHIER)) {
                add(AppPermission.VIEW_REPORTS)
            }
            if (role in setOf(UserRole.OWNER, UserRole.ADMIN, UserRole.ACCOUNTANT, UserRole.AUDITOR)) {
                add(AppPermission.VIEW_ACCOUNTING)
                add(AppPermission.VIEW_AUDIT_LOG)
            }
        }
        return defaultPolicyFor(role).copy(
            enabled = true,
            permissions = readOnlyPerms.map { it.name },
            allowedModules = listOf(FeatureModule.M01.code, FeatureModule.M14.code) +
                if (AppPermission.VIEW_ACCOUNTING in readOnlyPerms) listOf(FeatureModule.M11.code, FeatureModule.M17.code) else emptyList(),
            maxDiscountPercent = 0L,
            strictDashboardIsolation = true,
            notes = "Profil lecture seule restreint par le Super-Admin."
        )
    }

    /**
     * Resolves the effective policy for a role.
     * Invariant: SUPER_ADMIN always keeps immutable full access and cannot be locked out.
     * Non-SUPER_ADMIN roles can NEVER hold MANAGE_SUPER_ADMIN even if tampered in data.
     */
    fun resolvePolicy(
        role: UserRole,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): RoleAccessPolicy {
        if (role == UserRole.SUPER_ADMIN) return defaultPolicyFor(UserRole.SUPER_ADMIN)
        val raw = policies[role] ?: return defaultPolicyFor(role)
        val sanitizedPerms = raw.permissions
            .mapNotNull { AppPermission.fromRaw(it) }
            .filter { it != AppPermission.MANAGE_SUPER_ADMIN }
            .map { it.name }
            .distinct()
        val sanitizedModules = raw.allowedModules
            .map { it.trim().uppercase() }
            .filter { code -> FeatureModule.entries.any { it.code == code } }
            .distinct()
        return raw.copy(
            id = role.name,
            roleId = role.name,
            permissions = sanitizedPerms,
            allowedModules = sanitizedModules,
            maxDiscountPercent = raw.maxDiscountPercent.coerceIn(0L, 100L)
        )
    }

    fun isRoleEnabled(
        role: UserRole,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Boolean {
        if (role == UserRole.SUPER_ADMIN) return true
        return resolvePolicy(role, policies).enabled
    }

    fun hasPermission(
        role: UserRole,
        permission: AppPermission,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Boolean {
        if (role == UserRole.SUPER_ADMIN) return true
        if (permission == AppPermission.MANAGE_SUPER_ADMIN) return false
        val policy = resolvePolicy(role, policies)
        if (!policy.enabled) return false
        return permission in policy.resolvedPermissions()
    }

    fun hasModuleAccess(
        role: UserRole,
        moduleCode: String,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Boolean {
        if (role == UserRole.SUPER_ADMIN) return true
        val normalized = moduleCode.trim().uppercase()
        if (normalized.isBlank()) return true
        val policy = resolvePolicy(role, policies)
        if (!policy.enabled) return false
        // M01 (Auth/Session) and M14 (Own Dashboard) remain accessible for active roles
        if (normalized == FeatureModule.M01.code) return true
        return normalized in policy.resolvedModules()
    }

    fun permissionsFor(
        role: UserRole,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Set<AppPermission> {
        if (role == UserRole.SUPER_ADMIN) return AppPermission.entries.toSet()
        val policy = resolvePolicy(role, policies)
        if (!policy.enabled) return emptySet()
        return policy.resolvedPermissions()
    }

    fun allowedModulesFor(
        role: UserRole,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Set<String> {
        if (role == UserRole.SUPER_ADMIN) return allModuleCodes.toSet()
        val policy = resolvePolicy(role, policies)
        if (!policy.enabled) return emptySet()
        return policy.resolvedModules()
    }

    fun maxDiscountPercent(
        role: UserRole,
        policies: Map<UserRole, RoleAccessPolicy> = emptyMap()
    ): Int {
        if (role == UserRole.SUPER_ADMIN) return 50
        val policy = resolvePolicy(role, policies)
        if (!policy.enabled) return 0
        return policy.maxDiscountPercent.toInt().coerceIn(0, 100)
    }

    fun assignableRolesFor(actorRole: UserRole): List<UserRole> = when (actorRole) {
        UserRole.SUPER_ADMIN -> UserRole.entries.toList()
        UserRole.OWNER -> UserRole.entries.filter { it != UserRole.SUPER_ADMIN }
        UserRole.ADMIN -> UserRole.entries.filter { it != UserRole.SUPER_ADMIN && it != UserRole.OWNER }
        else -> UserRole.entries.filter { it.level < actorRole.level && it != UserRole.SUPER_ADMIN && it != UserRole.OWNER }
    }
}
