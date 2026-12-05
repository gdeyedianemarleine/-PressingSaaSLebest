package com.example.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Security
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.UserRole
import com.example.core.security.RbacGuard

sealed interface PressingRoute {
    val navRoute: String

    data class Screen(
        val screenId: ScreenId,
        val entityId: String? = null,
        val secondaryId: String? = null
    ) : PressingRoute {
        override val navRoute: String = buildRoute(screenId, entityId, secondaryId)
    }

    data object MoreHub : PressingRoute {
        override val navRoute: String = "hub/more"
    }

    data object LaundryServices : PressingRoute {
        override val navRoute: String = "hub/laundry_services"
    }

    companion object {
        const val SCREEN_PATTERN = "screen/{screenId}?entityId={entityId}&secondaryId={secondaryId}"

        fun buildRoute(
            screenId: ScreenId,
            entityId: String? = null,
            secondaryId: String? = null
        ): String {
            val e = entityId.orEmpty()
            val s = secondaryId.orEmpty()
            return "screen/${screenId.code}?entityId=$e&secondaryId=$s"
        }
    }
}

data class PrimaryNavDestination(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val target: PressingRoute
)

object PressingRoutes {

    val roleDashboardScreens: Set<ScreenId> = setOf(
        ScreenId.E025,
        ScreenId.E026,
        ScreenId.E027,
        ScreenId.E028,
        ScreenId.E029,
        ScreenId.E030,
        ScreenId.E031,
        ScreenId.E032,
        ScreenId.E033,
        ScreenId.E034,
        ScreenId.E035
    )

    private val basicSessionScreens: Set<ScreenId> = setOf(
        ScreenId.E001, ScreenId.E002, ScreenId.E008, ScreenId.E009, ScreenId.E010, ScreenId.E014
    )

    private val clientAllowedScreens: Set<ScreenId> = setOf(
        ScreenId.E001, ScreenId.E002, ScreenId.E003, ScreenId.E008, ScreenId.E009,
        ScreenId.E010, ScreenId.E014, ScreenId.E033, ScreenId.E046, ScreenId.E048,
        ScreenId.E145, ScreenId.E146, ScreenId.E149, ScreenId.E150, ScreenId.E151,
        ScreenId.E152, ScreenId.E166, ScreenId.E168, ScreenId.E169, ScreenId.E170
    )

    fun dashboardScreenForRole(role: UserRole): ScreenId = when (role) {
        UserRole.OWNER, UserRole.ADMIN -> ScreenId.E025
        UserRole.AGENCY_MANAGER -> ScreenId.E026
        UserRole.RECEPTIONIST -> ScreenId.E027
        UserRole.CASHIER -> ScreenId.E028
        UserRole.SORTER, UserRole.WASHER, UserRole.PRESSER, UserRole.QUALITY_CONTROLLER -> ScreenId.E029
        UserRole.ACCOUNTANT -> ScreenId.E030
        UserRole.STOCK_MANAGER -> ScreenId.E031
        UserRole.DRIVER -> ScreenId.E032
        UserRole.CLIENT -> ScreenId.E033
        UserRole.AUDITOR -> ScreenId.E034
        UserRole.SUPER_ADMIN -> ScreenId.E035
    }

    fun isAuthorizedForScreen(
        role: UserRole,
        screenId: ScreenId,
        rolePolicies: Map<UserRole, RoleAccessPolicy> = emptyMap(),
        enabledTenantModules: List<String> = emptyList()
    ): Boolean {
        if (role == UserRole.SUPER_ADMIN) return true

        val policy = RbacGuard.resolvePolicy(role, rolePolicies)
        if (!policy.enabled) {
            return screenId in basicSessionScreens
        }

        // Strict Super-Admin Dashboard Isolation: a non-Super-Admin role can ONLY access its own dashboard
        if (screenId in roleDashboardScreens) {
            if (screenId == ScreenId.E035) return false
            val ownDash = dashboardScreenForRole(role)
            if (policy.strictDashboardIsolation && screenId != ownDash) {
                return false
            }
            return screenId == ownDash
        }

        val modCode = screenId.module.code

        if (role == UserRole.CLIENT) {
            if (screenId !in clientAllowedScreens) return false
            if (screenId !in basicSessionScreens && modCode != FeatureModule.M01.code) {
                if (!RbacGuard.hasModuleAccess(role, modCode, rolePolicies)) return false
            }
            return true
        }

        // Enforce role-level allowed modules defined strictly by Super-Admin
        if (screenId !in basicSessionScreens && modCode != FeatureModule.M01.code) {
            if (!RbacGuard.hasModuleAccess(role, modCode, rolePolicies)) {
                return false
            }
            if (enabledTenantModules.isNotEmpty() && modCode !in enabledTenantModules) {
                return false
            }
        }

        // Enforce granular permission defined strictly by Super-Admin
        val perm = screenId.requiredPermission
        if (perm != null && !RbacGuard.hasPermission(role, perm, rolePolicies)) {
            return false
        }

        return true
    }

    fun denialReasonForScreen(
        role: UserRole,
        screenId: ScreenId,
        rolePolicies: Map<UserRole, RoleAccessPolicy> = emptyMap(),
        enabledTenantModules: List<String> = emptyList()
    ): String {
        val policy = RbacGuard.resolvePolicy(role, rolePolicies)
        val modCode = screenId.module.code
        if (!policy.enabled) {
            return "Le rôle « ${role.labelFr} » est actuellement suspendu par le Super-Admin."
        }
        if (screenId in roleDashboardScreens && screenId != dashboardScreenForRole(role)) {
            return "Ce tableau de bord est réservé à un autre profil métier (cloisonnement strict Super-Admin)."
        }
        val perm = screenId.requiredPermission
        if (perm != null && !RbacGuard.hasPermission(role, perm, rolePolicies)) {
            return "Permission « ${perm.labelFr} » non accordée au rôle ${role.labelFr} par le Super-Admin."
        }
        if (modCode != FeatureModule.M01.code && !RbacGuard.hasModuleAccess(role, modCode, rolePolicies)) {
            return "Le module $modCode est désactivé pour le rôle ${role.labelFr} par le Super-Admin."
        }
        if (enabledTenantModules.isNotEmpty() && modCode != FeatureModule.M01.code && modCode !in enabledTenantModules) {
            return "Le module $modCode n'est pas inclus dans la formule SaaS de ce pressing."
        }
        return "Accès restreint pour le rôle ${role.labelFr}."
    }

    fun primaryDestinationsFor(
        role: UserRole,
        rolePolicies: Map<UserRole, RoleAccessPolicy> = emptyMap(),
        enabledTenantModules: List<String> = emptyList()
    ): List<PrimaryNavDestination> {
        fun canOpen(screenId: ScreenId): Boolean =
            isAuthorizedForScreen(role, screenId, rolePolicies, enabledTenantModules)

        val list = mutableListOf<PrimaryNavDestination>()
        val dash = dashboardScreenForRole(role)
        list += PrimaryNavDestination(
            key = "dashboard",
            label = "Accueil",
            icon = Icons.Filled.Home,
            target = PressingRoute.Screen(dash)
        )

        when (role) {
            UserRole.CLIENT -> {
                if (canOpen(ScreenId.E149)) {
                    list += PrimaryNavDestination(
                        key = "orders",
                        label = "Commandes",
                        icon = Icons.Filled.Inventory2,
                        target = PressingRoute.Screen(ScreenId.E149)
                    )
                }
            }
            UserRole.CASHIER -> {
                if (canOpen(ScreenId.E103)) {
                    list += PrimaryNavDestination(
                        key = "cash",
                        label = "Caisse",
                        icon = Icons.Filled.Payments,
                        target = PressingRoute.Screen(ScreenId.E103)
                    )
                }
                if (canOpen(ScreenId.E052)) {
                    list += PrimaryNavDestination(
                        key = "orders",
                        label = "Commandes",
                        icon = Icons.Filled.Inventory2,
                        target = PressingRoute.Screen(ScreenId.E052)
                    )
                }
            }
            UserRole.ACCOUNTANT -> {
                if (canOpen(ScreenId.E113)) {
                    list += PrimaryNavDestination(
                        key = "accounting",
                        label = "Compta",
                        icon = Icons.Filled.AccountBalance,
                        target = PressingRoute.Screen(ScreenId.E113)
                    )
                }
                if (canOpen(ScreenId.E140)) {
                    list += PrimaryNavDestination(
                        key = "reports",
                        label = "Rapports",
                        icon = Icons.Filled.Assessment,
                        target = PressingRoute.Screen(ScreenId.E140)
                    )
                }
            }
            UserRole.AUDITOR -> {
                if (canOpen(ScreenId.E163)) {
                    list += PrimaryNavDestination(
                        key = "audit",
                        label = "Audit",
                        icon = Icons.Filled.Security,
                        target = PressingRoute.Screen(ScreenId.E163)
                    )
                }
                if (canOpen(ScreenId.E113)) {
                    list += PrimaryNavDestination(
                        key = "accounting",
                        label = "Compta",
                        icon = Icons.Filled.AccountBalance,
                        target = PressingRoute.Screen(ScreenId.E113)
                    )
                }
            }
            UserRole.STOCK_MANAGER -> {
                if (canOpen(ScreenId.E125)) {
                    list += PrimaryNavDestination(
                        key = "inventory",
                        label = "Stocks",
                        icon = Icons.Filled.Inventory,
                        target = PressingRoute.Screen(ScreenId.E125)
                    )
                }
                if (canOpen(ScreenId.E130)) {
                    list += PrimaryNavDestination(
                        key = "purchases",
                        label = "Achats",
                        icon = Icons.Filled.LocalShipping,
                        target = PressingRoute.Screen(ScreenId.E130)
                    )
                }
            }
            UserRole.DRIVER -> {
                if (canOpen(ScreenId.E099)) {
                    list += PrimaryNavDestination(
                        key = "deliveries",
                        label = "Tournées",
                        icon = Icons.Filled.LocalShipping,
                        target = PressingRoute.Screen(ScreenId.E099)
                    )
                }
                if (canOpen(ScreenId.E052)) {
                    list += PrimaryNavDestination(
                        key = "orders",
                        label = "Commandes",
                        icon = Icons.Filled.Inventory2,
                        target = PressingRoute.Screen(ScreenId.E052)
                    )
                }
            }
            UserRole.SORTER, UserRole.WASHER, UserRole.PRESSER, UserRole.QUALITY_CONTROLLER -> {
                if (canOpen(ScreenId.E081)) {
                    list += PrimaryNavDestination(
                        key = "workshop",
                        label = "Atelier",
                        icon = Icons.Filled.LocalLaundryService,
                        target = PressingRoute.Screen(ScreenId.E081)
                    )
                }
                val specialtyTarget = when (role) {
                    UserRole.QUALITY_CONTROLLER -> Triple("quality", "Qualité", ScreenId.E088)
                    UserRole.WASHER -> Triple("machines", "Machines", ScreenId.E138)
                    UserRole.SORTER -> Triple("sorting", "Tri", ScreenId.E082)
                    else -> Triple("ironing", "Finition", ScreenId.E087)
                }
                if (canOpen(specialtyTarget.third)) {
                    list += PrimaryNavDestination(
                        key = specialtyTarget.first,
                        label = specialtyTarget.second,
                        icon = when (role) {
                            UserRole.QUALITY_CONTROLLER -> Icons.Filled.FactCheck
                            UserRole.WASHER -> Icons.Filled.PrecisionManufacturing
                            else -> Icons.Filled.Inventory2
                        },
                        target = PressingRoute.Screen(specialtyTarget.third)
                    )
                }
            }
            else -> {
                if (
                    canOpen(ScreenId.E052) && (
                        RbacGuard.hasPermission(role, AppPermission.CREATE_ORDER, rolePolicies) ||
                            RbacGuard.hasPermission(role, AppPermission.DELIVER_ORDER, rolePolicies) ||
                            RbacGuard.hasPermission(role, AppPermission.COLLECT_PAYMENT, rolePolicies) ||
                            RbacGuard.hasPermission(role, AppPermission.VIEW_REPORTS, rolePolicies)
                        )
                ) {
                    list += PrimaryNavDestination(
                        key = "orders",
                        label = "Commandes",
                        icon = Icons.Filled.Inventory2,
                        target = PressingRoute.Screen(ScreenId.E052)
                    )
                }
                if (canOpen(ScreenId.E054) && RbacGuard.hasPermission(role, AppPermission.CREATE_ORDER, rolePolicies)) {
                    list += PrimaryNavDestination(
                        key = "new_order",
                        label = "Comptoir",
                        icon = Icons.Filled.PointOfSale,
                        target = PressingRoute.Screen(ScreenId.E054)
                    )
                }
                if (
                    canOpen(ScreenId.E081) && (
                        RbacGuard.hasPermission(role, AppPermission.WORKSHOP_TRANSITION, rolePolicies) ||
                            RbacGuard.hasPermission(role, AppPermission.QUALITY_CONTROL, rolePolicies) ||
                            RbacGuard.hasPermission(role, AppPermission.MANAGE_MACHINES, rolePolicies)
                        )
                ) {
                    list += PrimaryNavDestination(
                        key = "workshop",
                        label = "Atelier",
                        icon = Icons.Filled.LocalLaundryService,
                        target = PressingRoute.Screen(ScreenId.E081)
                    )
                }
            }
        }

        list += PrimaryNavDestination(
            key = "more",
            label = "Plus",
            icon = Icons.Filled.Menu,
            target = PressingRoute.MoreHub
        )
        return list.take(5)
    }

    fun resolveLegacyRoute(legacyRoute: String, role: UserRole): PressingRoute = when (legacyRoute.lowercase()) {
        "dashboard", "home" -> PressingRoute.Screen(dashboardScreenForRole(role))
        "orders" -> PressingRoute.Screen(if (role == UserRole.CLIENT) ScreenId.E149 else ScreenId.E052)
        "new_order", "counter", "comptoir" -> PressingRoute.Screen(ScreenId.E054)
        "workshop" -> PressingRoute.Screen(ScreenId.E081)
        "more" -> PressingRoute.MoreHub
        "customers" -> PressingRoute.Screen(ScreenId.E036)
        "cash" -> PressingRoute.Screen(ScreenId.E103)
        "accounting" -> PressingRoute.Screen(ScreenId.E113)
        "catalog" -> PressingRoute.Screen(ScreenId.E046)
        "printers" -> PressingRoute.Screen(ScreenId.E072)
        "deliveries" -> PressingRoute.Screen(ScreenId.E098)
        "inventory" -> PressingRoute.Screen(ScreenId.E125)
        "staff_machines" -> PressingRoute.Screen(ScreenId.E133)
        "reports" -> PressingRoute.Screen(ScreenId.E140)
        "notifications_portal" -> PressingRoute.Screen(if (role == UserRole.CLIENT) ScreenId.E149 else ScreenId.E145)
        "ai_assistant" -> PressingRoute.Screen(ScreenId.E153)
        "company_settings" -> PressingRoute.Screen(ScreenId.E016)
        "security_admin" -> PressingRoute.Screen(ScreenId.E012)
        "technical_admin", "audit" -> PressingRoute.Screen(ScreenId.E164)
        "super_admin" -> PressingRoute.Screen(ScreenId.E158)
        "onboarding" -> PressingRoute.Screen(ScreenId.E015)
        "auth" -> PressingRoute.Screen(ScreenId.E003)
        "features_matrix" -> PressingRoute.MoreHub
        "laundry_services", "services" -> PressingRoute.LaundryServices
        else -> ScreenId.fromCode(legacyRoute)?.let { PressingRoute.Screen(it) }
            ?: ScreenId.fromNamedRoute(legacyRoute)?.let { PressingRoute.Screen(it) }
            ?: PressingRoute.Screen(dashboardScreenForRole(role))
    }
}

class AppNavigator(
    private val navController: NavHostController,
    private val roleProvider: () -> UserRole
) {
    fun open(route: PressingRoute, clearToRoot: Boolean = false) {
        if (clearToRoot) {
            navController.navigate(route.navRoute) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route.navRoute) {
                launchSingleTop = true
            }
        }
    }

    fun openScreen(screenId: ScreenId, entityId: String? = null, secondaryId: String? = null) {
        open(PressingRoute.Screen(screenId, entityId, secondaryId))
    }

    fun openLegacy(routeKey: String) {
        val resolved = PressingRoutes.resolveLegacyRoute(routeKey, roleProvider())
        open(resolved)
    }

    fun back(): Boolean = navController.popBackStack()

    fun home() {
        open(PressingRoute.Screen(PressingRoutes.dashboardScreenForRole(roleProvider())), clearToRoot = true)
    }
}
