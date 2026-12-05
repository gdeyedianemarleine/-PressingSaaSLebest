package com.example.feature.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PriceCheck
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.SectionHeader
import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.UserRole
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.PressingRoute
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState

data class MoreMenuItem(
    val routeKey: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val target: PressingRoute,
    val visible: Boolean = true
)

@Composable
fun MoreHubScreen(
    state: PressingAppUiState,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    navigator: AppNavigator,
    onSignOut: () -> Unit
) {
    val isSuperAdmin = state.currentRole == UserRole.SUPER_ADMIN || state.isPlatformSuperAdmin
    val roleEnabled = state.activeRolePolicy.enabled
    val canLaundryServices = isSuperAdmin || (
        roleEnabled && (
            state.currentRole == UserRole.CLIENT ||
                state.can(AppPermission.CREATE_ORDER)
            ) && state.isModuleEnabled(FeatureModule.M05.code)
        )
    val canQuickDash = isSuperAdmin || (
        roleEnabled &&
            state.currentRole in setOf(UserRole.OWNER, UserRole.ADMIN, UserRole.AGENCY_MANAGER, UserRole.RECEPTIONIST) &&
            state.canAccessScreen(ScreenId.E003)
        )
    val menuItems = listOf(
        MoreMenuItem("super_admin_saas", "Console Super-Admin SaaS", "Abonnements, pressings & gestion RBAC stricte", Icons.Filled.AdminPanelSettings, PressingRoute.Screen(ScreenId.E035), isSuperAdmin),
        MoreMenuItem("laundry_services", "Services & Commandes", "Grille lavage, nettoyage à sec, repassage & sync cloud", Icons.Filled.LocalLaundryService, PressingRoute.LaundryServices, canLaundryServices),
        MoreMenuItem("dashboard_e003", "Tableau de bord rapide", "Nouvelle commande, stocks, atelier & accès directs", Icons.Filled.Dashboard, PressingRoute.Screen(ScreenId.E003), canQuickDash),
        MoreMenuItem("catalog", "Vêtements & Tarifs", "Ajouter, modifier vêtements, catégories et prix FCFA", Icons.Filled.PriceCheck, PressingRoute.Screen(ScreenId.E046), state.canAccessScreen(ScreenId.E046) && state.isModuleEnabled(FeatureModule.M04.code)),
        MoreMenuItem("customers", "Clients & CRM", "Fiches clients, doublons, soldes et fidélité", Icons.Filled.People, PressingRoute.Screen(ScreenId.E036), state.canAccessScreen(ScreenId.E036) && state.isModuleEnabled(FeatureModule.M03.code)),
        MoreMenuItem("cash", "Caisse & Paiements", "Sessions, encaissements, Mobile Money et clôture", Icons.Filled.Payments, PressingRoute.Screen(ScreenId.E103), state.canAccessScreen(ScreenId.E103) && state.isModuleEnabled(FeatureModule.M10.code)),
        MoreMenuItem("accounting", "Comptabilité SYSCOHADA", "Journaux, balance, immobilisations, TVA et clôture", Icons.Filled.AccountBalance, PressingRoute.Screen(ScreenId.E113), state.canAccessScreen(ScreenId.E113) && state.isModuleEnabled(FeatureModule.M11.code)),
        MoreMenuItem("printers", "Impression & Documents", "Tickets 58/80mm, étiquettes et file d'impression", Icons.Filled.Print, PressingRoute.Screen(ScreenId.E072), state.canAccessScreen(ScreenId.E072) && state.isModuleEnabled(FeatureModule.M07.code)),
        MoreMenuItem("deliveries", "Retrait & Livraison", "Comptoir, retrait partiel, tournées et preuves", Icons.Filled.LocalShipping, PressingRoute.Screen(ScreenId.E098), state.canAccessScreen(ScreenId.E098) && state.isModuleEnabled(FeatureModule.M09.code)),
        MoreMenuItem("inventory", "Stocks & Achats", "Consommables, inventaire et fournisseurs", Icons.Filled.Inventory, PressingRoute.Screen(ScreenId.E125), state.canAccessScreen(ScreenId.E125) && state.isModuleEnabled(FeatureModule.M12.code)),
        MoreMenuItem("staff_machines", "Personnel & Équipements", "Pointage, planning et maintenance machines", Icons.Filled.Badge, PressingRoute.Screen(ScreenId.E133), state.canAccessScreen(ScreenId.E133) && state.isModuleEnabled(FeatureModule.M13.code)),
        MoreMenuItem("reports", "Rapports & Analyses", "Ventes, production, rentabilité et exports CSV", Icons.Filled.Assessment, PressingRoute.Screen(ScreenId.E140), state.canAccessScreen(ScreenId.E140) && state.isModuleEnabled(FeatureModule.M14.code)),
        MoreMenuItem(
            "notifications_portal",
            "Notifications & Portail",
            "SMS, WhatsApp, modèles et suivi client",
            Icons.Filled.Notifications,
            PressingRoute.Screen(if (state.currentRole == UserRole.CLIENT) ScreenId.E149 else ScreenId.E145),
            state.canAccessScreen(if (state.currentRole == UserRole.CLIENT) ScreenId.E149 else ScreenId.E145) && state.isModuleEnabled(FeatureModule.M15.code)
        ),
        MoreMenuItem("ai_assistant", "Assistant IA", "Analyse, vision, détection d'anomalies et prévisions", Icons.Filled.AutoAwesome, PressingRoute.Screen(ScreenId.E153), state.canAccessScreen(ScreenId.E153) && state.isModuleEnabled(FeatureModule.M16.code)),
        MoreMenuItem("company_settings", "Entreprise & Agences", "Identité commerciale, agences et paramètres", Icons.Filled.Business, PressingRoute.Screen(ScreenId.E016), state.canAccessScreen(ScreenId.E016)),
        MoreMenuItem("security_admin", "Sécurité & Accès", "Collaborateurs, verrouillage PIN et sessions", Icons.Filled.Security, PressingRoute.Screen(ScreenId.E012), state.canAccessScreen(ScreenId.E012)),
        MoreMenuItem("technical_admin", "Synchronisation & Paramètres", "Hors connexion, sauvegardes, confidentialité et aide", Icons.Filled.SettingsApplications, PressingRoute.Screen(ScreenId.E164), state.canAccessScreen(ScreenId.E164))
    ).filter { it.visible }

    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val columns = if (maxWidth >= 600.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val displayName = state.profile?.displayName?.takeIf { it.isNotBlank() } ?: "Utilisateur"
                val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "PP" }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${state.currentRole.labelFr} • ${state.core.tenant?.name ?: "Pressing"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isSuperAdmin) {
                                        "Super-Admin : accès complet et gouvernance RBAC stricte"
                                    } else {
                                        "Droits Super-Admin : ${state.activeRolePolicy.resolvedPermissions().size} permissions • ${state.activeRolePolicy.resolvedModules().size} modules • Remise max ${state.maxDiscountPercent}%"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Mode sombre", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(checked = isDarkTheme, onCheckedChange = onToggleDarkTheme)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = onLockNow, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Verrouiller", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(onClick = onSignOut, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("sign_out_button")) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Déconnexion", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
            item { SectionHeader(title = "Espaces de gestion") }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    menuItems.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                MoreMenuItemCard(
                                    item = item,
                                    onClick = { navigator.open(item.target) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuItemCard(
    item: MoreMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.testTag("more_item_${item.routeKey}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
