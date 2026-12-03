package com.example.feature.orders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.EmptyStateView
import com.example.core.design.QrBarcodeDialog
import com.example.core.design.StatusChip
import com.example.core.design.ThermalPreviewDialog
import com.example.core.model.AppPermission
import com.example.core.model.Order
import com.example.core.model.OrderStatus
import com.example.core.model.PaymentMethod
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.printer.ReceiptRenderData
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.collectPayment
import com.example.ui.deleteDraftAfterSync
import com.example.ui.recordPrintJob
import com.example.ui.updateOrderStatus
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun OrdersScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    initialSelectedOrderId: String? = null,
    onNavigateNewOrder: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var onlyActiveAgency by remember(state.currentRole) {
        mutableStateOf(!state.currentRole.isEnterpriseWide)
    }
    var selectedOrder by remember(initialSelectedOrderId, state.workflow.orders) {
        mutableStateOf(
            if (initialSelectedOrderId != null) {
                state.workflow.orders.firstOrNull { it.id == initialSelectedOrderId }
            } else null
        )
    }
    var qrPayload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var receiptOrder by remember { mutableStateOf<Order?>(null) }
    var paymentOrder by remember { mutableStateOf<Order?>(null) }
    var pickupOrder by remember { mutableStateOf<Order?>(null) }
    var cancelOrder by remember { mutableStateOf<Order?>(null) }

    val printerHost by viewModel.printerHost.collectAsStateWithLifecycle()
    val printerPort by viewModel.printerPort.collectAsStateWithLifecycle()
    val paperWidthMm by viewModel.paperWidthMm.collectAsStateWithLifecycle()

    val agencyScopedOrders = if (onlyActiveAgency && state.activeAgencyId.isNotBlank()) {
        state.workflow.orders.filter { it.agencyId == state.activeAgencyId }
    } else {
        state.workflow.orders
    }

    val filtered = agencyScopedOrders.filter { ord ->
        val matchesStatus = statusFilter == null || ord.status == statusFilter
        val matchesQuery = search.isBlank() ||
            ord.number.contains(search, ignoreCase = true) ||
            ord.customerName.contains(search, ignoreCase = true) ||
            ord.customerPhone.contains(search, ignoreCase = true)
        matchesStatus && matchesQuery
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (state.can(AppPermission.CREATE_ORDER)) {
                FloatingActionButton(
                    onClick = onNavigateNewOrder,
                    modifier = Modifier.testTag("orders_new_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nouvelle commande")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Rechercher N° commande, client, téléphone") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("orders_search_input")
                    )
                }

                if (state.core.agencies.size > 1) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = onlyActiveAgency,
                                onClick = { onlyActiveAgency = true },
                                label = { Text("Agence : ${state.activeAgency?.name ?: "Active"}") }
                            )
                            if (state.currentRole.isEnterpriseWide || state.accessibleAgencies.size > 1) {
                                FilterChip(
                                    selected = !onlyActiveAgency,
                                    onClick = { onlyActiveAgency = false },
                                    label = { Text("Toutes agences (${state.workflow.orders.size})") }
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("Toutes (${agencyScopedOrders.size})") }
                        )
                        OrderStatus.entries.filter { it != OrderStatus.BROUILLON }.forEach { st ->
                            val count = agencyScopedOrders.count { it.status == st.name }
                            FilterChip(
                                selected = statusFilter == st.name,
                                onClick = { statusFilter = if (statusFilter == st.name) null else st.name },
                                label = { Text("${st.labelFr} ($count)") }
                            )
                        }
                    }
                }

                if (state.workflow.drafts.isNotEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CloudOff, contentDescription = null, tint = WarningAmber)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Brouillons locaux hors connexion (${state.workflow.drafts.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                state.workflow.drafts.forEach { draft ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${draft.customerName} (${draft.customerPhone})",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { viewModel.deleteDraftAfterSync(draft.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer brouillon")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.Inventory2,
                            title = "Aucune commande correspondante",
                            description = "Créez une nouvelle réception ou modifiez votre filtre.",
                            actionLabel = if (state.can(AppPermission.CREATE_ORDER)) "Nouvelle commande" else null,
                            onAction = onNavigateNewOrder
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { order ->
                        val st = OrderStatus.fromRaw(order.status)
                        ElevatedCard(
                            onClick = { selectedOrder = order },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(order.number, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusChip(
                                            label = st.labelFr,
                                            color = when (st) {
                                                OrderStatus.PRETE, OrderStatus.REMISE -> SuccessGreen
                                                OrderStatus.ANNULEE -> ErrorRed
                                                else -> RoyalBlue
                                            }
                                        )
                                        if (order.express) StatusChip("Express", TurquoiseTeal)
                                    }
                                    Text(order.totalXof.formatXof(), fontWeight = FontWeight.Bold)
                                }
                                Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${order.itemCount} pièce(s) • ${order.createdAt.toAbidjanFormatted()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        if (order.balanceXof > 0L) "Reste : ${order.balanceXof.formatXof()}" else "Soldé",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (order.balanceXof > 0L) ErrorRed else SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOrder?.let { currentOrder ->
        val freshOrder = state.workflow.orders.firstOrNull { it.id == currentOrder.id } ?: currentOrder
        val lines = state.workflow.orderLines.filter { it.orderId == freshOrder.id }
        val garments = state.workflow.garments.filter { it.orderId == freshOrder.id }

        AlertDialog(
            onDismissRequest = { selectedOrder = null },
            title = { Text("Commande ${freshOrder.number}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Client : ${freshOrder.customerName} (${freshOrder.customerPhone})")
                    Text("Statut : ${OrderStatus.fromRaw(freshOrder.status).labelFr}")
                    Text("Total : ${freshOrder.totalXof.formatXof()} | Versé : ${freshOrder.paidXof.formatXof()} | Reste : ${freshOrder.balanceXof.formatXof()}")
                    if (freshOrder.notes.isNotBlank()) Text("Notes : ${freshOrder.notes}")
                    if (freshOrder.pickupSignatureNote.isNotBlank()) Text("Preuve retrait : ${freshOrder.pickupSignatureNote}")
                    HorizontalDivider()
                    Text("Lignes (${lines.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    lines.forEach { ln ->
                        Text("• ${ln.quantity}x ${ln.articleName} (${ln.serviceType}) -> ${ln.lineTotalXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider()
                    Text("Pièces tracées (${garments.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    garments.forEach { g ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${g.code} (${g.articleName}) • ${g.stage}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { qrPayload = "Étiquette ${g.code}" to g.code }) {
                                Icon(Icons.Filled.QrCode2, contentDescription = "QR ${g.code}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { receiptOrder = freshOrder }) {
                            Icon(Icons.Filled.Print, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Ticket")
                        }
                        OutlinedButton(onClick = { qrPayload = "QR Commande ${freshOrder.number}" to freshOrder.number }) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("QR")
                        }
                        if (freshOrder.balanceXof > 0L && freshOrder.status != OrderStatus.ANNULEE.name && state.can(AppPermission.COLLECT_PAYMENT)) {
                            Button(onClick = { paymentOrder = freshOrder }) {
                                Icon(Icons.Filled.Payments, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Encaisser")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (freshOrder.status != OrderStatus.REMISE.name && freshOrder.status != OrderStatus.ANNULEE.name && state.can(AppPermission.DELIVER_ORDER)) {
                            Button(onClick = { pickupOrder = freshOrder }) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Remettre")
                            }
                        }
                        if (freshOrder.status != OrderStatus.ANNULEE.name && freshOrder.status != OrderStatus.REMISE.name && state.can(AppPermission.CANCEL_ORDER)) {
                            TextButton(onClick = { cancelOrder = freshOrder }) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, tint = ErrorRed)
                                Spacer(Modifier.width(4.dp))
                                Text("Annuler", color = ErrorRed)
                            }
                        }
                        TextButton(onClick = { selectedOrder = null }) { Text("Fermer") }
                    }
                }
            }
        )
    }

    qrPayload?.let { (title, payload) ->
        QrBarcodeDialog(title = title, codePayload = payload, onDismiss = { qrPayload = null })
    }

    receiptOrder?.let { ord ->
        val lines = state.workflow.orderLines.filter { it.orderId == ord.id }
        val renderData = ReceiptRenderData(
            companyName = state.core.tenant?.name ?: "Pressing Pro",
            agencyName = state.activeAgency?.name ?: "Agence",
            agencyPhone = state.activeAgency?.phone ?: "",
            order = ord,
            lines = lines,
            operatorName = state.profile?.displayName ?: "Opérateur",
            duplicate = state.ops.printJobs.any { it.orderId == ord.id && it.documentType == "RECU_DEPOT" },
            paperWidthMm = paperWidthMm
        )
        ThermalPreviewDialog(
            data = renderData,
            printerHost = printerHost,
            printerPort = printerPort,
            onRecordPrintJob = { proto, st ->
                viewModel.recordPrintJob(
                    orderId = ord.id,
                    documentType = "RECU_DEPOT",
                    protocol = proto,
                    paperWidthMm = paperWidthMm.toLong(),
                    copies = 1L,
                    duplicate = renderData.duplicate,
                    state = st
                )
            },
            onDismiss = { receiptOrder = null }
        )
    }

    paymentOrder?.let { ord ->
        QuickPaymentDialog(
            order = ord,
            onDismiss = { paymentOrder = null },
            onSubmit = { amount, method, ref ->
                viewModel.collectPayment(ord, amount, method, ref, confirmImmediately = true)
                paymentOrder = null
            }
        )
    }

    pickupOrder?.let { ord ->
        var signatureNote by remember { mutableStateOf("Retiré par ${ord.customerName}") }
        var partial by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { pickupOrder = null },
            title = { Text("Retrait commande ${ord.number}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ord.balanceXof > 0L) {
                        Text(
                            "Attention : solde restant de ${ord.balanceXof.formatXof()}. Encaissez le solde ou notez l'accord.",
                            color = WarningAmber,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = signatureNote,
                        onValueChange = { signatureNote = it },
                        label = { Text("Nom du réceptionnaire / Preuve de retrait") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !partial, onClick = { partial = false }, label = { Text("Retrait total") })
                        FilterChip(selected = partial, onClick = { partial = true }, label = { Text("Retrait partiel") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val targetStatus = if (partial) OrderStatus.PARTIELLEMENT_REMISE else OrderStatus.REMISE
                    viewModel.updateOrderStatus(ord, targetStatus, signatureNote = signatureNote)
                    pickupOrder = null
                    selectedOrder = null
                }) { Text("Confirmer retrait") }
            },
            dismissButton = {
                TextButton(onClick = { pickupOrder = null }) { Text("Fermer") }
            }
        )
    }

    cancelOrder?.let { ord ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cancelOrder = null },
            title = { Text("Annuler ${ord.number}") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Motif d'annulation obligatoire") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = reason.trim().length >= 3,
                    onClick = {
                        viewModel.updateOrderStatus(ord, OrderStatus.ANNULEE, cancelReason = reason.trim())
                        cancelOrder = null
                        selectedOrder = null
                    }
                ) { Text("Confirmer annulation") }
            },
            dismissButton = {
                TextButton(onClick = { cancelOrder = null }) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun QuickPaymentDialog(
    order: Order,
    onDismiss: () -> Unit,
    onSubmit: (Long, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf(order.balanceXof.toString()) }
    var method by remember { mutableStateOf(PaymentMethod.ESPECES) }
    var ref by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Encaissement ${order.number}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reste à payer : ${order.balanceXof.formatXof()}")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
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
                        FilterChip(
                            selected = method == pm,
                            onClick = { method = pm },
                            label = { Text(pm.labelFr) }
                        )
                    }
                }
                if (method != PaymentMethod.ESPECES) {
                    OutlinedTextField(
                        value = ref,
                        onValueChange = { ref = it },
                        label = { Text("Référence transaction (Wave/OM/MTN/Banque)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            val amount = amountText.toLongOrNull() ?: 0L
            Button(
                enabled = amount > 0L,
                onClick = { onSubmit(amount, method.name, ref) }
            ) { Text("Valider paiement") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
