package com.example.feature.delivery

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.SignaturePadCanvas
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.DeliveryStatus
import com.example.core.model.GarmentStage
import com.example.core.model.OrderStatus
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.ExternalChannelLauncher
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.advanceGarment
import com.example.ui.createDelivery
import com.example.ui.sendNotification
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber
import com.example.ui.updateDeliveryStatus
import com.example.ui.updateOrderStatus

@Composable
fun Group09DeliveryRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E094 -> ReadyForPickupScreen(state, viewModel, navigator)
        ScreenId.E095 -> CounterPickupScreen(entityId, state, navigator)
        ScreenId.E096 -> PartialPickupScreen(entityId, state, viewModel, navigator)
        ScreenId.E097 -> HandoverProofScreen(entityId, state, viewModel, navigator)
        ScreenId.E098 -> DeliveryRequestsScreen(state, viewModel, navigator)
        ScreenId.E099 -> DeliveryRoutesScreen(state, viewModel, navigator)
        ScreenId.E100 -> DeliveryDetailScreen(entityId, state, viewModel, navigator)
        ScreenId.E101 -> DeliveryFailureScreen(entityId, state, viewModel, navigator)
        else -> DeliveryRequestsScreen(state, viewModel, navigator)
    }
}

@Composable
private fun ReadyForPickupScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val context = LocalContext.current
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    val readyOrders = state.workflow.orders.filter {
        it.status == OrderStatus.PRETE.name || it.status == OrderStatus.PARTIELLEMENT_REMISE.name
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Prêts à retirer", "${readyOrders.size} commande(s) au comptoir") }
        if (readyOrders.isEmpty()) {
            item { EmptyStateView(Icons.Filled.CheckCircle, "Aucune commande prête", "Les commandes passent à Prête dès la fin du rangement.") }
        } else {
            items(readyOrders, key = { it.id }) { ord ->
                val customer = state.core.customers.firstOrNull { it.id == ord.customerId }
                val phone = ord.customerPhone.ifBlank { customer?.phonePrimary.orEmpty() }
                val readyMsg = ExternalChannelLauncher.renderMessageTemplate(
                    template = settings.whatsappTemplateReady,
                    customerName = ord.customerName,
                    orderNumber = ord.number,
                    totalFormatted = ord.totalXof.formatXof(),
                    balanceFormatted = ord.balanceXof.formatXof()
                )
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${ord.number} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                                if (phone.isNotBlank()) {
                                    Text(phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusChip(if (ord.balanceXof > 0L) "Solde ${ord.balanceXof.formatXof()}" else "Soldé", if (ord.balanceXof > 0L) WarningAmber else SuccessGreen)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.sendNotification(ord.customerId, ord.customerName, "WHATSAPP", "PRETE", readyMsg)
                                    ExternalChannelLauncher.openWhatsApp(context, phone, readyMsg)
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.sendNotification(ord.customerId, ord.customerName, "SMS", "PRETE", readyMsg)
                                    ExternalChannelLauncher.openSms(context, phone, readyMsg)
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("SMS", maxLines = 1)
                            }
                            Button(
                                onClick = { navigator.openScreen(ScreenId.E095, ord.id) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Retrait", maxLines = 1) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterPickupScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId }
        ?: state.workflow.orders.firstOrNull { it.status == OrderStatus.PRETE.name }
    if (order == null) {
        EmptyStateView(Icons.Filled.CheckCircle, "Aucune commande à retirer", "Sélectionnez une commande prête à retirer.")
        return
    }
    val garments = state.workflow.garments.filter { it.orderId == order.id }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Retrait comptoir", "${order.number} • ${order.customerName}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pièces (${garments.size}) :", fontWeight = FontWeight.Bold)
                    garments.forEach { g ->
                        val stage = GarmentStage.fromRaw(g.stage)
                        Text("• ${g.code} — ${g.articleName} (${stage.labelFr} • ${g.rackLocation.ifBlank { "Comptoir" }})", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Solde restant : ${order.balanceXof.formatXof()}", fontWeight = FontWeight.Bold, color = if (order.balanceXof > 0L) ErrorRedAccessible else SuccessGreen)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (order.balanceXof > 0L) {
                            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E104, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Encaisser")
                            }
                        }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E096, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Partiel")
                        }
                        Button(onClick = { navigator.openScreen(ScreenId.E097, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Remise")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PartialPickupScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId }
        ?: state.workflow.orders.firstOrNull { it.status == OrderStatus.PRETE.name || it.status == OrderStatus.PARTIELLEMENT_REMISE.name }
    if (order == null) {
        EmptyStateView(Icons.Filled.CheckCircle, "Aucune commande", "Aucune commande sélectionnée.")
        return
    }
    val remainingGarments = state.workflow.garments.filter { it.orderId == order.id && it.stage != GarmentStage.REMISE.name }
    var selectedIds by remember(order.id) { mutableStateOf(remainingGarments.take(1).map { it.id }.toSet()) }
    var note by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Retrait partiel", "${order.number} • Solde : ${order.balanceXof.formatXof()}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sélectionnez les pièces remises (${selectedIds.size}/${remainingGarments.size}) :", fontWeight = FontWeight.Bold)
                    if (remainingGarments.isEmpty()) {
                        Text("Toutes les pièces de cette commande sont déjà marquées comme remises.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        remainingGarments.forEach { g ->
                            val checked = g.id in selectedIds
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { c ->
                                        selectedIds = if (c) selectedIds + g.id else selectedIds - g.id
                                    }
                                )
                                Column {
                                    Text("${g.code} — ${g.articleName}", fontWeight = FontWeight.Medium)
                                    Text("Emplacement : ${g.rackLocation.ifBlank { "Comptoir" }}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    PressingTextField(value = note, onValueChange = { note = it }, label = "Observation de remise partielle")
                    Button(
                        enabled = (selectedIds.isNotEmpty() || remainingGarments.isEmpty()) && note.isNotBlank() && state.can(AppPermission.DELIVER_ORDER),
                        onClick = {
                            val chosen = remainingGarments.filter { it.id in selectedIds }
                            chosen.forEach { g -> viewModel.advanceGarment(g, GarmentStage.REMISE) }
                            val codes = chosen.joinToString(", ") { it.code }
                            val targetStatus = if (chosen.size >= remainingGarments.size && remainingGarments.isNotEmpty()) {
                                OrderStatus.REMISE
                            } else {
                                OrderStatus.PARTIELLEMENT_REMISE
                            }
                            viewModel.updateOrderStatus(
                                order = order,
                                newStatus = targetStatus,
                                signatureNote = "${note.trim()}${if (codes.isNotBlank()) " [$codes]" else ""}"
                            )
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Confirmer remise (${selectedIds.size} pièce(s))") }
                }
            }
        }
    }
}

@Composable
fun HandoverProofContent(
    orderNumber: String,
    defaultRecipient: String,
    operatorName: String,
    canDeliver: Boolean,
    onSubmitProof: (proofNote: String) -> Unit
) {
    var recipient by remember(defaultRecipient) { mutableStateOf(defaultRecipient) }
    var signatureStrokes by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("screen_e097_handover"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Preuve de remise", orderNumber)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Agent : $operatorName", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    PressingTextField(
                        value = recipient,
                        onValueChange = { recipient = it },
                        label = "Nom du réceptionnaire / code PIN *",
                        modifier = Modifier.testTag("handover_recipient_input")
                    )
                    SignaturePadCanvas(onStrokeCountChanged = { signatureStrokes = it })
                    Button(
                        enabled = recipient.trim().length >= 3 && canDeliver,
                        onClick = {
                            val sigInfo = if (signatureStrokes > 0) {
                                " | Signature tactile ($signatureStrokes trait(s))"
                            } else {
                                " | Validation PIN/Identité"
                            }
                            onSubmitProof("${recipient.trim()}$sigInfo")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("handover_submit_button")
                    ) {
                        Text(
                            if (signatureStrokes > 0) "Valider preuve signée & clôturer"
                            else "Enregistrer preuve & clôturer"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HandoverProofScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val delivery = state.ops.deliveries.firstOrNull { it.id == entityId }
    val order = state.workflow.orders.firstOrNull { it.id == entityId || it.id == delivery?.orderId }
        ?: state.workflow.orders.firstOrNull()
    val refLabel = delivery?.orderNumber ?: order?.number ?: "Validation finale"
    val defaultRecipient = "Retiré par ${order?.customerName ?: delivery?.customerName ?: "client"}"

    HandoverProofContent(
        orderNumber = refLabel,
        defaultRecipient = defaultRecipient,
        operatorName = state.profile?.displayName ?: "Opérateur",
        canDeliver = state.can(AppPermission.DELIVER_ORDER),
        onSubmitProof = { proof ->
            if (delivery != null) {
                viewModel.updateDeliveryStatus(delivery, DeliveryStatus.LIVREE, proofNote = proof, failureReason = "")
            } else if (order != null) {
                viewModel.updateOrderStatus(order, OrderStatus.REMISE, signatureNote = proof)
            }
            navigator.back()
        }
    )
}

@Composable
private fun DeliveryRequestsScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val activeOrders = state.workflow.orders.filter { it.status != OrderStatus.ANNULEE.name && it.status != OrderStatus.REMISE.name }
    var selectedOrderId by remember(activeOrders.size) { mutableStateOf(activeOrders.firstOrNull()?.id ?: "") }
    val selectedOrder = activeOrders.firstOrNull { it.id == selectedOrderId } ?: activeOrders.firstOrNull()
    val customerAddress = remember(selectedOrder?.customerId, state.core.customers) {
        state.core.customers.firstOrNull { it.id == selectedOrder?.customerId }?.address.orEmpty()
    }
    var missionType by remember { mutableStateOf("LIVRAISON") }
    var address by remember(selectedOrder?.id) { mutableStateOf(customerAddress) }
    var driverName by remember { mutableStateOf("") }
    var feeText by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Demandes de livraison", "${state.ops.deliveries.size} mission(s)")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("LIVRAISON", "COLLECTE").forEach { type ->
                            FilterChip(selected = missionType == type, onClick = { missionType = type }, label = { Text(type) })
                        }
                    }
                    Text("Sélectionner la commande :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    if (activeOrders.isEmpty()) {
                        Text("Aucune commande active disponible.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeOrders.take(12).forEach { ord ->
                                FilterChip(
                                    selected = selectedOrder?.id == ord.id,
                                    onClick = { selectedOrderId = ord.id },
                                    label = { Text("${ord.number} • ${ord.customerName.take(14)}", maxLines = 1) }
                                )
                            }
                        }
                    }
                    PressingTextField(value = address, onValueChange = { address = it }, label = "Adresse complète / repère *")
                    if (state.ops.employees.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.ops.employees.take(8).forEach { emp ->
                                FilterChip(
                                    selected = driverName == emp.name,
                                    onClick = { driverName = emp.name },
                                    label = { Text(emp.name, maxLines = 1) }
                                )
                            }
                        }
                    }
                    PressingTextField(value = driverName, onValueChange = { driverName = it }, label = "Livreur assigné")
                    PressingTextField(
                        value = feeText,
                        onValueChange = { feeText = it.filter(Char::isDigit) },
                        label = "Frais livraison (FCFA)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Button(
                        enabled = selectedOrder != null && address.isNotBlank() && state.can(AppPermission.DELIVER_ORDER),
                        onClick = {
                            if (selectedOrder != null) {
                                viewModel.createDelivery(selectedOrder, address.trim(), missionType, driverName.trim(), feeText.toLongOrNull() ?: 0L)
                                address = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Planifier mission $missionType") }
                }
            }
        }
        items(state.ops.deliveries, key = { it.id }) { del ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E100, del.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${del.orderNumber} • ${del.customerName}", fontWeight = FontWeight.Bold)
                        Text("${del.missionType} • ${del.address} • Livreur : ${del.driverName.ifBlank { "À affecter" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(DeliveryStatus.fromRaw(del.status).labelFr, RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun DeliveryRoutesScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val context = LocalContext.current
    val active = state.ops.deliveries.filter { it.status == DeliveryStatus.PLANIFIEE.name || it.status == DeliveryStatus.EN_COURS.name }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Tournées livraison", "${active.size} arrêt(s) en tournée") }
        if (active.isEmpty()) {
            item { EmptyStateView(Icons.Filled.LocalShipping, "Aucune tournée en cours", "Planifiez une nouvelle demande de livraison.") }
        } else {
            items(active, key = { it.id }) { del ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${del.orderNumber} — ${del.address}", fontWeight = FontWeight.Bold)
                                Text("Livreur : ${del.driverName.ifBlank { "Équipe" }} • ${del.customerName}", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusChip(DeliveryStatus.fromRaw(del.status).labelFr, TurquoiseTealAccessible)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { ExternalChannelLauncher.openMapsNavigation(context, del.address) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("GPS")
                            }
                            if (del.status == DeliveryStatus.PLANIFIEE.name) {
                                OutlinedButton(
                                    onClick = { viewModel.updateDeliveryStatus(del, DeliveryStatus.EN_COURS, "", "") },
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                ) { Text("Démarrer") }
                            }
                            Button(
                                onClick = { navigator.openScreen(ScreenId.E100, del.id) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Détail") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryDetailScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val context = LocalContext.current
    val del = state.ops.deliveries.firstOrNull { it.id == entityId } ?: state.ops.deliveries.firstOrNull()
    if (del == null) {
        EmptyStateView(Icons.Filled.LocalShipping, "Aucune livraison sélectionnée", "Sélectionnez une livraison depuis la liste des demandes ou tournées.")
        return
    }
    var launchError by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Détail livraison", "${del.orderNumber} • ${del.customerName}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(DeliveryStatus.fromRaw(del.status).labelFr, RoyalBlue)
                    Text("Adresse : ${del.address}", fontWeight = FontWeight.Medium)
                    Text("Téléphone : ${del.customerPhone.ifBlank { "Non renseigné" }}")
                    Text("Frais : ${del.feeXof.formatXof()} • Livreur : ${del.driverName.ifBlank { "-" }}")
                    if (del.proofNote.isNotBlank()) {
                        Text("Preuve enregistrée : ${del.proofNote}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                    }
                    if (!launchError.isNullOrBlank()) {
                        Text(launchError!!, style = MaterialTheme.typography.bodySmall, color = ErrorRedAccessible)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                ExternalChannelLauncher.dialPhone(context, del.customerPhone)
                                    .onFailure { launchError = it.localizedMessage }
                            },
                            enabled = del.customerPhone.isNotBlank(),
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Appeler")
                        }
                        OutlinedButton(
                            onClick = {
                                val msg = "Bonjour ${del.customerName}, notre livreur Pressing Pro est en route pour la commande ${del.orderNumber}."
                                viewModel.sendNotification("", del.customerName, "WHATSAPP", "COLLECTE", msg)
                                ExternalChannelLauncher.openWhatsApp(context, del.customerPhone, msg)
                                    .onFailure { launchError = it.localizedMessage }
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WhatsApp")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalChannelLauncher.openMapsNavigation(context, del.address)
                                .onFailure { launchError = it.localizedMessage }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Navigation, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ouvrir l'itinéraire GPS")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E101, del.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Échec", color = ErrorRedAccessible)
                        }
                        Button(onClick = { navigator.openScreen(ScreenId.E097, del.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Livrer & signer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryFailureScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val del = state.ops.deliveries.firstOrNull { it.id == entityId } ?: state.ops.deliveries.firstOrNull()
    if (del == null) {
        EmptyStateView(Icons.Filled.Warning, "Aucune mission", "Sélectionnez une mission de livraison.")
        return
    }
    var reason by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Échec livraison", "${del.orderNumber} • ${del.address}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif d'échec (client absent, adresse erronée...) *")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            enabled = reason.isNotBlank(),
                            onClick = {
                                viewModel.updateDeliveryStatus(del, DeliveryStatus.PLANIFIEE, "", "Replanifiée: ${reason.trim()}")
                                navigator.back()
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Replanifier") }
                        Button(
                            enabled = reason.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = ErrorRedAccessible),
                            onClick = {
                                viewModel.updateDeliveryStatus(del, DeliveryStatus.ECHEC, "", reason.trim())
                                navigator.back()
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Retour agence") }
                    }
                }
            }
        }
    }
}
