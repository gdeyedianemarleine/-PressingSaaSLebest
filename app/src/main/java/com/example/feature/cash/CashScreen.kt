package com.example.feature.cash

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Order
import com.example.core.model.Payment
import com.example.core.model.PaymentMethod
import com.example.core.model.PaymentStatus
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.closeCashSession
import com.example.ui.collectPayment
import com.example.ui.openCashSession
import com.example.ui.recordManualCashMovement
import com.example.ui.refundPayment
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun CashScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var showOpenDialog by remember { mutableStateOf(false) }
    var showCloseDialog by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var collectOrder by remember { mutableStateOf<Order?>(null) }
    var refundTarget by remember { mutableStateOf<Payment?>(null) }

    val openSession = state.openCashSession
    val unpaidOrders = state.workflow.orders.filter { it.balanceXof > 0L && it.status != "ANNULEE" }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Session de caisse (FCFA)")
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (openSession == null) {
                            Text("Aucune caisse ouverte sur cette agence.", fontWeight = FontWeight.SemiBold)
                            if (state.can(AppPermission.MANAGE_CASH_SESSION)) {
                                Button(
                                    onClick = { showOpenDialog = true },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("open_cash_session_button")
                                ) {
                                    Icon(Icons.Filled.LockOpen, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ouvrir la caisse", maxLines = 1)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Caisse ouverte • ${openSession.cashierName}",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusChip("OUVERTE", SuccessGreen)
                            }
                            Text("Fond initial : ${openSession.openingXof.formatXof()}")
                            Text("Entrées : +${openSession.cashInXof.formatXof()} | Sorties : -${openSession.cashOutXof.formatXof()}")
                            Text(
                                "Solde théorique : ${openSession.expectedXof.formatXof()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (state.can(AppPermission.MANAGE_CASH_SESSION)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { showMoveDialog = true },
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.SwapVert, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mouvement", maxLines = 1)
                                    }
                                    Button(
                                        onClick = { showCloseDialog = true },
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Clôturer", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = WarningAmber.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mobile Money (Wave / Orange Money / MTN) : saisissez la référence de transaction pour suivre et confirmer l'encaissement.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                SectionHeader(title = "Soldes clients à encaisser (${unpaidOrders.size})")
            }

            if (unpaidOrders.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Payments,
                        title = "Aucun solde en attente",
                        description = "Toutes les commandes actives sont soldées."
                    )
                }
            } else {
                items(unpaidOrders, key = { it.id }) { ord ->
                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ord.number} • ${ord.customerName}",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text("Reste dû : ${ord.balanceXof.formatXof()}", color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                            }
                            if (state.can(AppPermission.COLLECT_PAYMENT)) {
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { collectOrder = ord },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Encaisser", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Journal des paiements (${state.finance.payments.size})")
            }

            items(state.finance.payments, key = { it.id }) { pay ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pay.orderNumber} • ${PaymentMethod.fromRaw(pay.method).labelFr}",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                "${pay.amountXof.formatXof()} • ${PaymentStatus.fromRaw(pay.status).labelFr}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (pay.providerRef.isNotBlank()) {
                                Text("Réf : ${pay.providerRef}", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                            Text(pay.createdAt.toAbidjanFormatted(), style = MaterialTheme.typography.labelSmall)
                        }
                        if (!pay.refund && pay.status == PaymentStatus.CONFIRME.name && state.can(AppPermission.REFUND_PAYMENT)) {
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { refundTarget = pay },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Rembourser", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOpenDialog) {
        var openingText by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showOpenDialog = false },
            title = { Text("Ouverture de caisse") },
            text = {
                OutlinedTextField(
                    value = openingText,
                    onValueChange = { openingText = it.filter(Char::isDigit) },
                    label = { Text("Fond de caisse initial (FCFA)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.openCashSession(openingText.toLongOrNull() ?: 0L)
                    showOpenDialog = false
                }) { Text("Ouvrir") }
            },
            dismissButton = { TextButton(onClick = { showOpenDialog = false }) { Text("Annuler") } }
        )
    }

    if (showCloseDialog && openSession != null) {
        var countedText by remember { mutableStateOf(openSession.expectedXof.coerceAtLeast(0L).toString()) }
        var note by remember { mutableStateOf("") }
        val counted = countedText.toLongOrNull() ?: 0L
        val variance = counted - openSession.expectedXof
        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            title = { Text("Clôture de caisse") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Solde théorique : ${openSession.expectedXof.formatXof()}")
                    OutlinedTextField(
                        value = countedText,
                        onValueChange = { countedText = it.filter(Char::isDigit) },
                        label = { Text("Espèces comptées (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "Écart constaté : ${variance.formatXof()}",
                        fontWeight = FontWeight.Bold,
                        color = if (variance == 0L) SuccessGreen else ErrorRed
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Observation clôture / justification écart") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.closeCashSession(openSession, counted, note)
                    showCloseDialog = false
                }) { Text("Clôturer définitivement") }
            },
            dismissButton = { TextButton(onClick = { showCloseDialog = false }) { Text("Annuler") } }
        )
    }

    if (showMoveDialog && openSession != null) {
        var dir by remember { mutableStateOf("SORTIE") }
        var amtText by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text("Mouvement manuel de caisse") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = dir == "ENTREE", onClick = { dir = "ENTREE" }, label = { Text("Entrée") })
                        FilterChip(selected = dir == "SORTIE", onClick = { dir = "SORTIE" }, label = { Text("Sortie / Dépense") })
                    }
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { amtText = it.filter(Char::isDigit) },
                        label = { Text("Montant (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Motif obligatoire") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val amt = amtText.toLongOrNull() ?: 0L
                Button(
                    enabled = amt > 0L && reason.isNotBlank(),
                    onClick = {
                        viewModel.recordManualCashMovement(openSession, dir, amt, reason)
                        showMoveDialog = false
                    }
                ) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showMoveDialog = false }) { Text("Annuler") } }
        )
    }

    collectOrder?.let { ord ->
        var amtText by remember { mutableStateOf(ord.balanceXof.toString()) }
        var method by remember { mutableStateOf(PaymentMethod.ESPECES) }
        var ref by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { collectOrder = null },
            title = { Text("Encaisser ${ord.number}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { amtText = it.filter(Char::isDigit) },
                        label = { Text("Montant (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMethod.entries.forEach { pm ->
                            FilterChip(selected = method == pm, onClick = { method = pm }, label = { Text(pm.labelFr) })
                        }
                    }
                    if (method != PaymentMethod.ESPECES) {
                        OutlinedTextField(
                            value = ref,
                            onValueChange = { ref = it },
                            label = { Text("Référence ${method.labelFr}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                val amt = amtText.toLongOrNull() ?: 0L
                Button(enabled = amt > 0L, onClick = {
                    viewModel.collectPayment(ord, amt, method.name, ref)
                    collectOrder = null
                }) { Text("Valider") }
            },
            dismissButton = { TextButton(onClick = { collectOrder = null }) { Text("Annuler") } }
        )
    }

    refundTarget?.let { pay ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { refundTarget = null },
            title = { Text("Rembourser ${pay.amountXof.formatXof()}") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Motif de remboursement obligatoire") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(enabled = reason.trim().length >= 3, onClick = {
                    viewModel.refundPayment(pay, reason)
                    refundTarget = null
                }) { Text("Confirmer remboursement") }
            },
            dismissButton = { TextButton(onClick = { refundTarget = null }) { Text("Annuler") } }
        )
    }
}
