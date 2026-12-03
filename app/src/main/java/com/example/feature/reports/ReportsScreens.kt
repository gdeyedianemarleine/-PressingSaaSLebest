package com.example.feature.reports

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.accounting.SyscohadaEngine
import com.example.core.design.ChartSlice
import com.example.core.design.DonutBreakdownChartCard
import com.example.core.design.HorizontalBarChartCard
import com.example.core.design.KpiCard
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.GarmentStage
import com.example.core.model.OrderStatus
import com.example.core.model.PaymentMethod
import com.example.core.model.PaymentStatus
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

private val ReportChartPalette = listOf(
    RoyalBlue,
    TurquoiseTealAccessible,
    SuccessGreen,
    WarningAmber,
    MidnightNavy,
    ErrorRedAccessible
)

@Composable
fun Group14ReportsRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    navigator: AppNavigator
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                ScreenId.E140 to "Ventes",
                ScreenId.E141 to "Production",
                ScreenId.E142 to "Clients",
                ScreenId.E143 to "Rentabilité",
                ScreenId.E144 to "Multi-agences"
            ).forEach { (sid, lbl) ->
                FilterChip(
                    selected = screenId == sid,
                    onClick = { navigator.openScreen(sid) },
                    label = { Text(lbl) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }
        when (screenId) {
            ScreenId.E140 -> SalesReportsScreen(state)
            ScreenId.E141 -> ProductionReportsScreen(state)
            ScreenId.E142 -> CustomerReportsScreen(state)
            ScreenId.E143 -> ProfitabilityReportsScreen(state)
            ScreenId.E144 -> MultiAgencyReportsScreen(state)
            else -> SalesReportsScreen(state)
        }
    }
}

@Composable
fun SalesReportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val validOrders = state.workflow.orders.filter { it.status != OrderStatus.ANNULEE.name }
    val totalTurnover = validOrders.sumOf { it.totalXof }
    val confirmedPayments = state.finance.payments.filter { !it.refund && it.status == PaymentStatus.CONFIRME.name }
    val totalCollected = confirmedPayments.sumOf { it.amountXof }
    val totalReceivables = validOrders.sumOf { it.balanceXof }
    val avgBasket = if (validOrders.isEmpty()) 0L else totalTurnover / validOrders.size

    val serviceSlices = state.workflow.orderLines
        .groupBy { it.serviceType.ifBlank { "Autre" } }
        .entries
        .map { (srv, lines) -> srv to lines.sumOf { it.lineTotalXof } }
        .sortedByDescending { it.second }
        .mapIndexed { idx, (srv, sum) ->
            ChartSlice(srv, sum.toDouble(), sum.formatXof(), ReportChartPalette[idx % ReportChartPalette.size])
        }

    val paymentMethodSlices = confirmedPayments
        .groupBy { PaymentMethod.fromRaw(it.method).labelFr }
        .entries
        .map { (methodLabel, list) -> methodLabel to list.sumOf { it.amountXof } }
        .sortedByDescending { it.second }
        .mapIndexed { idx, (methodLabel, sum) ->
            ChartSlice(methodLabel, sum.toDouble(), sum.formatXof(), ReportChartPalette[idx % ReportChartPalette.size])
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("screen_e140_sales_reports"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Rapports ventes", "${validOrders.size} commande(s) actives")
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth >= 600.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiCard("CA Global", totalTurnover.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), RoyalBlue)
                        KpiCard("Encaissé", totalCollected.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), SuccessGreen)
                        KpiCard("Créances", totalReceivables.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), WarningAmber)
                        KpiCard("Panier moyen", avgBasket.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), TurquoiseTealAccessible)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KpiCard("CA Global", totalTurnover.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), RoyalBlue)
                            KpiCard("Encaissé", totalCollected.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), SuccessGreen)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KpiCard("Créances", totalReceivables.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), WarningAmber)
                            KpiCard("Panier moyen", avgBasket.formatXof(), Icons.Filled.Assessment, Modifier.weight(1f), TurquoiseTealAccessible)
                        }
                    }
                }
            }
        }
        item {
            DonutBreakdownChartCard(
                title = "Ventilation CA par service",
                centerLabel = "Total CA",
                centerValue = totalTurnover.formatXof(),
                slices = serviceSlices,
                modifier = Modifier.testTag("sales_service_donut_chart"),
                emptyMessage = "Enregistrez une commande pour afficher la répartition par service."
            )
        }
        item {
            HorizontalBarChartCard(
                title = "Encaissements par moyen de paiement",
                subtitle = "${confirmedPayments.size} encaissement(s) confirmé(s)",
                slices = paymentMethodSlices,
                emptyMessage = "Aucun paiement confirmé pour le moment."
            )
        }
        item {
            Button(
                onClick = {
                    val csv = buildString {
                        appendLine("Numero;Client;Statut;TotalXOF;PayeXOF;ResteXOF")
                        state.workflow.orders.forEach { appendLine("${it.number};${it.customerName};${it.status};${it.totalXof};${it.paidXof};${it.balanceXof}") }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "rapport_ventes.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Rapport ventes"))
                    }
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Exporter rapport ventes CSV")
            }
        }
    }
}

@Composable
private fun ProductionReportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val totalGarments = state.workflow.garments.size
    val reworks = state.workflow.garments.count { it.stage == GarmentStage.REPRISE.name || it.reworkReason.isNotBlank() }
    val incidents = state.workflow.garments.count { it.damagedBlocked || it.stage == GarmentStage.INCIDENT.name }

    val stageSlices = GarmentStage.entries.mapIndexed { idx, stage ->
        val count = state.workflow.garments.count { it.stage == stage.name }
        ChartSlice(
            label = stage.labelFr,
            value = count.toDouble(),
            displayValue = "$count pcs",
            color = when (stage) {
                GarmentStage.INCIDENT -> ErrorRedAccessible
                GarmentStage.REPRISE -> WarningAmber
                GarmentStage.RANGEE, GarmentStage.REMISE -> SuccessGreen
                else -> ReportChartPalette[idx % ReportChartPalette.size]
            }
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Rapports production", "$totalGarments pièce(s) suivies")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("Pièces", "$totalGarments", Icons.Filled.Assessment, Modifier.weight(1f), RoyalBlue)
                KpiCard("Reprises", "$reworks", Icons.Filled.Assessment, Modifier.weight(1f), WarningAmber)
                KpiCard("Incidents", "$incidents", Icons.Filled.Assessment, Modifier.weight(1f), ErrorRedAccessible)
            }
        }
        item {
            HorizontalBarChartCard(
                title = "Volume par étape de traitement",
                subtitle = "Distribution temps réel de l'atelier",
                slices = stageSlices,
                emptyMessage = "Aucune pièce en production actuellement."
            )
        }
        item {
            Button(
                onClick = {
                    val csv = buildString {
                        appendLine("Code;Commande;Article;Etape;Emplacement;Reprise;Bloquee")
                        state.workflow.garments.forEach {
                            appendLine("${it.code};${it.orderNumber};${it.articleName};${it.stage};${it.rackLocation};${it.reworkReason};${it.damagedBlocked}")
                        }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "rapport_production.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Rapport production"))
                    }
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Exporter production CSV")
            }
        }
    }
}

@Composable
private fun CustomerReportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val active = state.core.customers.filter { !it.archived }
    val totalDebt = active.sumOf { it.balanceDueXof }
    val withLoyalty = active.sortedByDescending { it.loyaltyPoints }

    val topLoyaltySlices = withLoyalty.take(6).mapIndexed { idx, c ->
        ChartSlice(c.name, c.loyaltyPoints.toDouble(), "${c.loyaltyPoints} pts", ReportChartPalette[idx % ReportChartPalette.size])
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Rapports clients", "${active.size} clients actifs • Créances ${totalDebt.formatXof()}")
            HorizontalBarChartCard(
                title = "Top clients fidélité",
                slices = topLoyaltySlices,
                emptyMessage = "Les points fidélité apparaissent dès les premiers dépôts."
            )
        }
        item {
            Button(
                onClick = {
                    val csv = buildString {
                        appendLine("Nom;Telephone;Type;PointsFidelite;CreanceXOF")
                        active.forEach { appendLine("${it.name};${it.phonePrimary};${it.customerType};${it.loyaltyPoints};${it.balanceDueXof}") }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "rapport_clients.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Rapport clients"))
                    }
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Exporter portefeuille clients CSV")
            }
        }
        items(withLoyalty.take(30), key = { it.id }) { cust ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(cust.name, fontWeight = FontWeight.Bold)
                        Text("${cust.loyaltyPoints} pts • ${cust.customerType}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(cust.balanceDueXof.formatXof(), if (cust.balanceDueXof > 0L) WarningAmber else SuccessGreen)
                }
            }
        }
    }
}

@Composable
private fun ProfitabilityReportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val tb = SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries)
    val st = SyscohadaEngine.computeFinancialStatements(tb)
    val stockValue = state.ops.stockItems.sumOf { (it.quantity * it.unitCostXof).toLong() }

    val profitSlices = listOf(
        ChartSlice("Produits (Cl. 7)", st.totalRevenueXof.toDouble(), st.totalRevenueXof.formatXof(), SuccessGreen),
        ChartSlice("Charges (Cl. 6)", st.totalExpensesXof.toDouble(), st.totalExpensesXof.formatXof(), ErrorRedAccessible),
        ChartSlice("Valeur Stock", stockValue.toDouble(), stockValue.formatXof(), TurquoiseTealAccessible)
    )

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Rentabilité", "Marges et charges d'exploitation SYSCOHADA")
            HorizontalBarChartCard(
                title = "Synthèse exploitation",
                slices = profitSlices,
                emptyMessage = "Enregistrez des opérations comptables ou achats pour visualiser la rentabilité."
            )
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Produits (Cl. 7)"); Text(st.totalRevenueXof.formatXof()) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Charges (Cl. 6)"); Text(st.totalExpensesXof.formatXof()) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Valeur stock immobilisé"); Text(stockValue.formatXof()) }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Résultat net", fontWeight = FontWeight.Bold)
                        Text(st.netIncomeXof.formatXof(), fontWeight = FontWeight.ExtraBold, color = if (st.netIncomeXof >= 0L) SuccessGreen else ErrorRedAccessible)
                    }
                    Button(
                        onClick = {
                            val csv = buildString {
                                appendLine("Indicateur;MontantXOF")
                                appendLine("Produits_Classe_7;${st.totalRevenueXof}")
                                appendLine("Charges_Classe_6;${st.totalExpensesXof}")
                                appendLine("Resultat_Net;${st.netIncomeXof}")
                                appendLine("Valeur_Stock;${stockValue}")
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "rapport_rentabilite.csv", csv).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Rapport rentabilité"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter rentabilité CSV")
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiAgencyReportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val agencyStats = state.core.agencies.map { agency ->
        val orders = state.workflow.orders.filter { it.agencyId == agency.id && it.status != OrderStatus.ANNULEE.name }
        Triple(agency, orders.size, orders.sumOf { it.totalXof } to orders.sumOf { it.balanceXof })
    }
    val agencySlices = agencyStats.mapIndexed { idx, (agency, _, revDue) ->
        ChartSlice(agency.name, revDue.first.toDouble(), revDue.first.formatXof(), ReportChartPalette[idx % ReportChartPalette.size])
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Rapports multi-agences", "${state.core.agencies.size} agence(s) comparées")
            HorizontalBarChartCard(
                title = "Chiffre d'affaires par agence",
                slices = agencySlices,
                emptyMessage = "Aucune vente enregistrée sur les agences."
            )
        }
        item {
            Button(
                onClick = {
                    val csv = buildString {
                        appendLine("Agence;Commandes;CA_XOF;Creances_XOF")
                        agencyStats.forEach { (ag, count, revDue) ->
                            appendLine("${ag.name};$count;${revDue.first};${revDue.second}")
                        }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "rapport_multi_agences.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Rapport multi-agences"))
                    }
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Exporter comparatif CSV")
            }
        }
        items(agencyStats, key = { it.first.id }) { (agency, count, revDue) ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(agency.name, fontWeight = FontWeight.Bold)
                    Text("$count commande(s) • CA ${revDue.first.formatXof()} • Créances ${revDue.second.formatXof()}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
