package com.example.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.ChartSlice
import com.example.core.design.EmptyStateView
import com.example.core.design.HorizontalBarChartCard
import com.example.core.design.KpiCard
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Order
import com.example.core.model.OrderStatus
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun DashboardScreen(
    state: PressingAppUiState,
    onNavigateNewOrder: () -> Unit,
    onNavigateCustomers: () -> Unit,
    onNavigateScanner: () -> Unit,
    onNavigatePrinters: () -> Unit,
    onNavigateCash: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateCatalog: () -> Unit,
    onSelectOrder: (Order) -> Unit
) {
    val recentOrders = state.workflow.orders.take(5)
    val lowStockCount = state.ops.stockItems.count { it.quantity <= it.minThreshold }
    val activePolicy = state.activeRolePolicy
    val isAdminRole = state.currentRole == UserRole.ADMIN
    val heroTitle = if (isAdminRole) "ADMINISTRATION PRESSING" else "PRESSING PRO • DIRECTION"
    val canCreateOrder = state.can(AppPermission.CREATE_ORDER) && state.canAccessScreen(ScreenId.E054)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .testTag(if (isAdminRole) "dash_e025_admin" else "dash_e025"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Hero header card tailored to OWNER vs ADMIN with strict RBAC badge
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    if (isAdminRole) listOf(Color(0xFF0E2A47), Color(0xFF1565C0))
                                    else listOf(MidnightNavy, RoyalBlue)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = heroTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${state.core.tenant?.name ?: "Pressing"} • ${state.activeAgency?.name ?: "Agence"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = TurquoiseTeal,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = state.currentRole.shortLabelFr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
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
                                        text = "Droits Super-Admin : ${activePolicy.resolvedPermissions().size} permissions • ${activePolicy.resolvedModules().size} modules • Remise max ${state.maxDiscountPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.94f),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Chiffre d'affaires du jour",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = state.kpis.todayRevenueXof.formatXof(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.testTag("dashboard_today_revenue")
                                )
                            }

                            if (canCreateOrder) {
                                Button(
                                    onClick = onNavigateNewOrder,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TurquoiseTeal,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("dashboard_new_order_cta")
                                ) {
                                    Icon(Icons.Filled.AddCircle, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Nouvelle commande",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.core.catalogItems.isNotEmpty() && state.core.tenant?.catalogConfirmed == false && state.canAccessScreen(ScreenId.E046)) {
                item {
                    Surface(
                        color = WarningAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tarifs en attente de confirmation",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = WarningAmber
                                )
                                Text(
                                    text = "Vérifiez et activez votre grille tarifaire FCFA.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = onNavigateCatalog) {
                                Text("Vérifier")
                            }
                        }
                    }
                }
            }

            // Adaptive KPI Grid (4 columns on wide screens, 2x2 on compact)
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val wide = maxWidth >= 600.dp
                    if (wide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiCard(
                                title = "Commandes",
                                value = state.kpis.todayOrdersCount.toString(),
                                icon = Icons.Filled.Inventory2,
                                accentColor = RoyalBlue,
                                subtitle = "Aujourd'hui",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateOrders
                            )
                            KpiCard(
                                title = "En traitement",
                                value = state.kpis.inTreatmentCount.toString(),
                                icon = Icons.Filled.LocalLaundryService,
                                accentColor = TurquoiseTeal,
                                subtitle = "Atelier actif",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateScanner
                            )
                            KpiCard(
                                title = "Prêtes",
                                value = state.kpis.readyCount.toString(),
                                icon = Icons.Filled.CheckCircle,
                                accentColor = SuccessGreen,
                                subtitle = "À remettre",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateOrders
                            )
                            KpiCard(
                                title = "En retard",
                                value = state.kpis.overdueCount.toString(),
                                icon = Icons.Filled.Schedule,
                                accentColor = if (state.kpis.overdueCount > 0) ErrorRed else WarningAmber,
                                subtitle = "Délai dépassé",
                                modifier = Modifier.weight(1f),
                                onClick = onNavigateOrders
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiCard(
                                    title = "Commandes",
                                    value = state.kpis.todayOrdersCount.toString(),
                                    icon = Icons.Filled.Inventory2,
                                    accentColor = RoyalBlue,
                                    subtitle = "Aujourd'hui",
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateOrders
                                )
                                KpiCard(
                                    title = "En traitement",
                                    value = state.kpis.inTreatmentCount.toString(),
                                    icon = Icons.Filled.LocalLaundryService,
                                    accentColor = TurquoiseTeal,
                                    subtitle = "Atelier actif",
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateScanner
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KpiCard(
                                    title = "Prêtes",
                                    value = state.kpis.readyCount.toString(),
                                    icon = Icons.Filled.CheckCircle,
                                    accentColor = SuccessGreen,
                                    subtitle = "À remettre",
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateOrders
                                )
                                KpiCard(
                                    title = "En retard",
                                    value = state.kpis.overdueCount.toString(),
                                    icon = Icons.Filled.Schedule,
                                    accentColor = if (state.kpis.overdueCount > 0) ErrorRed else WarningAmber,
                                    subtitle = "Délai dépassé",
                                    modifier = Modifier.weight(1f),
                                    onClick = onNavigateOrders
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row (strictly filtered by Super-Admin RBAC policy)
            val quickActions = buildList {
                if (state.canAccessScreen(ScreenId.E046)) {
                    add(Triple("Vêtements", Icons.Filled.Sell, "qa_catalog" to onNavigateCatalog))
                }
                if (state.canAccessScreen(ScreenId.E036)) {
                    add(Triple("Clients", Icons.Filled.People, "qa_clients" to onNavigateCustomers))
                }
                if (state.canAccessScreen(ScreenId.E070)) {
                    add(Triple("Scanner", Icons.Filled.QrCodeScanner, "qa_scanner" to onNavigateScanner))
                }
                if (state.canAccessScreen(ScreenId.E103)) {
                    add(Triple("Caisse", Icons.Filled.Payments, "qa_cash" to onNavigateCash))
                }
            }
            if (quickActions.isNotEmpty()) {
                item {
                    SectionHeader(title = "Actions rapides autorisées")
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickActions.forEach { (label, icon, tagAction) ->
                            QuickActionTile(
                                label = label,
                                icon = icon,
                                onClick = tagAction.second,
                                modifier = Modifier.weight(1f),
                                tag = tagAction.first
                            )
                        }
                    }
                }
            }

            if (state.workflow.orders.isNotEmpty()) {
                item {
                    val deliveredCount = state.workflow.orders.count { it.status == OrderStatus.REMISE.name }
                    HorizontalBarChartCard(
                        title = "Répartition du flux atelier",
                        subtitle = "${state.workflow.orders.size} commande(s) enregistrée(s)",
                        slices = listOf(
                            ChartSlice("En traitement", state.kpis.inTreatmentCount.toDouble(), "${state.kpis.inTreatmentCount}", TurquoiseTeal),
                            ChartSlice("Prêtes à retirer", state.kpis.readyCount.toDouble(), "${state.kpis.readyCount}", SuccessGreen),
                            ChartSlice("En retard", state.kpis.overdueCount.toDouble(), "${state.kpis.overdueCount}", ErrorRed),
                            ChartSlice("Remises", deliveredCount.toDouble(), "$deliveredCount", RoyalBlue)
                        ),
                        modifier = Modifier.testTag("dashboard_pipeline_chart")
                    )
                }
            }

            // Operational alerts (only shown when real alerts exist)
            if (state.workflow.drafts.isNotEmpty() || lowStockCount > 0) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (state.workflow.drafts.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${state.workflow.drafts.size} brouillon(s) hors connexion en attente",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (lowStockCount > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "$lowStockCount produit(s) sous le seuil critique",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Orders
            item {
                SectionHeader(
                    title = "Commandes récentes",
                    actionText = "Voir tout",
                    onAction = onNavigateOrders
                )
            }

            if (recentOrders.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.AttachMoney,
                        title = "Aucune commande enregistrée",
                        description = "Créez votre première réception client pour suivre les pièces, l'encaissement FCFA et l'atelier.",
                        actionLabel = "Créer une commande",
                        onAction = onNavigateNewOrder
                    )
                }
            } else {
                items(recentOrders, key = { it.id }) { order ->
                    ElevatedCard(
                        onClick = { onSelectOrder(order) },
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
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = order.number,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    val st = OrderStatus.fromRaw(order.status)
                                    StatusChip(
                                        label = st.labelFr,
                                        color = when (st) {
                                            OrderStatus.PRETE, OrderStatus.REMISE -> SuccessGreen
                                            OrderStatus.ANNULEE -> ErrorRed
                                            else -> RoyalBlue
                                        }
                                    )
                                }
                                Text(
                                    text = "${order.customerName} • ${order.itemCount} article(s)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text(
                                    text = order.createdAt.toAbidjanFormatted(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = order.totalXof.formatXof(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                if (order.balanceXof > 0L) {
                                    Text(
                                        text = "Reste ${order.balanceXof.formatXof()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ErrorRed,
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

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
        modifier = modifier
            .height(70.dp)
            .testTag(tag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
