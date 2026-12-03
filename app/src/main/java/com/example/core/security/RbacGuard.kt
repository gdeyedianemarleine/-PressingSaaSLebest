package com.example.core.security

import com.example.core.model.AppPermission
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

    private val rolePermissions: Map<UserRole, Set<AppPermission>> = mapOf(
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

    fun hasPermission(role: UserRole, permission: AppPermission): Boolean {
        return rolePermissions[role]?.contains(permission) == true
    }

    fun permissionsFor(role: UserRole): Set<AppPermission> = rolePermissions[role] ?: emptySet()

    fun maxDiscountPercent(role: UserRole): Int = when (role) {
        UserRole.SUPER_ADMIN, UserRole.OWNER, UserRole.ADMIN -> 50
        UserRole.AGENCY_MANAGER -> 25
        UserRole.RECEPTIONIST, UserRole.CASHIER -> 10
        else -> 0
    }
}
