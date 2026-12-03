package com.example.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.MidnightNavy
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.accounting.SyscohadaEngine
import com.example.core.design.KpiCard
import com.example.core.design.SectionHeader
import com.example.core.model.DeliveryStatus
import com.example.core.model.Order
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.feature.admin.SuperAdminSaasDashboardScreen
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.addCustomFeatureToPlan
import com.example.ui.applySaasPlanFeaturesToTenants
import com.example.ui.removeCustomFeatureFromPlan
import com.example.ui.saveSaasPlan
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber
import com.example.ui.toggleSaasPlanFeature
import com.example.ui.updateTenantSaasSubscription

@Composable
fun Group03DashboardRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator,
    onSelectOrder: (Order) -> Unit
) {
    when (screenId) {
        ScreenId.E025 -> DashboardScreen(
            state = state,
            onNavigateNewOrder = { navigator.openScreen(ScreenId.E054) },
            onNavigateCustomers = { navigator.openScreen(ScreenId.E036) },
            onNavigateScanner = { navigator.openScreen(ScreenId.E070) },
            onNavigatePrinters = { navigator.openScreen(ScreenId.E072) },
            onNavigateCash = { navigator.openScreen(ScreenId.E103) },
            onNavigateOrders = { navigator.openScreen(ScreenId.E052) },
            onNavigateCatalog = { navigator.openScreen(ScreenId.E046) },
            onSelectOrder = onSelectOrder
        )
        ScreenId.E026 -> RoleWorkspaceDashboard(
            tag = "dash_e026",
            title = "Accueil Responsable d'agence",
            subtitle = "${state.activeAgency?.name ?: "Agence"} • Pilotage terrain",
            kpi1 = Triple("CA du jour", state.kpis.todayRevenueXof.formatXof(), Icons.Filled.AttachMoney),
            kpi2 = Triple("En retard", state.kpis.overdueCount.toString(), Icons.Filled.Store),
            kpi3 = Triple("Prêtes retrait", state.kpis.readyCount.toString(), Icons.Filled.LocalLaundryService),
            kpi4 = Triple("Présents", state.ops.employees.count { it.presentToday }.toString(), Icons.Filled.Person),
            actions = listOf(
                "Nouvelle commande" to ScreenId.E054,
                "Planning atelier" to ScreenId.E093,
                "Commandes en retard" to ScreenId.E069,
                "Pointage équipe" to ScreenId.E136
            ),
            navigator = navigator
        )
        ScreenId.E027 -> RoleWorkspaceDashboard(
            tag = "dash_e027",
            title = "Accueil Réceptionniste",
            subtitle = "Comptoir d'accueil, dépôt & retrait rapide",
            kpi1 = Triple("Dépôts du jour", state.kpis.todayOrdersCount.toString(), Icons.Filled.PointOfSale),
            kpi2 = Triple("Prêtes au comptoir", state.kpis.readyCount.toString(), Icons.Filled.LocalLaundryService),
            kpi3 = Triple("Clients", state.core.customers.size.toString(), Icons.Filled.Person),
            kpi4 = Triple("Scanner QR", "${state.workflow.garments.size} pcs", Icons.Filled.QrCodeScanner),
            actions = listOf(
                "Nouvelle commande" to ScreenId.E054,
                "Retrait comptoir" to ScreenId.E095,
                "Clients" to ScreenId.E036,
                "Scanner universel" to ScreenId.E070
            ),
            navigator = navigator
        )
        ScreenId.E028 -> RoleWorkspaceDashboard(
            tag = "dash_e028",
            title = "Accueil Caissier",
            subtitle = if (state.openCashSession != null) "Caisse OUVERTE" else "Caisse FERMÉE",
            kpi1 = Triple("Attendu caisse", (state.openCashSession?.expectedXof ?: 0L).formatXof(), Icons.Filled.Payments),
            kpi2 = Triple("Encaissé jour", state.kpis.todayCollectedXof.formatXof(), Icons.Filled.AttachMoney),
            kpi3 = Triple("Mobile Money attente", state.finance.payments.count { it.status == "EN_ATTENTE" }.toString(), Icons.Filled.PointOfSale),
            kpi4 = Triple("Créances clients", state.workflow.orders.sumOf { it.balanceXof }.formatXof(), Icons.Filled.AccountBalance),
            actions = listOf(
                "Caisse active" to ScreenId.E103,
                "Encaisser" to ScreenId.E104,
                "Mobile Money" to ScreenId.E106,
                "Clôturer caisse" to ScreenId.E110
            ),
            navigator = navigator
        )
        ScreenId.E029 -> RoleWorkspaceDashboard(
            tag = "dash_e029",
            title = "Accueil Atelier & Production",
            subtitle = "Tri, lavage, séchage, repassage, contrôle qualité",
            kpi1 = Triple("Pièces actives", state.kpis.activeGarmentsCount.toString(), Icons.Filled.LocalLaundryService),
            kpi2 = Triple("À trier", state.workflow.garments.count { it.stage == "RECUE" }.toString(), Icons.Filled.Inventory),
            kpi3 = Triple("Contrôle qualité", state.workflow.garments.count { it.stage == "CONTROLE" }.toString(), Icons.Filled.FactCheck),
            kpi4 = Triple("Incidents / Reprises", state.workflow.garments.count { it.stage in setOf("REPRISE", "INCIDENT") || it.damagedBlocked }.toString(), Icons.Filled.QrCodeScanner),
            actions = listOf(
                "Kanban atelier" to ScreenId.E081,
                "File de tri" to ScreenId.E082,
                "Contrôle qualité" to ScreenId.E088,
                "Scanner pièce" to ScreenId.E070
            ),
            navigator = navigator
        )
        ScreenId.E030 -> {
            val tb = SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries)
            val fs = SyscohadaEngine.computeFinancialStatements(tb)
            RoleWorkspaceDashboard(
                tag = "dash_e030",
                title = "Accueil Comptable SYSCOHADA",
                subtitle = "Période ${SyscohadaEngine.currentPeriodKey()}",
                kpi1 = Triple("Produits", fs.totalRevenueXof.formatXof(), Icons.Filled.AccountBalance),
                kpi2 = Triple("Charges", fs.totalExpensesXof.formatXof(), Icons.Filled.AttachMoney),
                kpi3 = Triple("Résultat net", fs.netIncomeXof.formatXof(), Icons.Filled.Payments),
                kpi4 = Triple("Trésorerie", fs.cashTreasuryXof.formatXof(), Icons.Filled.PointOfSale),
                actions = listOf(
                    "Journaux" to ScreenId.E113,
                    "Balance générale" to ScreenId.E117,
                    "Bilan & Résultat" to ScreenId.E121,
                    "Clôture période" to ScreenId.E123
                ),
                navigator = navigator
            )
        }
        ScreenId.E031 -> RoleWorkspaceDashboard(
            tag = "dash_e031",
            title = "Accueil Stock & Approvisionnements",
            subtitle = "Consommables pressing, fournisseurs et seuils",
            kpi1 = Triple("Articles stock", state.ops.stockItems.size.toString(), Icons.Filled.Inventory),
            kpi2 = Triple("Alertes seuil", state.ops.stockItems.count { it.quantity <= it.minThreshold }.toString(), Icons.Filled.Store),
            kpi3 = Triple("Fournisseurs", state.ops.suppliers.size.toString(), Icons.Filled.LocalShipping),
            kpi4 = Triple("Commandes en cours", state.ops.purchaseOrders.count { it.status == "COMMANDE" }.toString(), Icons.Filled.FactCheck),
            actions = listOf(
                "Consommables" to ScreenId.E125,
                "Alertes stock" to ScreenId.E132,
                "Inventaire" to ScreenId.E128,
                "Commandes achat" to ScreenId.E130
            ),
            navigator = navigator
        )
        ScreenId.E032 -> RoleWorkspaceDashboard(
            tag = "dash_e032",
            title = "Accueil Livreur",
            subtitle = "Collectes et livraisons à domicile",
            kpi1 = Triple("Planifiées", state.ops.deliveries.count { it.status == DeliveryStatus.PLANIFIEE.name }.toString(), Icons.Filled.LocalShipping),
            kpi2 = Triple("En cours", state.ops.deliveries.count { it.status == DeliveryStatus.EN_COURS.name }.toString(), Icons.Filled.QrCodeScanner),
            kpi3 = Triple("Livrées", state.ops.deliveries.count { it.status == DeliveryStatus.LIVREE.name }.toString(), Icons.Filled.FactCheck),
            kpi4 = Triple("Échecs", state.ops.deliveries.count { it.status == DeliveryStatus.ECHEC.name }.toString(), Icons.Filled.Store),
            actions = listOf(
                "Tournées du jour" to ScreenId.E099,
                "Demandes livraison" to ScreenId.E098,
                "Scanner retrait" to ScreenId.E070,
                "Signalement échec" to ScreenId.E101
            ),
            navigator = navigator
        )
        ScreenId.E033 -> RoleWorkspaceDashboard(
            tag = "dash_e033",
            title = "Portail Client",
            subtitle = "Suivi en direct de vos dépôts et paiements",
            kpi1 = Triple("Vos commandes", state.workflow.orders.size.toString(), Icons.Filled.LocalLaundryService),
            kpi2 = Triple("Prêtes au retrait", state.kpis.readyCount.toString(), Icons.Filled.FactCheck),
            kpi3 = Triple("Solde restant", state.workflow.orders.sumOf { it.balanceXof }.formatXof(), Icons.Filled.Payments),
            kpi4 = Triple("Notifications", state.ops.notifications.size.toString(), Icons.Filled.Person),
            actions = listOf(
                "Mes commandes" to ScreenId.E149,
                "Régler un solde" to ScreenId.E151,
                "Réclamation" to ScreenId.E152,
                "Catalogue tarifs" to ScreenId.E046
            ),
            navigator = navigator
        )
        ScreenId.E034 -> RoleWorkspaceDashboard(
            tag = "dash_e034",
            title = "Accueil Auditeur",
            subtitle = "Lecture seule — Conformité, journaux & traçabilité",
            kpi1 = Triple("Événements audit", state.ops.auditEvents.size.toString(), Icons.Filled.FactCheck),
            kpi2 = Triple("Écritures", state.finance.journalEntries.size.toString(), Icons.Filled.AccountBalance),
            kpi3 = Triple("Paiements", state.finance.payments.size.toString(), Icons.Filled.Payments),
            kpi4 = Triple("Sync en attente", state.workflow.syncOps.count { it.state != "SYNCED" }.toString(), Icons.Filled.AdminPanelSettings),
            actions = listOf(
                "Audit global" to ScreenId.E163,
                "Grand livre" to ScreenId.E116,
                "Rapprochement" to ScreenId.E111,
                "Rapports ventes" to ScreenId.E140
            ),
            navigator = navigator
        )
        ScreenId.E035 -> SuperAdminSaasDashboardScreen(
            state = state,
            onTogglePlanFeature = { plan, featureKey, enabled ->
                viewModel.toggleSaasPlanFeature(plan, featureKey, enabled)
            },
            onAddCustomFeature = { plan, label, enableNow ->
                viewModel.addCustomFeatureToPlan(plan, label, enableNow)
            },
            onRemoveCustomFeature = { plan, label ->
                viewModel.removeCustomFeatureFromPlan(plan, label)
            },
            onSavePlan = { plan -> viewModel.saveSaasPlan(plan) },
            onApplyPlanToTenants = { plan -> viewModel.applySaasPlanFeaturesToTenants(plan) },
            onUpdateTenantSubscription = { tenantId, planCode, status, modules ->
                viewModel.updateTenantSaasSubscription(tenantId, planCode, status, modules)
            },
            onSwitchTenant = { tenantId -> viewModel.switchActiveTenant(tenantId) },
            onOpenScreen = { target -> navigator.openScreen(target) }
        )
        else -> RoleWorkspaceDashboard(
            tag = "dash_generic",
            title = screenId.titleFr,
            subtitle = state.core.tenant?.name.orEmpty(),
            kpi1 = Triple("Commandes", state.workflow.orders.size.toString(), Icons.Filled.Store),
            kpi2 = Triple("En traitement", state.kpis.inTreatmentCount.toString(), Icons.Filled.LocalLaundryService),
            kpi3 = Triple("Prêtes", state.kpis.readyCount.toString(), Icons.Filled.FactCheck),
            kpi4 = Triple("CA jour", state.kpis.todayRevenueXof.formatXof(), Icons.Filled.AttachMoney),
            actions = listOf("Commandes" to ScreenId.E052, "Atelier" to ScreenId.E081),
            navigator = navigator
        )
    }
}

@Composable
private fun RoleWorkspaceDashboard(
    tag: String,
    title: String,
    subtitle: String,
    kpi1: Triple<String, String, ImageVector>,
    kpi2: Triple<String, String, ImageVector>,
    kpi3: Triple<String, String, ImageVector>,
    kpi4: Triple<String, String, ImageVector>,
    actions: List<Pair<String, ScreenId>>,
    navigator: AppNavigator
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag(tag),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(MidnightNavy, RoyalBlue)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 600.dp) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(kpi1.first, kpi1.second, kpi1.third, Modifier.weight(1f), RoyalBlue)
                            KpiCard(kpi2.first, kpi2.second, kpi2.third, Modifier.weight(1f), TurquoiseTealAccessible)
                            KpiCard(kpi3.first, kpi3.second, kpi3.third, Modifier.weight(1f), SuccessGreen)
                            KpiCard(kpi4.first, kpi4.second, kpi4.third, Modifier.weight(1f), WarningAmber)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard(kpi1.first, kpi1.second, kpi1.third, Modifier.weight(1f), RoyalBlue)
                                KpiCard(kpi2.first, kpi2.second, kpi2.third, Modifier.weight(1f), TurquoiseTealAccessible)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard(kpi3.first, kpi3.second, kpi3.third, Modifier.weight(1f), SuccessGreen)
                                KpiCard(kpi4.first, kpi4.second, kpi4.third, Modifier.weight(1f), WarningAmber)
                            }
                        }
                    }
                }
            }
            item { SectionHeader("Accès directs métier") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEachIndexed { index, (label, target) ->
                                val mod = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                if (index == 0) {
                                    Button(onClick = { navigator.openScreen(target) }, modifier = mod) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    OutlinedButton(onClick = { navigator.openScreen(target) }, modifier = mod) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
