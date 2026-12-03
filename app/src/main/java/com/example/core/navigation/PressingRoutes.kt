package com.example.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import com.example.core.model.AppPermission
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

    fun isAuthorizedForScreen(role: UserRole, screenId: ScreenId): Boolean {
        if (role == UserRole.CLIENT) {
            val clientAllowed = setOf(
                ScreenId.E001, ScreenId.E002, ScreenId.E003, ScreenId.E008, ScreenId.E009,
                ScreenId.E010, ScreenId.E014, ScreenId.E033, ScreenId.E046, ScreenId.E048,
                ScreenId.E145, ScreenId.E146, ScreenId.E149, ScreenId.E150, ScreenId.E151,
                ScreenId.E152, ScreenId.E166, ScreenId.E168, ScreenId.E169, ScreenId.E170
            )
            return screenId in clientAllowed
        }
        val perm = screenId.requiredPermission ?: return true
        return RbacGuard.hasPermission(role, perm)
    }

    fun primaryDestinationsFor(role: UserRole): List<PrimaryNavDestination> {
        val list = mutableListOf<PrimaryNavDestination>()
        val dash = dashboardScreenForRole(role)
        list += PrimaryNavDestination(
            key = "dashboard",
            label = "Accueil",
            icon = Icons.Filled.Home,
            target = PressingRoute.Screen(dash)
        )

        if (role == UserRole.CLIENT) {
            list += PrimaryNavDestination(
                key = "orders",
                label = "Commandes",
                icon = Icons.Filled.Inventory2,
                target = PressingRoute.Screen(ScreenId.E149)
            )
        } else if (
            RbacGuard.hasPermission(role, AppPermission.CREATE_ORDER) ||
            RbacGuard.hasPermission(role, AppPermission.DELIVER_ORDER) ||
            RbacGuard.hasPermission(role, AppPermission.COLLECT_PAYMENT) ||
            RbacGuard.hasPermission(role, AppPermission.VIEW_REPORTS)
        ) {
            list += PrimaryNavDestination(
                key = "orders",
                label = "Commandes",
                icon = Icons.Filled.Inventory2,
                target = PressingRoute.Screen(ScreenId.E052)
            )
        }

        if (RbacGuard.hasPermission(role, AppPermission.CREATE_ORDER)) {
            list += PrimaryNavDestination(
                key = "new_order",
                label = "Nouvelle",
                icon = Icons.Filled.AddCircle,
                target = PressingRoute.Screen(ScreenId.E054)
            )
        }

        if (
            RbacGuard.hasPermission(role, AppPermission.WORKSHOP_TRANSITION) ||
            RbacGuard.hasPermission(role, AppPermission.QUALITY_CONTROL) ||
            RbacGuard.hasPermission(role, AppPermission.MANAGE_MACHINES)
        ) {
            list += PrimaryNavDestination(
                key = "workshop",
                label = "Atelier",
                icon = Icons.Filled.LocalLaundryService,
                target = PressingRoute.Screen(ScreenId.E081)
            )
        }

        list += PrimaryNavDestination(
            key = "more",
            label = "Plus",
            icon = Icons.Filled.Menu,
            target = PressingRoute.MoreHub
        )
        return list
    }

    fun resolveLegacyRoute(legacyRoute: String, role: UserRole): PressingRoute = when (legacyRoute.lowercase()) {
        "dashboard", "home" -> PressingRoute.Screen(dashboardScreenForRole(role))
        "orders" -> PressingRoute.Screen(if (role == UserRole.CLIENT) ScreenId.E149 else ScreenId.E052)
        "new_order" -> PressingRoute.Screen(ScreenId.E054)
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
