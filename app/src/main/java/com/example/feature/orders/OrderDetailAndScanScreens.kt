package com.example.feature.orders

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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.Bitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.camera.CameraXCaptureViewfinder
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.GarmentStage
import com.example.core.model.OrderStatus
import com.example.core.model.PaymentMethod
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.advanceGarment
import com.example.ui.collectPayment
import com.example.ui.deleteDraftAfterSync
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.transferGarmentInterAgency
import com.example.ui.updateOrderControlled
import com.example.ui.updateOrderStatus

@Composable
internal fun OrderDepositPaymentScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull { it.balanceXof > 0L }
    if (order == null) {
        EmptyStateView(Icons.Filled.Payments, "Aucun solde à encaisser", "Sélectionnez une commande pour encaisser un acompte.")
        return
    }
    var amountText by remember(order.id) { mutableStateOf(order.balanceXof.toString()) }
    var method by remember { mutableStateOf(PaymentMethod.ESPECES) }
    var ref by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Acompte et paiement", "${order.number} • Reste : ${order.balanceXof.formatXof()}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PressingTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = "Montant reçu (FCFA)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethod.entries.forEach { pm ->
                            FilterChip(selected = method == pm, onClick = { method = pm }, label = { Text(pm.labelFr) })
                        }
                    }
                    if (method != PaymentMethod.ESPECES) {
                        PressingTextField(value = ref, onValueChange = { ref = it }, label = "Référence fournisseur")
                    }
                    val amt = amountText.toLongOrNull() ?: 0L
                    val isMm = method in setOf(PaymentMethod.WAVE, PaymentMethod.ORANGE_MONEY, PaymentMethod.MTN_MONEY)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E064, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Ignorer acompte")
                        }
                        Button(
                            enabled = amt > 0L && state.can(AppPermission.COLLECT_PAYMENT),
                            onClick = {
                                viewModel.collectPayment(order, amt, method.name, ref, confirmImmediately = !isMm)
                                navigator.openScreen(ScreenId.E064, order.id)
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text(if (isMm) "Initier Mobile Money" else "Encaisser") }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OrderConfirmationScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.CheckCircle, "Aucune commande confirmée", "Créez une commande pour afficher la confirmation.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Dépôt confirmé", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("Numéro de commande : ${order.number}", fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                    Text("Client : ${order.customerName} (${order.customerPhone})")
                    Text("Total : ${order.totalXof.formatXof()} • Payé : ${order.paidXof.formatXof()} • Solde : ${order.balanceXof.formatXof()}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { navigator.openScreen(ScreenId.E075, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Icon(Icons.Filled.Print, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Reçu 58/80mm")
                        }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E077, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Étiquettes")
                        }
                    }
                    OutlinedButton(onClick = { navigator.openScreen(ScreenId.E065, order.id) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                        Text("Ouvrir la fiche commande")
                    }
                }
            }
        }
    }
}

@Composable
internal fun OrderDetailScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.CheckCircle, "Aucune commande", "Sélectionnez une commande depuis la liste.")
        return
    }
    val lines = state.workflow.orderLines.filter { it.orderId == order.id }
    val garments = state.workflow.garments.filter { it.orderId == order.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Commande ${order.number}", "${order.customerName} • ${order.customerPhone}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusChip(OrderStatus.fromRaw(order.status).labelFr, RoyalBlue)
                        Text(order.totalXof.formatXof(), fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Versé : ${order.paidXof.formatXof()} • Solde : ${order.balanceXof.formatXof()}")
                    Text("Créée : ${order.createdAt.toAbidjanFormatted()}", style = MaterialTheme.typography.bodySmall)
                    if (order.notes.isNotBlank()) Text("Notes : ${order.notes}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    lines.forEach { ln ->
                        Text("• ${ln.quantity}x ${ln.articleName} (${ln.serviceType}) -> ${ln.lineTotalXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E066, order.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Modifier") }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E075, order.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Reçu") }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E076, order.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Facture") }
                        if (order.balanceXof > 0L) {
                            Button(onClick = { navigator.openScreen(ScreenId.E104, order.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Encaisser") }
                        }
                        if (order.status != OrderStatus.ANNULEE.name && order.status != OrderStatus.REMISE.name) {
                            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E067, order.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Text("Annuler", color = ErrorRedAccessible)
                            }
                        }
                    }
                }
            }
        }
        items(garments, key = { it.id }) { g ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E071, g.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                        Text("${g.serviceType} • ${g.rackLocation.ifBlank { "Atelier" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(GarmentStage.fromRaw(g.stage).labelFr, RoyalBlue)
                }
            }
        }
    }
}

@Composable
internal fun OrderControlledEditScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.Edit, "Aucune commande", "Sélectionnez une commande à ajuster.")
        return
    }
    var express by remember(order.id) { mutableStateOf(order.express) }
    var delayHours by remember(order.id) { mutableStateOf("24") }
    var discountText by remember(order.id) { mutableStateOf(order.discountXof.toString()) }
    var deliveryText by remember(order.id) { mutableStateOf(order.deliveryFeeXof.toString()) }
    var notes by remember(order.id) { mutableStateOf(order.notes) }
    var reason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Modification de commande", "Commande ${order.number}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Traitement Express")
                        Switch(checked = express, onCheckedChange = { express = it })
                    }
                    PressingTextField(value = delayHours, onValueChange = { delayHours = it.filter(Char::isDigit) }, label = "Nouveau délai restant (heures)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PressingTextField(value = discountText, onValueChange = { discountText = it.filter(Char::isDigit) }, label = "Remise (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PressingTextField(value = deliveryText, onValueChange = { deliveryText = it.filter(Char::isDigit) }, label = "Frais livraison (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PressingTextField(value = notes, onValueChange = { notes = it }, label = "Notes commande")
                    PressingTextField(value = reason, onValueChange = { reason = it }, label = "Justification modification *")
                    Button(
                        enabled = reason.trim().length >= 3 && state.can(AppPermission.CREATE_ORDER),
                        onClick = {
                            val h = (delayHours.toLongOrNull() ?: 24L).coerceAtLeast(1L)
                            val promised = System.currentTimeMillis() + h * 3_600_000L
                            viewModel.updateOrderControlled(
                                order = order,
                                express = express,
                                promisedAtEpochMs = promised,
                                discountXof = discountText.toLongOrNull() ?: order.discountXof,
                                deliveryFeeXof = deliveryText.toLongOrNull() ?: order.deliveryFeeXof,
                                notes = "$notes [Modif: ${reason.trim()}]".trim()
                            )
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Enregistrer modification") }
                }
            }
        }
    }
}

@Composable
internal fun OrderCancellationScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull { it.status != OrderStatus.ANNULEE.name }
    if (order == null) {
        EmptyStateView(Icons.Filled.Cancel, "Aucune commande annulable", "Aucune commande active trouvée.")
        return
    }
    var reason by remember { mutableStateOf("") }
    var confirmDialog by remember { mutableStateOf(false) }
    val associatedPayments = state.finance.payments.filter { it.orderId == order.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Annulation de commande", "${order.number} • ${order.customerName}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paiements associés : ${associatedPayments.size} (${order.paidXof.formatXof()})", color = WarningAmber)
                    PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif d'annulation obligatoire *")
                    Button(
                        enabled = reason.trim().length >= 3 && state.can(AppPermission.CANCEL_ORDER),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRedAccessible),
                        onClick = { confirmDialog = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Confirmer annulation") }
                }
            }
        }
    }
    if (confirmDialog) {
        ConfirmIrreversibleDialog(
            title = "Annuler ${order.number} ?",
            message = "Cette action annulera la commande et journalisera l'opération.",
            confirmLabel = "Annuler définitivement",
            onConfirm = {
                confirmDialog = false
                viewModel.updateOrderStatus(order, OrderStatus.ANNULEE, cancelReason = reason.trim())
                navigator.back()
            },
            onDismiss = { confirmDialog = false }
        )
    }
}

@Composable
internal fun SavedDraftsScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Brouillons enregistrés", "${state.workflow.drafts.size} brouillon(s) hors ligne") }
        if (state.workflow.drafts.isEmpty()) {
            item { EmptyStateView(Icons.Filled.CloudOff, "Aucun brouillon local", "Sauvegardez une commande en cours pour la reprendre hors ligne.") }
        } else {
            items(state.workflow.drafts, key = { it.id }) { draft ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${draft.customerName} (${draft.customerPhone})", fontWeight = FontWeight.Bold)
                            Text("Acompte prévu : ${draft.paidXof.formatXof()} • Hors connexion", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { viewModel.deleteDraftAfterSync(draft.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Text("Abandonner")
                            }
                            Button(onClick = { navigator.openScreen(ScreenId.E054, draft.customerId) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Text("Reprendre")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun UrgentOverdueOrdersScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val now = System.currentTimeMillis()
    val urgent = state.workflow.orders.filter {
        it.status != OrderStatus.REMISE.name && it.status != OrderStatus.ANNULEE.name &&
            (it.express || (it.promisedAtEpochMs in 1L until now))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Urgences et retards", "${urgent.size} commande(s) prioritaire(s)") }
        if (urgent.isEmpty()) {
            item { EmptyStateView(Icons.Filled.Schedule, "Aucun retard ni urgence critique", "Toutes les échéances sont dans les temps.") }
        } else {
            items(urgent, key = { it.id }) { ord ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ord.number} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                            StatusChip(if (ord.express) "Express" else "Retard", ErrorRedAccessible)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E065, ord.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Ouvrir")
                            }
                            Button(
                                onClick = {
                                    viewModel.updateOrderControlled(
                                        ord, true, System.currentTimeMillis() + 12 * 3_600_000L, ord.discountXof, ord.deliveryFeeXof, "${ord.notes} [Replanifiée +12h]".trim()
                                    )
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Replanifier +12h") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun UniversalScannerScreen(
    state: PressingAppUiState,
    navigator: AppNavigator,
    onScanBitmap: ((Bitmap, onDetected: (String, String) -> Unit, onError: (String) -> Unit) -> Unit)? = null
) {
    var codeInput by remember { mutableStateOf("") }
    var flashOn by remember { mutableStateOf(false) }
    var scanningBusy by remember { mutableStateOf(false) }
    var scanStatus by remember { mutableStateOf<String?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }

    val matchingOrders = state.workflow.orders.filter {
        codeInput.isNotBlank() && (it.number.contains(codeInput, true) || it.customerPhone.contains(codeInput, true))
    }
    val matchingGarments = state.workflow.garments.filter {
        codeInput.isNotBlank() && (it.code.contains(codeInput, true) || it.orderNumber.contains(codeInput, true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Scanner universel", "Lecture d'étiquettes, QR, codes-barres ou douchette")
            CameraXCaptureViewfinder(
                flashOn = flashOn,
                onToggleFlash = { flashOn = it },
                onPhotoCaptured = { _, bitmap ->
                    if (bitmap != null && onScanBitmap != null) {
                        scanningBusy = true
                        scanError = null
                        scanStatus = "Lecture de l'étiquette / code en cours..."
                        onScanBitmap(
                            bitmap,
                            { detected, note ->
                                scanningBusy = false
                                codeInput = detected
                                scanStatus = if (note.isNotBlank()) "Code lu : $detected ($note)" else "Code lu : $detected"
                                scanError = null
                            },
                            { err ->
                                scanningBusy = false
                                scanStatus = null
                                scanError = err
                            }
                        )
                    } else {
                        scanError = "Image non disponible pour la lecture automatique."
                    }
                },
                actionLabel = "Scanner l'étiquette",
                showScannerOverlay = true,
                busy = scanningBusy,
                captureButtonTag = "scanner_camera_capture_button"
            )
        }
        item {
            PressingTextField(
                value = codeInput,
                onValueChange = { codeInput = it; scanError = null },
                label = "Saisir ou scanner un code",
                leadingIcon = { Icon(Icons.Filled.QrCodeScanner, contentDescription = null) },
                modifier = Modifier.testTag("universal_scanner_input")
            )
            if (!scanStatus.isNullOrBlank()) {
                Text(
                    text = scanStatus!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (!scanError.isNullOrBlank()) {
                Text(
                    text = scanError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRedAccessible,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        items(matchingOrders, key = { "o_${it.id}" }) { ord ->
            ElevatedCard(
                onClick = { navigator.openScreen(ScreenId.E065, ord.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("scanner_order_match_${ord.id}")
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Commande ${ord.number} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                    StatusChip(OrderStatus.fromRaw(ord.status).labelFr, RoyalBlue)
                }
            }
        }
        items(matchingGarments, key = { "g_${it.id}" }) { g ->
            ElevatedCard(
                onClick = { navigator.openScreen(ScreenId.E071, g.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("scanner_garment_match_${g.id}")
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pièce ${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                    StatusChip(GarmentStage.fromRaw(g.stage).labelFr, SuccessGreen)
                }
            }
        }
    }
}

@Composable
internal fun GarmentDetailScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val garment = state.workflow.garments.firstOrNull { it.id == entityId || it.code == entityId } ?: state.workflow.garments.firstOrNull()
    if (garment == null) {
        EmptyStateView(Icons.Filled.CheckCircle, "Aucune pièce", "Les pièces générées apparaissent ici.")
        return
    }
    var targetAgency by remember { mutableStateOf(state.core.agencies.firstOrNull { it.id != garment.agencyId }?.name ?: "") }
    var transferReason by remember { mutableStateOf("") }
    val currentStage = GarmentStage.fromRaw(garment.stage)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Fiche pièce ${garment.code}", "${garment.articleName} • Commande ${garment.orderNumber}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(currentStage.labelFr, RoyalBlue)
                    Text("Prestation : ${garment.serviceType} (${garment.pieceRank}/${garment.pieceTotal})")
                    Text("Couleur / Matière : ${garment.color.ifBlank { "-" }} / ${garment.material.ifBlank { "-" }}")
                    Text("Casier : ${garment.rackLocation.ifBlank { "Non affecté" }} • Lot : ${garment.batchId.ifBlank { "-" }}")
                    if (garment.stainsNote.isNotBlank()) Text("Défauts : ${garment.stainsNote}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E077, garment.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Étiquette")
                        }
                        if (state.can(AppPermission.WORKSHOP_TRANSITION) && currentStage != GarmentStage.REMISE) {
                            val next = GarmentStage.standardPipeline.getOrNull(currentStage.stepOrder + 1)
                            if (next != null) {
                                Button(onClick = { viewModel.advanceGarment(garment, next) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                    Text("Passer -> ${next.labelFr}")
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Transfert inter-agences", fontWeight = FontWeight.Bold)
                    PressingTextField(value = targetAgency, onValueChange = { targetAgency = it }, label = "Agence destinataire")
                    PressingTextField(value = transferReason, onValueChange = { transferReason = it }, label = "Motif du transfert")
                    Button(
                        enabled = targetAgency.isNotBlank() && state.can(AppPermission.WORKSHOP_TRANSITION),
                        onClick = { viewModel.transferGarmentInterAgency(garment, targetAgency, transferReason) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Enregistrer transfert") }
                }
            }
        }
    }
}
