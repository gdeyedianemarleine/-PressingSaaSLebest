package com.example.feature.cash

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.PaymentMethod
import com.example.core.model.PaymentStatus
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.SplitPaymentPart
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.closeCashSession
import com.example.ui.collectPayment
import com.example.ui.confirmMobileMoneyPayment
import com.example.ui.failMobileMoneyPayment
import com.example.ui.openCashSession
import com.example.ui.recordManualCashMovement
import com.example.ui.recordSplitPayment
import com.example.ui.refundPayment
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

@Composable
fun Group10CashRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E102 -> OpenCashSessionScreen(state, viewModel, navigator)
        ScreenId.E103 -> ActiveCashHubScreen(state, viewModel, navigator)
        ScreenId.E104 -> PaymentCollectionScreen(entityId, state, viewModel, navigator)
        ScreenId.E105 -> SplitPaymentScreen(entityId, state, viewModel, navigator)
        ScreenId.E106 -> MobileMoneyScreen(entityId, state, viewModel)
        ScreenId.E107 -> TransactionsHistoryScreen(state, navigator)
        ScreenId.E108 -> RefundScreen(entityId, state, viewModel, navigator)
        ScreenId.E109 -> CashMovementsScreen(state, viewModel)
        ScreenId.E110 -> CloseCashSessionScreen(state, viewModel, navigator)
        ScreenId.E111 -> PaymentReconciliationScreen(state, viewModel)
        else -> CashScreen(state, viewModel)
    }
}

@Composable
private fun ActiveCashHubScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                ScreenId.E102 to "Ouvrir",
                ScreenId.E104 to "Encaisser",
                ScreenId.E105 to "Mixte",
                ScreenId.E106 to "Mobile Money",
                ScreenId.E107 to "Historique",
                ScreenId.E109 to "Entrées/Sorties",
                ScreenId.E110 to "Clôturer",
                ScreenId.E111 to "Rapprochement"
            ).forEach { (sid, lbl) ->
                OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text(lbl)
                }
            }
        }
        CashScreen(state, viewModel)
    }
}

@Composable
private fun OpenCashSessionScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var openingText by remember { mutableStateOf("0") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Ouverture de caisse", state.activeAgency?.name ?: "Agence")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.openCashSession != null) {
                        Text("Une session est déjà ouverte (${state.openCashSession?.expectedXof?.formatXof()}).", color = WarningAmber)
                    }
                    PressingTextField(
                        value = openingText,
                        onValueChange = { openingText = it.filter(Char::isDigit) },
                        label = "Fond initial en espèces (FCFA)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Button(
                        enabled = state.openCashSession == null && state.can(AppPermission.MANAGE_CASH_SESSION),
                        onClick = {
                            viewModel.openCashSession(openingText.toLongOrNull() ?: 0L)
                            navigator.openScreen(ScreenId.E103)
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Ouvrir session de caisse") }
                }
            }
        }
    }
}

@Composable
private fun PaymentCollectionScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val unpaid = state.workflow.orders.filter { it.balanceXof > 0L && it.status != "ANNULEE" }
    var selectedOrderId by remember(entityId, unpaid.size) {
        mutableStateOf(state.workflow.orders.firstOrNull { it.id == entityId }?.id ?: unpaid.firstOrNull()?.id ?: "")
    }
    val order = state.workflow.orders.firstOrNull { it.id == selectedOrderId } ?: unpaid.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.Payments, "Aucune facture à encaisser", "Toutes les commandes actives sont soldées.")
        return
    }
    var amtText by remember(order.id) { mutableStateOf(order.balanceXof.toString()) }
    var method by remember { mutableStateOf(PaymentMethod.ESPECES) }
    var ref by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Encaissement", "${order.number} • Reste : ${order.balanceXof.formatXof()}")
            if (unpaid.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    unpaid.take(12).forEach { ord ->
                        FilterChip(
                            selected = ord.id == order.id,
                            onClick = { selectedOrderId = ord.id },
                            label = { Text("${ord.number} (${ord.balanceXof.formatXof()})") }
                        )
                    }
                }
            }
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Client : ${order.customerName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    PressingTextField(value = amtText, onValueChange = { amtText = it.filter(Char::isDigit) }, label = "Montant (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethod.entries.filter { it != PaymentMethod.MIXTE }.forEach { pm ->
                            FilterChip(selected = method == pm, onClick = { method = pm }, label = { Text(pm.labelFr) })
                        }
                    }
                    if (method != PaymentMethod.ESPECES) {
                        PressingTextField(value = ref, onValueChange = { ref = it }, label = "Référence transaction *")
                    }
                    val amt = amtText.toLongOrNull() ?: 0L
                    val isMm = method in setOf(PaymentMethod.WAVE, PaymentMethod.ORANGE_MONEY, PaymentMethod.MTN_MONEY)
                    Button(
                        enabled = amt > 0L && (method == PaymentMethod.ESPECES || ref.isNotBlank()) && state.can(AppPermission.COLLECT_PAYMENT),
                        onClick = {
                            viewModel.collectPayment(order, amt, method.name, ref, confirmImmediately = !isMm)
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text(if (isMm) "Créer demande en attente" else "Confirmer l'encaissement") }
                }
            }
        }
    }
}

@Composable
private fun SplitPaymentScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val unpaid = state.workflow.orders.filter { it.balanceXof > 0L && it.status != "ANNULEE" }
    var selectedOrderId by remember(entityId, unpaid.size) {
        mutableStateOf(state.workflow.orders.firstOrNull { it.id == entityId }?.id ?: unpaid.firstOrNull()?.id ?: "")
    }
    val order = state.workflow.orders.firstOrNull { it.id == selectedOrderId } ?: unpaid.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.Payments, "Aucune commande à ventiler", "Sélectionnez une commande avec un solde dû.")
        return
    }
    var cashAmt by remember(order.id) { mutableStateOf((order.balanceXof / 2L).toString()) }
    var mmAmt by remember(order.id) { mutableStateOf((order.balanceXof - order.balanceXof / 2L).toString()) }
    var mmMethod by remember { mutableStateOf(PaymentMethod.WAVE) }
    var mmRef by remember { mutableStateOf("") }

    val part1 = cashAmt.toLongOrNull() ?: 0L
    val part2 = mmAmt.toLongOrNull() ?: 0L
    val remainder = PressingCalculations.computeSplitPaymentRemainder(order.balanceXof, listOf(part1, part2))

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Paiement mixte", "${order.number} • Solde : ${order.balanceXof.formatXof()}")
            if (unpaid.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    unpaid.take(12).forEach { ord ->
                        FilterChip(
                            selected = ord.id == order.id,
                            onClick = { selectedOrderId = ord.id },
                            label = { Text("${ord.number} • ${ord.customerName.take(12)}") }
                        )
                    }
                }
            }
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = cashAmt, onValueChange = { cashAmt = it.filter(Char::isDigit) }, label = "Part Espèces (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PaymentMethod.WAVE, PaymentMethod.ORANGE_MONEY, PaymentMethod.MTN_MONEY, PaymentMethod.BANQUE).forEach { pm ->
                            FilterChip(selected = mmMethod == pm, onClick = { mmMethod = pm }, label = { Text(pm.labelFr) })
                        }
                    }
                    PressingTextField(value = mmAmt, onValueChange = { mmAmt = it.filter(Char::isDigit) }, label = "Part ${mmMethod.labelFr} (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PressingTextField(value = mmRef, onValueChange = { mmRef = it }, label = "Référence ${mmMethod.labelFr}")
                    Text("Reste non couvert : ${remainder.formatXof()}", fontWeight = FontWeight.Bold, color = if (remainder >= 0L) RoyalBlue else ErrorRedAccessible)
                    Button(
                        enabled = (part1 > 0L || part2 > 0L) && remainder >= 0L && state.can(AppPermission.COLLECT_PAYMENT),
                        onClick = {
                            val parts = buildList {
                                if (part1 > 0L) add(SplitPaymentPart(PaymentMethod.ESPECES.name, part1, "CAISSE"))
                                if (part2 > 0L) add(SplitPaymentPart(mmMethod.name, part2, mmRef.ifBlank { "REF-MIXTE" }))
                            }
                            viewModel.recordSplitPayment(order, parts)
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Valider ventilation") }
                }
            }
        }
    }
}

@Composable
private fun MobileMoneyScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val unpaid = state.workflow.orders.filter { it.balanceXof > 0L && it.status != "ANNULEE" }
    var selectedOrderId by remember(entityId, unpaid.size) {
        mutableStateOf(state.workflow.orders.firstOrNull { it.id == entityId }?.id ?: unpaid.firstOrNull()?.id ?: "")
    }
    val order = state.workflow.orders.firstOrNull { it.id == selectedOrderId } ?: unpaid.firstOrNull()
    var provider by remember { mutableStateOf(PaymentMethod.WAVE) }
    var amtText by remember(order?.id) { mutableStateOf((order?.balanceXof ?: 0L).toString()) }
    var ref by remember { mutableStateOf("") }
    var verifyRef by remember { mutableStateOf("") }

    val pendingMm = state.finance.payments.filter { it.status == PaymentStatus.EN_ATTENTE.name }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Mobile Money", "Wave / Orange Money / MTN • Vérification preuve obligatoire")
            if (unpaid.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    unpaid.take(12).forEach { ord ->
                        FilterChip(
                            selected = ord.id == order?.id,
                            onClick = { selectedOrderId = ord.id },
                            label = { Text("${ord.number} (${ord.balanceXof.formatXof()})") }
                        )
                    }
                }
            }
            if (order != null) {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Commande : ${order.number} (${order.balanceXof.formatXof()})", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(PaymentMethod.WAVE, PaymentMethod.ORANGE_MONEY, PaymentMethod.MTN_MONEY).forEach { pm ->
                                FilterChip(selected = provider == pm, onClick = { provider = pm }, label = { Text(pm.labelFr) })
                            }
                        }
                        PressingTextField(value = amtText, onValueChange = { amtText = it.filter(Char::isDigit) }, label = "Montant (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        PressingTextField(value = ref, onValueChange = { ref = it }, label = "ID / Téléphone transaction *")
                        Button(
                            enabled = (amtText.toLongOrNull() ?: 0L) > 0L && ref.isNotBlank(),
                            onClick = {
                                viewModel.collectPayment(order, amtText.toLongOrNull() ?: 0L, provider.name, ref, confirmImmediately = false)
                                ref = ""
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Initier (En attente de confirmation)") }
                    }
                }
            }
        }
        item {
            SectionHeader("Transactions en attente (${pendingMm.size})")
            PressingTextField(value = verifyRef, onValueChange = { verifyRef = it }, label = "Référence vérifiée SMS/API marchand")
        }
        items(pendingMm, key = { it.id }) { pay ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${pay.orderNumber} • ${PaymentMethod.fromRaw(pay.method).labelFr}", fontWeight = FontWeight.Bold)
                        StatusChip("En attente", WarningAmber)
                    }
                    Text("${pay.amountXof.formatXof()} • Réf : ${pay.providerRef}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.failMobileMoneyPayment(pay, "Timeout / Non confirmé") }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Marquer échec", color = ErrorRedAccessible)
                        }
                        Button(
                            enabled = verifyRef.isNotBlank() || pay.providerRef.isNotBlank(),
                            onClick = { viewModel.confirmMobileMoneyPayment(pay, verifyRef.ifBlank { pay.providerRef }) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Confirmer reçu") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionsHistoryScreen(state: PressingAppUiState, navigator: AppNavigator) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    val list = state.finance.payments.filter { pay ->
        (statusFilter == null || pay.status == statusFilter) &&
            (query.isBlank() || pay.orderNumber.contains(query, true) || pay.providerRef.contains(query, true) || pay.method.contains(query, true))
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader(
                title = "Historique transactions",
                subtitle = "${list.size} opération(s)",
                actionText = "CSV",
                onAction = {
                    val csv = buildString {
                        appendLine("Commande;Mode;Statut;MontantXOF;Reference;Date")
                        list.forEach {
                            appendLine("${it.orderNumber};${it.method};${it.status};${it.amountXof};${it.providerRef};${it.createdAt.toAbidjanFormatted()}")
                        }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "transactions_caisse.csv", csv).onSuccess { f ->
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, f, "text/csv", "Transactions caisse"))
                    }
                }
            )
            PressingTextField(value = query, onValueChange = { query = it }, label = "Filtrer par N° commande, référence ou mode")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("Toutes") })
                PaymentStatus.entries.forEach { ps ->
                    FilterChip(selected = statusFilter == ps.name, onClick = { statusFilter = ps.name }, label = { Text(ps.labelFr) })
                }
            }
        }
        items(list, key = { it.id }) { pay ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E108, pay.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${pay.orderNumber} • ${PaymentMethod.fromRaw(pay.method).labelFr}", fontWeight = FontWeight.Bold)
                        Text("${pay.amountXof.formatXof()} • ${pay.createdAt.toAbidjanFormatted()}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(PaymentStatus.fromRaw(pay.status).labelFr, if (pay.status == PaymentStatus.CONFIRME.name) SuccessGreen else WarningAmber)
                }
            }
        }
    }
}

@Composable
private fun RefundScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val payment = state.finance.payments.firstOrNull { it.id == entityId }
        ?: state.finance.payments.firstOrNull { !it.refund && it.status == PaymentStatus.CONFIRME.name }
    if (payment == null) {
        EmptyStateView(Icons.Filled.Warning, "Aucun paiement remboursable", "Sélectionnez un paiement confirmé.")
        return
    }
    var reason by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Remboursement", "${payment.orderNumber} • ${payment.amountXof.formatXof()}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mode : ${PaymentMethod.fromRaw(payment.method).labelFr} • Réf : ${payment.providerRef}")
                    PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif obligatoire du remboursement *")
                    Button(
                        enabled = reason.trim().length >= 3 && state.can(AppPermission.REFUND_PAYMENT),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRedAccessible),
                        onClick = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Approuver & rembourser") }
                }
            }
        }
    }
    if (showConfirm) {
        ConfirmIrreversibleDialog(
            title = "Rembourser ${payment.amountXof.formatXof()} ?",
            message = "Cette opération impactera la caisse active et le journal comptable.",
            confirmLabel = "Rembourser",
            onConfirm = {
                showConfirm = false
                viewModel.refundPayment(payment, reason.trim())
                navigator.back()
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun CashMovementsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val session = state.openCashSession
    var direction by remember { mutableStateOf("SORTIE") }
    var amtText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Entrées et sorties caisse", session?.let { "Solde : ${it.expectedXof.formatXof()}" } ?: "Aucune caisse ouverte")
            if (session != null) {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = direction == "ENTREE", onClick = { direction = "ENTREE" }, label = { Text("Entrée (+)") })
                            FilterChip(selected = direction == "SORTIE", onClick = { direction = "SORTIE" }, label = { Text("Sortie (-)") })
                        }
                        PressingTextField(value = amtText, onValueChange = { amtText = it.filter(Char::isDigit) }, label = "Montant (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif / justificatif *")
                        Button(
                            enabled = (amtText.toLongOrNull() ?: 0L) > 0L && reason.isNotBlank(),
                            onClick = {
                                viewModel.recordManualCashMovement(session, direction, amtText.toLongOrNull() ?: 0L, reason)
                                amtText = ""
                                reason = ""
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Enregistrer mouvement") }
                    }
                }
            }
        }
        items(state.finance.cashMovements, key = { it.id }) { mv ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(mv.reason, fontWeight = FontWeight.SemiBold)
                        Text(mv.createdAt.toAbidjanFormatted(), style = MaterialTheme.typography.labelSmall)
                    }
                    Text("${if (mv.direction == "ENTREE") "+" else "-"}${mv.amountXof.formatXof()}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CloseCashSessionScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host by viewModel.printerHost.collectAsStateWithLifecycle()
    val port by viewModel.printerPort.collectAsStateWithLifecycle()
    val btMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val session = state.openCashSession
    if (session == null) {
        EmptyStateView(Icons.Filled.Lock, "Aucune caisse ouverte", "Ouvrez d'abord une session de caisse.")
        return
    }
    var countedText by remember(session.id) { mutableStateOf(session.expectedXof.coerceAtLeast(0L).toString()) }
    var note by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }
    var zStatus by remember { mutableStateOf<String?>(null) }
    val counted = countedText.toLongOrNull() ?: 0L
    val variance = counted - session.expectedXof
    val zTicketText = ThermalPrinterEngine.formatCashClosingText(
        companyName = state.core.tenant?.name ?: "PRESSING PRO",
        agencyName = state.activeAgency?.name ?: "Agence",
        operatorName = state.profile?.displayName ?: "Caissier",
        openingXof = session.openingXof,
        cashInXof = session.cashInXof,
        cashOutXof = session.cashOutXof,
        expectedXof = session.expectedXof,
        countedXof = counted,
        varianceXof = variance,
        note = note.trim()
    )

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Clôture de caisse", "Théorique : ${session.expectedXof.formatXof()}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fond initial : ${session.openingXof.formatXof()} • Entrées : ${session.cashInXof.formatXof()} • Sorties : ${session.cashOutXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    PressingTextField(value = countedText, onValueChange = { countedText = it.filter(Char::isDigit) }, label = "Comptage réel espèces (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("Écart : ${variance.formatXof()}", fontWeight = FontWeight.Bold, color = if (variance == 0L) SuccessGreen else ErrorRedAccessible)
                    PressingTextField(value = note, onValueChange = { note = it }, label = "Justification clôture / écart")
                    if (!zStatus.isNullOrBlank()) {
                        Text(zStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                ThermalPrinterEngine.exportCashClosingPdf(context, "Ticket Z - Clôture de caisse", zTicketText)
                                    .onSuccess { pdf ->
                                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, pdf, "application/pdf", "Ticket Z Caisse"))
                                    }
                                    .onFailure { zStatus = "Erreur PDF : ${it.localizedMessage}" }
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("PDF Z")
                        }
                        OutlinedButton(
                            onClick = {
                                val bytes = ThermalPrinterEngine.buildCashClosingEscPosBytes(zTicketText)
                                when {
                                    btMac.isNotBlank() -> scope.launch {
                                        ThermalPrinterEngine.sendOverBluetooth(context, btMac, bytes)
                                            .onSuccess { zStatus = "Ticket Z imprimé en Bluetooth." }
                                            .onFailure { zStatus = "Échec BT : ${it.localizedMessage}" }
                                    }
                                    host.isNotBlank() -> scope.launch {
                                        ThermalPrinterEngine.sendOverTcp(host, port, bytes)
                                            .onSuccess { zStatus = "Ticket Z envoyé vers $host:$port." }
                                            .onFailure { zStatus = "Échec TCP : ${it.localizedMessage}" }
                                    }
                                    else -> zStatus = "Configurez une imprimante Bluetooth ou réseau dans les paramètres pour imprimer le Ticket Z."
                                }
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Ticket Z")
                        }
                    }
                    Button(
                        enabled = state.can(AppPermission.MANAGE_CASH_SESSION),
                        onClick = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Clôturer la session") }
                }
            }
        }
    }
    if (showConfirm) {
        ConfirmIrreversibleDialog(
            title = "Clôturer définitivement la caisse ?",
            message = "Comptage : ${counted.formatXof()} (écart ${variance.formatXof()}).",
            confirmLabel = "Clôturer",
            onConfirm = {
                showConfirm = false
                viewModel.closeCashSession(session, counted, note)
                navigator.back()
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun PaymentReconciliationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val nonCash = state.finance.payments.filter { it.method != PaymentMethod.ESPECES.name }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Rapprochement paiements", "${nonCash.size} transaction(s) électroniques / bancaires") }
        items(nonCash, key = { it.id }) { pay ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${pay.orderNumber} • ${PaymentMethod.fromRaw(pay.method).labelFr}", fontWeight = FontWeight.Bold)
                        Text("${pay.amountXof.formatXof()} • Réf: ${pay.providerRef.ifBlank { "MANQUANTE" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (pay.providerRef.isBlank() && pay.status == PaymentStatus.EN_ATTENTE.name) {
                        OutlinedButton(onClick = { viewModel.failMobileMoneyPayment(pay, "Anomalie référence manquante") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Signaler")
                        }
                    } else {
                        StatusChip(PaymentStatus.fromRaw(pay.status).labelFr, if (pay.status == PaymentStatus.CONFIRME.name) SuccessGreen else WarningAmber)
                    }
                }
            }
        }
    }
}
