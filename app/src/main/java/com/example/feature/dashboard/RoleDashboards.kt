package com.example.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Iron
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.accounting.SyscohadaEngine
import com.example.core.design.KpiCard
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.DeliveryStatus
import com.example.core.model.GarmentStage
import com.example.core.model.MachineStatus
import com.example.core.model.Order
import com.example.core.model.OrderStatus
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.ScreenId
import com.example.core.security.RbacGuard
import com.example.feature.admin.SuperAdminSaasDashboardScreen
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.addCustomFeatureToPlan
import com.example.ui.applySaasPlanFeaturesToTenants
import com.example.ui.removeCustomFeatureFromPlan
import com.example.ui.resetRolePolicyToDefault
import com.example.ui.saveRolePolicy
import com.example.ui.saveSaasPlan
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber
import com.example.ui.toggleSaasPlanFeature
import com.example.ui.updateTenantSaasSubscription

data class DashboardFeedItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val badgeColor: Color,
    val trailingValue: String = "",
    val onClick: (() -> Unit)? = null
)

@Composable
fun Group03DashboardRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator,
    previewRoleArg: String? = null,
    onSelectOrder: (Order) -> Unit
) {
    val previewRole = if (state.currentRole == UserRole.SUPER_ADMIN && !previewRoleArg.isNullOrBlank()) {
        UserRole.entries.firstOrNull { it.name.equals(previewRoleArg, ignoreCase = true) }
    } else null

    val effectiveState = if (previewRole != null) {
        state.copy(currentRole = previewRole, isPlatformSuperAdmin = false)
    } else state

    when (screenId) {
        ScreenId.E025 -> Column(Modifier.fillMaxSize()) {
            if (previewRole != null) {
                SuperAdminPreviewBanner(previewRole) { navigator.openScreen(ScreenId.E035) }
            }
            DashboardScreen(
                state = effectiveState,
                onNavigateNewOrder = { navigator.openScreen(ScreenId.E054) },
                onNavigateCustomers = { navigator.openScreen(ScreenId.E036) },
                onNavigateScanner = { navigator.openScreen(ScreenId.E070) },
                onNavigatePrinters = { navigator.openScreen(ScreenId.E072) },
                onNavigateCash = { navigator.openScreen(ScreenId.E103) },
                onNavigateOrders = { navigator.openScreen(ScreenId.E052) },
                onNavigateCatalog = { navigator.openScreen(ScreenId.E046) },
                onSelectOrder = onSelectOrder
            )
        }

        ScreenId.E026 -> {
            val priorityOrders = effectiveState.workflow.orders
                .filter { it.status !in setOf(OrderStatus.REMISE.name, OrderStatus.ANNULEE.name) }
                .take(5)
                .map { ord ->
                    val st = OrderStatus.fromRaw(ord.status)
                    DashboardFeedItem(
                        id = ord.id,
                        title = "${ord.number} • ${ord.customerName}",
                        subtitle = "${ord.itemCount} article(s) • ${ord.createdAt.toAbidjanFormatted()}",
                        badge = st.labelFr,
                        badgeColor = if (st == OrderStatus.PRETE) SuccessGreen else RoyalBlue,
                        trailingValue = ord.totalXof.formatXof(),
                        onClick = { onSelectOrder(ord) }
                    )
                }
            RoleWorkspaceDashboard(
                tag = "dash_e026",
                role = UserRole.AGENCY_MANAGER,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Responsable d'agence",
                subtitle = "${effectiveState.activeAgency?.name ?: "Agence"} • Pilotage terrain & équipe",
                gradientColors = listOf(Color(0xFF0A2540), Color(0xFF0E6BA8)),
                kpi1 = Triple("CA du jour", effectiveState.kpis.todayRevenueXof.formatXof(), Icons.Filled.AttachMoney),
                kpi2 = Triple("En retard", effectiveState.kpis.overdueCount.toString(), Icons.Filled.Store),
                kpi3 = Triple("Prêtes retrait", effectiveState.kpis.readyCount.toString(), Icons.Filled.LocalLaundryService),
                kpi4 = Triple("Présents", effectiveState.ops.employees.count { it.presentToday }.toString(), Icons.Filled.Person),
                feedTitle = "Commandes prioritaires de l'agence",
                feedItems = priorityOrders,
                emptyFeedText = "Aucune commande en cours dans cette agence.",
                actions = listOf(
                    "Nouvelle commande" to ScreenId.E054,
                    "Planning atelier" to ScreenId.E093,
                    "Commandes en retard" to ScreenId.E069,
                    "Pointage équipe" to ScreenId.E136
                ),
                navigator = navigator
            )
        }

        ScreenId.E027 -> {
            val readyCounterOrders = effectiveState.workflow.orders
                .filter { it.isReadyForPickup() || it.status == OrderStatus.VALIDEE.name }
                .take(5)
                .map { ord ->
                    DashboardFeedItem(
                        id = ord.id,
                        title = "${ord.number} • ${ord.customerName}",
                        subtitle = if (ord.balanceXof > 0L) "Reste à encaisser : ${ord.balanceXof.formatXof()}" else "Soldée • Prête au retrait",
                        badge = OrderStatus.fromRaw(ord.status).labelFr,
                        badgeColor = if (ord.isReadyForPickup()) SuccessGreen else RoyalBlue,
                        trailingValue = "${ord.itemCount} pcs",
                        onClick = { onSelectOrder(ord) }
                    )
                }
            RoleWorkspaceDashboard(
                tag = "dash_e027",
                role = UserRole.RECEPTIONIST,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Réceptionniste",
                subtitle = "Comptoir d'accueil, dépôt express & remise clients",
                gradientColors = listOf(Color(0xFF0B3C5D), Color(0xFF00838F)),
                kpi1 = Triple("Dépôts du jour", effectiveState.kpis.todayOrdersCount.toString(), Icons.Filled.PointOfSale),
                kpi2 = Triple("Prêtes comptoir", effectiveState.kpis.readyCount.toString(), Icons.Filled.LocalLaundryService),
                kpi3 = Triple("Clients", effectiveState.core.customers.size.toString(), Icons.Filled.Person),
                kpi4 = Triple("Pièces suivies", "${effectiveState.workflow.garments.size} pcs", Icons.Filled.QrCodeScanner),
                feedTitle = "File comptoir (dépôts & retraits)",
                feedItems = readyCounterOrders,
                emptyFeedText = "Aucun dépôt ou retrait en attente au comptoir.",
                actions = listOf(
                    "Nouvelle commande" to ScreenId.E054,
                    "Retrait comptoir" to ScreenId.E095,
                    "Clients CRM" to ScreenId.E036,
                    "Scanner étiquette" to ScreenId.E070
                ),
                navigator = navigator
            )
        }

        ScreenId.E028 -> {
            val paymentFeed = effectiveState.finance.payments.take(5).map { pay ->
                DashboardFeedItem(
                    id = pay.id,
                    title = "${pay.orderNumber.ifBlank { pay.orderId }} • ${pay.method}",
                    subtitle = pay.providerRef.ifBlank { pay.createdAt.toAbidjanFormatted() },
                    badge = pay.status,
                    badgeColor = when (pay.status) {
                        "CONFIRME" -> SuccessGreen
                        "EN_ATTENTE" -> WarningAmber
                        else -> ErrorRedAccessible
                    },
                    trailingValue = pay.amountXof.formatXof(),
                    onClick = { navigator.openScreen(ScreenId.E103) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e028",
                role = UserRole.CASHIER,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Caissier",
                subtitle = if (effectiveState.openCashSession != null) "Session de caisse OUVERTE" else "Session de caisse FERMÉE",
                gradientColors = listOf(Color(0xFF10375C), Color(0xFF1B7F79)),
                kpi1 = Triple("Attendu caisse", (effectiveState.openCashSession?.expectedXof ?: 0L).formatXof(), Icons.Filled.Payments),
                kpi2 = Triple("Encaissé jour", effectiveState.kpis.todayCollectedXof.formatXof(), Icons.Filled.AttachMoney),
                kpi3 = Triple("Mobile Money", effectiveState.finance.payments.count { it.status == "EN_ATTENTE" }.toString(), Icons.Filled.PointOfSale),
                kpi4 = Triple("Créances clients", effectiveState.workflow.orders.sumOf { it.balanceXof }.formatXof(), Icons.Filled.AccountBalance),
                feedTitle = "Derniers encaissements & opérations",
                feedItems = paymentFeed,
                emptyFeedText = "Aucun paiement enregistré sur la session courante.",
                actions = listOf(
                    "Caisse active" to ScreenId.E103,
                    "Encaisser" to ScreenId.E104,
                    "Mobile Money" to ScreenId.E106,
                    "Clôturer caisse" to ScreenId.E110
                ),
                navigator = navigator
            )
        }

        ScreenId.E029 -> WorkshopSpecialtyDashboard(
            state = effectiveState,
            previewBannerRole = previewRole,
            onExitPreview = { navigator.openScreen(ScreenId.E035) },
            navigator = navigator
        )

        ScreenId.E030 -> {
            val tb = SyscohadaEngine.computeTrialBalance(effectiveState.finance.accounts, effectiveState.finance.journalEntries)
            val fs = SyscohadaEngine.computeFinancialStatements(tb)
            val entriesFeed = effectiveState.finance.journalEntries.take(5).map { je ->
                DashboardFeedItem(
                    id = je.id,
                    title = "${je.reference} • ${je.journalType}",
                    subtitle = je.description.ifBlank { "Période ${je.periodKey}" },
                    badge = je.status,
                    badgeColor = if (je.status == "VALIDE") SuccessGreen else RoyalBlue,
                    trailingValue = je.totalDebitXof.formatXof(),
                    onClick = { navigator.openScreen(ScreenId.E113) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e030",
                role = UserRole.ACCOUNTANT,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Comptable SYSCOHADA",
                subtitle = "Période ${SyscohadaEngine.currentPeriodKey()} • Contrôle & écritures",
                gradientColors = listOf(Color(0xFF1A237E), Color(0xFF283593)),
                kpi1 = Triple("Produits", fs.totalRevenueXof.formatXof(), Icons.Filled.AccountBalance),
                kpi2 = Triple("Charges", fs.totalExpensesXof.formatXof(), Icons.Filled.AttachMoney),
                kpi3 = Triple("Résultat net", fs.netIncomeXof.formatXof(), Icons.Filled.Payments),
                kpi4 = Triple("Trésorerie", fs.cashTreasuryXof.formatXof(), Icons.Filled.PointOfSale),
                feedTitle = "Dernières écritures comptables",
                feedItems = entriesFeed,
                emptyFeedText = "Aucune écriture SYSCOHADA enregistrée sur cette période.",
                actions = listOf(
                    "Journaux" to ScreenId.E113,
                    "Balance générale" to ScreenId.E117,
                    "Bilan & Résultat" to ScreenId.E121,
                    "Clôture période" to ScreenId.E123
                ),
                navigator = navigator
            )
        }

        ScreenId.E031 -> {
            val criticalItems = effectiveState.ops.stockItems
                .sortedBy { it.quantity - it.minThreshold }
                .take(5)
                .map { item ->
                    val isLow = item.quantity <= item.minThreshold
                    DashboardFeedItem(
                        id = item.id,
                        title = item.name,
                        subtitle = "Seuil min : ${item.minThreshold} ${item.unit}",
                        badge = if (isLow) "Critique" else "OK",
                        badgeColor = if (isLow) ErrorRedAccessible else SuccessGreen,
                        trailingValue = "${item.quantity} ${item.unit}",
                        onClick = { navigator.openScreen(ScreenId.E125) }
                    )
                }
            RoleWorkspaceDashboard(
                tag = "dash_e031",
                role = UserRole.STOCK_MANAGER,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Gestionnaire de stock",
                subtitle = "Consommables pressing, seuils critiques & fournisseurs",
                gradientColors = listOf(Color(0xFF1B4332), Color(0xFF2D6A4F)),
                kpi1 = Triple("Articles stock", effectiveState.ops.stockItems.size.toString(), Icons.Filled.Inventory),
                kpi2 = Triple("Alertes seuil", effectiveState.ops.stockItems.count { it.quantity <= it.minThreshold }.toString(), Icons.Filled.Store),
                kpi3 = Triple("Fournisseurs", effectiveState.ops.suppliers.size.toString(), Icons.Filled.LocalShipping),
                kpi4 = Triple("Achats en cours", effectiveState.ops.purchaseOrders.count { it.status == "COMMANDE" }.toString(), Icons.Filled.FactCheck),
                feedTitle = "Surveillance des consommables",
                feedItems = criticalItems,
                emptyFeedText = "Aucun consommable enregistré dans l'inventaire.",
                actions = listOf(
                    "Consommables" to ScreenId.E125,
                    "Alertes stock" to ScreenId.E132,
                    "Inventaire" to ScreenId.E128,
                    "Commandes achat" to ScreenId.E130
                ),
                navigator = navigator
            )
        }

        ScreenId.E032 -> {
            val activeMissions = effectiveState.ops.deliveries
                .filter { it.status != DeliveryStatus.LIVREE.name }
                .take(5)
                .map { del ->
                    val st = DeliveryStatus.fromRaw(del.status)
                    DashboardFeedItem(
                        id = del.id,
                        title = "${del.orderNumber.ifBlank { del.missionType }} • ${del.customerName}",
                        subtitle = del.address.ifBlank { del.customerPhone },
                        badge = st.labelFr,
                        badgeColor = when (st) {
                            DeliveryStatus.EN_COURS -> RoyalBlue
                            DeliveryStatus.ECHEC -> ErrorRedAccessible
                            else -> WarningAmber
                        },
                        trailingValue = del.feeXof.formatXof(),
                        onClick = { navigator.openScreen(ScreenId.E099) }
                    )
                }
            RoleWorkspaceDashboard(
                tag = "dash_e032",
                role = UserRole.DRIVER,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Livreur",
                subtitle = "Collectes, livraisons à domicile & preuves de remise",
                gradientColors = listOf(Color(0xFF3E2723), Color(0xFFBF360C)),
                kpi1 = Triple("Planifiées", effectiveState.ops.deliveries.count { it.status == DeliveryStatus.PLANIFIEE.name }.toString(), Icons.Filled.LocalShipping),
                kpi2 = Triple("En cours", effectiveState.ops.deliveries.count { it.status == DeliveryStatus.EN_COURS.name }.toString(), Icons.Filled.QrCodeScanner),
                kpi3 = Triple("Livrées", effectiveState.ops.deliveries.count { it.status == DeliveryStatus.LIVREE.name }.toString(), Icons.Filled.FactCheck),
                kpi4 = Triple("Échecs", effectiveState.ops.deliveries.count { it.status == DeliveryStatus.ECHEC.name }.toString(), Icons.Filled.Store),
                feedTitle = "Missions de tournée actives",
                feedItems = activeMissions,
                emptyFeedText = "Aucune collecte ou livraison planifiée pour le moment.",
                actions = listOf(
                    "Tournées du jour" to ScreenId.E099,
                    "Demandes livraison" to ScreenId.E098,
                    "Scanner retrait" to ScreenId.E070,
                    "Signalement échec" to ScreenId.E101
                ),
                navigator = navigator
            )
        }

        ScreenId.E033 -> {
            val clientOrders = effectiveState.workflow.orders.take(5).map { ord ->
                val st = OrderStatus.fromRaw(ord.status)
                DashboardFeedItem(
                    id = ord.id,
                    title = "${ord.number} • ${ord.itemCount} article(s)",
                    subtitle = ord.createdAt.toAbidjanFormatted(),
                    badge = st.labelFr,
                    badgeColor = if (ord.isReadyForPickup()) SuccessGreen else RoyalBlue,
                    trailingValue = if (ord.balanceXof > 0L) "Solde ${ord.balanceXof.formatXof()}" else "Réglée",
                    onClick = { navigator.openScreen(ScreenId.E149) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e033",
                role = UserRole.CLIENT,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Portail Client",
                subtitle = "Suivi en direct de vos dépôts, retraits & paiements",
                gradientColors = listOf(Color(0xFF004D40), Color(0xFF00897B)),
                kpi1 = Triple("Vos commandes", effectiveState.workflow.orders.size.toString(), Icons.Filled.LocalLaundryService),
                kpi2 = Triple("Prêtes au retrait", effectiveState.kpis.readyCount.toString(), Icons.Filled.FactCheck),
                kpi3 = Triple("Solde restant", effectiveState.workflow.orders.sumOf { it.balanceXof }.formatXof(), Icons.Filled.Payments),
                kpi4 = Triple("Notifications", effectiveState.ops.notifications.size.toString(), Icons.Filled.Person),
                feedTitle = "Mes commandes récentes",
                feedItems = clientOrders,
                emptyFeedText = "Vous n'avez aucune commande enregistrée pour l'instant.",
                actions = listOf(
                    "Mes commandes" to ScreenId.E149,
                    "Régler un solde" to ScreenId.E151,
                    "Réclamation" to ScreenId.E152,
                    "Catalogue tarifs" to ScreenId.E046
                ),
                navigator = navigator
            )
        }

        ScreenId.E034 -> {
            val auditFeed = effectiveState.ops.auditEvents
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
                .take(5)
                .map { ev ->
                    DashboardFeedItem(
                        id = ev.id,
                        title = ev.action,
                        subtitle = ev.summary,
                        badge = ev.entityType,
                        badgeColor = RoyalBlue,
                        trailingValue = ev.createdAt.toAbidjanFormatted(),
                        onClick = { navigator.openScreen(ScreenId.E163) }
                    )
                }
            RoleWorkspaceDashboard(
                tag = "dash_e034",
                role = UserRole.AUDITOR,
                state = effectiveState,
                previewBannerRole = previewRole,
                onExitPreview = { navigator.openScreen(ScreenId.E035) },
                title = "Tableau de bord • Auditeur",
                subtitle = "Lecture seule — Conformité, journaux & traçabilité immuable",
                gradientColors = listOf(Color(0xFF263238), Color(0xFF455A64)),
                kpi1 = Triple("Événements audit", effectiveState.ops.auditEvents.size.toString(), Icons.Filled.FactCheck),
                kpi2 = Triple("Écritures", effectiveState.finance.journalEntries.size.toString(), Icons.Filled.AccountBalance),
                kpi3 = Triple("Paiements", effectiveState.finance.payments.size.toString(), Icons.Filled.Payments),
                kpi4 = Triple("Sync attente", effectiveState.workflow.syncOps.count { it.state != "SYNCED" }.toString(), Icons.Filled.AdminPanelSettings),
                feedTitle = "Journal récent des actions sensibles",
                feedItems = auditFeed,
                emptyFeedText = "Aucun événement d'audit enregistré pour l'instant.",
                actions = listOf(
                    "Audit global" to ScreenId.E163,
                    "Grand livre" to ScreenId.E116,
                    "Rapprochement" to ScreenId.E111,
                    "Rapports ventes" to ScreenId.E140
                ),
                navigator = navigator
            )
        }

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
            onOpenScreen = { target -> navigator.openScreen(target) },
            onSaveRolePolicy = { policy -> viewModel.saveRolePolicy(policy) },
            onResetRolePolicy = { role -> viewModel.resetRolePolicyToDefault(role) },
            onPreviewRoleDashboard = { role ->
                val targetDash = PressingRoutes.dashboardScreenForRole(role)
                navigator.openScreen(targetDash, entityId = role.name)
            }
        )

        else -> RoleWorkspaceDashboard(
            tag = "dash_generic",
            role = effectiveState.currentRole,
            state = effectiveState,
            previewBannerRole = previewRole,
            onExitPreview = { navigator.openScreen(ScreenId.E035) },
            title = screenId.titleFr,
            subtitle = effectiveState.core.tenant?.name.orEmpty(),
            gradientColors = listOf(MidnightNavy, RoyalBlue),
            kpi1 = Triple("Commandes", effectiveState.workflow.orders.size.toString(), Icons.Filled.Store),
            kpi2 = Triple("En traitement", effectiveState.kpis.inTreatmentCount.toString(), Icons.Filled.LocalLaundryService),
            kpi3 = Triple("Prêtes", effectiveState.kpis.readyCount.toString(), Icons.Filled.FactCheck),
            kpi4 = Triple("CA jour", effectiveState.kpis.todayRevenueXof.formatXof(), Icons.Filled.AttachMoney),
            feedTitle = "Activité récente",
            feedItems = emptyList(),
            emptyFeedText = "Aucune activité récente.",
            actions = listOf("Commandes" to ScreenId.E052, "Atelier" to ScreenId.E081),
            navigator = navigator
        )
    }
}

@Composable
private fun WorkshopSpecialtyDashboard(
    state: PressingAppUiState,
    previewBannerRole: UserRole?,
    onExitPreview: () -> Unit,
    navigator: AppNavigator
) {
    val role = state.currentRole
    val garments = state.workflow.garments

    when (role) {
        UserRole.SORTER -> {
            val toSort = garments.filter { it.stage == GarmentStage.RECUE.name }
            val feed = toSort.take(5).map { g ->
                DashboardFeedItem(
                    id = g.id,
                    title = "${g.code} • ${g.articleName}",
                    subtitle = "${g.serviceType} • ${g.stainsNote.ifBlank { "Contrôle initial à faire" }}",
                    badge = if (g.express) "Express" else "Reçue",
                    badgeColor = if (g.express) ErrorRedAccessible else RoyalBlue,
                    trailingValue = g.orderNumber,
                    onClick = { navigator.openScreen(ScreenId.E082) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e029",
                role = UserRole.SORTER,
                state = state,
                previewBannerRole = previewBannerRole,
                onExitPreview = onExitPreview,
                title = "Poste Tri & Contrôle initial",
                subtitle = "Vérification des pièces entrantes, photos & affectation lavage",
                gradientColors = listOf(Color(0xFF0D47A1), Color(0xFF00838F)),
                kpi1 = Triple("À trier", toSort.size.toString(), Icons.Filled.Sort),
                kpi2 = Triple("Express urgents", toSort.count { it.express }.toString(), Icons.Filled.LocalLaundryService),
                kpi3 = Triple("Triées", garments.count { it.stage == GarmentStage.TRIEE.name }.toString(), Icons.Filled.FactCheck),
                kpi4 = Triple("Incidents", garments.count { it.damagedBlocked || it.stage == GarmentStage.INCIDENT.name }.toString(), Icons.Filled.QrCodeScanner),
                feedTitle = "File de tri immédiate",
                feedItems = feed,
                emptyFeedText = "Toutes les pièces reçues ont été triées.",
                actions = listOf(
                    "File de tri" to ScreenId.E082,
                    "Kanban atelier" to ScreenId.E081,
                    "Scanner pièce" to ScreenId.E070,
                    "Photos avant" to ScreenId.E061
                ),
                navigator = navigator
            )
        }

        UserRole.WASHER -> {
            val washQueue = garments.filter { it.stage in setOf(GarmentStage.TRIEE.name, GarmentStage.LAVAGE.name, GarmentStage.SECHAGE.name) }
            val brokenMachines = state.ops.machines.count { it.status == MachineStatus.PANNE.name }
            val feed = washQueue.take(5).map { g ->
                DashboardFeedItem(
                    id = g.id,
                    title = "${g.code} • ${g.articleName}",
                    subtitle = "${g.serviceType} • Lot ${g.batchId.ifBlank { "standard" }}",
                    badge = GarmentStage.fromRaw(g.stage).labelFr,
                    badgeColor = RoyalBlue,
                    trailingValue = g.orderNumber,
                    onClick = { navigator.openScreen(ScreenId.E083) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e029",
                role = UserRole.WASHER,
                state = state,
                previewBannerRole = previewBannerRole,
                onExitPreview = onExitPreview,
                title = "Poste Lavage & Séchage",
                subtitle = "Lavage eau, nettoyage à sec, lots et suivi machines",
                gradientColors = listOf(Color(0xFF01579B), Color(0xFF0288D1)),
                kpi1 = Triple("En lavage", garments.count { it.stage == GarmentStage.LAVAGE.name }.toString(), Icons.Filled.LocalLaundryService),
                kpi2 = Triple("En séchage", garments.count { it.stage == GarmentStage.SECHAGE.name }.toString(), Icons.Filled.Inventory),
                kpi3 = Triple("Machines OK", state.ops.machines.count { it.status == MachineStatus.DISPONIBLE.name || it.status == MachineStatus.EN_COURS.name }.toString(), Icons.Filled.PrecisionManufacturing),
                kpi4 = Triple("En panne", brokenMachines.toString(), Icons.Filled.Store),
                feedTitle = "File lavage & séchage",
                feedItems = feed,
                emptyFeedText = "Aucune pièce en attente de lavage ou séchage.",
                actions = listOf(
                    "File lavage" to ScreenId.E083,
                    "Machines atelier" to ScreenId.E138,
                    "Kanban atelier" to ScreenId.E081,
                    "Scanner pièce" to ScreenId.E070
                ),
                navigator = navigator
            )
        }

        UserRole.PRESSER -> {
            val pressQueue = garments.filter { it.stage in setOf(GarmentStage.SECHAGE.name, GarmentStage.REPASSAGE.name, GarmentStage.EMBALLEE.name) }
            val feed = pressQueue.take(5).map { g ->
                DashboardFeedItem(
                    id = g.id,
                    title = "${g.code} • ${g.articleName}",
                    subtitle = "Cintre / Emballage • ${g.specialInstructions.ifBlank { g.serviceType }}",
                    badge = GarmentStage.fromRaw(g.stage).labelFr,
                    badgeColor = TurquoiseTealAccessible,
                    trailingValue = g.orderNumber,
                    onClick = { navigator.openScreen(ScreenId.E087) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e029",
                role = UserRole.PRESSER,
                state = state,
                previewBannerRole = previewBannerRole,
                onExitPreview = onExitPreview,
                title = "Poste Repassage & Finition",
                subtitle = "Repassage soigné, cintre, housse et préparation contrôle qualité",
                gradientColors = listOf(Color(0xFF283593), Color(0xFF5C6BC0)),
                kpi1 = Triple("À repasser", garments.count { it.stage == GarmentStage.REPASSAGE.name }.toString(), Icons.Filled.Iron),
                kpi2 = Triple("Sorties séchage", garments.count { it.stage == GarmentStage.SECHAGE.name }.toString(), Icons.Filled.LocalLaundryService),
                kpi3 = Triple("Emballées", garments.count { it.stage == GarmentStage.EMBALLEE.name }.toString(), Icons.Filled.Inventory),
                kpi4 = Triple("Express", pressQueue.count { it.express }.toString(), Icons.Filled.FactCheck),
                feedTitle = "File repassage & finition",
                feedItems = feed,
                emptyFeedText = "Aucune pièce en attente de repassage.",
                actions = listOf(
                    "File repassage" to ScreenId.E087,
                    "Kanban atelier" to ScreenId.E081,
                    "Rangement racks" to ScreenId.E090,
                    "Scanner pièce" to ScreenId.E070
                ),
                navigator = navigator
            )
        }

        UserRole.QUALITY_CONTROLLER -> {
            val qcQueue = garments.filter {
                it.stage in setOf(GarmentStage.CONTROLE.name, GarmentStage.REPRISE.name, GarmentStage.INCIDENT.name) || it.damagedBlocked
            }
            val feed = qcQueue.take(5).map { g ->
                val isIssue = g.damagedBlocked || g.stage in setOf(GarmentStage.REPRISE.name, GarmentStage.INCIDENT.name)
                DashboardFeedItem(
                    id = g.id,
                    title = "${g.code} • ${g.articleName}",
                    subtitle = g.reworkReason.ifBlank { g.stainsNote.ifBlank { "Inspection finale avant remise" } },
                    badge = GarmentStage.fromRaw(g.stage).labelFr,
                    badgeColor = if (isIssue) ErrorRedAccessible else SuccessGreen,
                    trailingValue = g.orderNumber,
                    onClick = { navigator.openScreen(ScreenId.E088) }
                )
            }
            RoleWorkspaceDashboard(
                tag = "dash_e029",
                role = UserRole.QUALITY_CONTROLLER,
                state = state,
                previewBannerRole = previewBannerRole,
                onExitPreview = onExitPreview,
                title = "Poste Contrôle Qualité",
                subtitle = "Validation finale, gestion des reprises et blocage incidents",
                gradientColors = listOf(Color(0xFF004D40), Color(0xFF00796B)),
                kpi1 = Triple("À contrôler", garments.count { it.stage == GarmentStage.CONTROLE.name }.toString(), Icons.Filled.FactCheck),
                kpi2 = Triple("Reprises", garments.count { it.stage == GarmentStage.REPRISE.name }.toString(), Icons.Filled.LocalLaundryService),
                kpi3 = Triple("Incidents", garments.count { it.damagedBlocked || it.stage == GarmentStage.INCIDENT.name }.toString(), Icons.Filled.Store),
                kpi4 = Triple("Validées", garments.count { it.qualityPassed }.toString(), Icons.Filled.QrCodeScanner),
                feedTitle = "Pièces à inspecter & reprises",
                feedItems = feed,
                emptyFeedText = "Aucune pièce en attente d'inspection qualité.",
                actions = listOf(
                    "Contrôle qualité" to ScreenId.E088,
                    "Reprises & incidents" to ScreenId.E089,
                    "Kanban atelier" to ScreenId.E081,
                    "Scanner pièce" to ScreenId.E070
                ),
                navigator = navigator
            )
        }

        else -> {
            RoleWorkspaceDashboard(
                tag = "dash_e029",
                role = role,
                state = state,
                previewBannerRole = previewBannerRole,
                onExitPreview = onExitPreview,
                title = "Accueil Atelier & Production",
                subtitle = "Tri, lavage, séchage, repassage, contrôle qualité",
                gradientColors = listOf(MidnightNavy, RoyalBlue),
                kpi1 = Triple("Pièces actives", state.kpis.activeGarmentsCount.toString(), Icons.Filled.LocalLaundryService),
                kpi2 = Triple("À trier", garments.count { it.stage == "RECUE" }.toString(), Icons.Filled.Inventory),
                kpi3 = Triple("Contrôle qualité", garments.count { it.stage == "CONTROLE" }.toString(), Icons.Filled.FactCheck),
                kpi4 = Triple("Incidents / Reprises", garments.count { it.stage in setOf("REPRISE", "INCIDENT") || it.damagedBlocked }.toString(), Icons.Filled.QrCodeScanner),
                feedTitle = "Pièces en production",
                feedItems = emptyList(),
                emptyFeedText = "Aucune pièce en cours dans l'atelier.",
                actions = listOf(
                    "Kanban atelier" to ScreenId.E081,
                    "File de tri" to ScreenId.E082,
                    "Contrôle qualité" to ScreenId.E088,
                    "Scanner pièce" to ScreenId.E070
                ),
                navigator = navigator
            )
        }
    }
}

@Composable
private fun SuperAdminPreviewBanner(
    previewRole: UserRole,
    onExitPreview: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("superadmin_preview_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                Text(
                    text = "Aperçu Super-Admin : ${previewRole.labelFr}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onExitPreview,
                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
            ) {
                Text("Quitter")
            }
        }
    }
}

@Composable
private fun RoleWorkspaceDashboard(
    tag: String,
    role: UserRole,
    state: PressingAppUiState,
    previewBannerRole: UserRole?,
    onExitPreview: () -> Unit,
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    kpi1: Triple<String, String, ImageVector>,
    kpi2: Triple<String, String, ImageVector>,
    kpi3: Triple<String, String, ImageVector>,
    kpi4: Triple<String, String, ImageVector>,
    feedTitle: String,
    feedItems: List<DashboardFeedItem>,
    emptyFeedText: String,
    actions: List<Pair<String, ScreenId>>,
    navigator: AppNavigator
) {
    val policy: RoleAccessPolicy = RbacGuard.resolvePolicy(role, state.saasAdmin.rolePolicies)
    val allowedActions = actions.filter { (_, screenTarget) ->
        state.canAccessScreen(screenTarget)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (previewBannerRole != null) {
            SuperAdminPreviewBanner(previewBannerRole, onExitPreview)
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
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
                                .background(Brush.linearGradient(gradientColors))
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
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
                                                color = Color.White.copy(alpha = 0.86f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = TurquoiseTeal.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = role.shortLabelFr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "Droits Super-Admin : ${policy.resolvedPermissions().size} permissions • ${policy.resolvedModules().size} modules • Remise max ${policy.maxDiscountPercent}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.94f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("${tag}_rbac_summary")
                                        )
                                    }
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

                item { SectionHeader("Accès directs autorisés") }
                item {
                    if (allowedActions.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Aucun raccourci actif : vos droits sont actuellement restreints en lecture par le Super-Admin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allowedActions.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEachIndexed { index, (label, target) ->
                                        val mod = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("dash_action_${target.code.lowercase()}")
                                        if (index == 0) {
                                            Button(onClick = { navigator.openScreen(target) }, modifier = mod) {
                                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        } else {
                                            OutlinedButton(onClick = { navigator.openScreen(target) }, modifier = mod) {
                                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item { SectionHeader(feedTitle) }
                if (feedItems.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = emptyFeedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(feedItems, key = { it.id }) { item ->
                        ElevatedCard(
                            onClick = { item.onClick?.invoke() },
                            enabled = item.onClick != null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        StatusChip(label = item.badge, color = item.badgeColor)
                                    }
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (item.trailingValue.isNotBlank()) {
                                    Text(
                                        text = item.trailingValue,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalBlue,
                                        maxLines = 1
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
