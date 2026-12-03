package com.example.feature.portal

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import com.example.core.design.StatusChip
import com.example.core.model.OrderStatus
import com.example.core.model.PaymentMethod
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.ExternalChannelLauncher
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.collectPayment
import com.example.ui.saveClientPortalNotifPrefs
import com.example.ui.saveMessageTemplates
import com.example.ui.sendNotification
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.updateNotificationStatus

@Composable
fun Group15PortalRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    Column(Modifier.fillMaxSize()) {
        val tabs = if (state.currentRole == UserRole.CLIENT) {
            listOf(
                ScreenId.E149 to "Mes commandes",
                ScreenId.E145 to "Alertes",
                ScreenId.E146 to "Préférences",
                ScreenId.E152 to "Réclamation"
            )
        } else {
            listOf(
                ScreenId.E145 to "Notifications",
                ScreenId.E146 to "Préférences",
                ScreenId.E147 to "Modèles",
                ScreenId.E148 to "Historique",
                ScreenId.E149 to "Portail client",
                ScreenId.E152 to "Réclamations"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEach { (sid, lbl) ->
                OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text(lbl) }
            }
        }
        when (screenId) {
            ScreenId.E145 -> NotificationsInboxScreen(state, viewModel)
            ScreenId.E146 -> NotificationPreferencesScreen(viewModel)
            ScreenId.E147 -> MessageTemplatesScreen(viewModel)
            ScreenId.E148 -> NotificationSendHistoryScreen(state, viewModel)
            ScreenId.E149 -> ClientPortalOrdersScreen(state, navigator)
            ScreenId.E150 -> ClientPortalOrderDetailScreen(entityId, state, navigator)
            ScreenId.E151 -> ClientPortalPaymentScreen(entityId, state, viewModel, navigator)
            ScreenId.E152 -> ClientClaimScreen(entityId, state, viewModel)
            else -> NotificationsInboxScreen(state, viewModel)
        }
    }
}

@Composable
private fun NotificationsInboxScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    val activeCustomers = state.core.customers.filter { !it.archived }
    var selectedCustomerId by remember(activeCustomers.size) { mutableStateOf(activeCustomers.firstOrNull()?.id ?: "") }
    val selectedCustomer = activeCustomers.firstOrNull { it.id == selectedCustomerId }
    val customerOrders = remember(selectedCustomer?.id, state.workflow.orders) {
        if (selectedCustomer == null) state.workflow.orders.take(8)
        else state.workflow.orders.filter { it.customerId == selectedCustomer.id }
    }
    var selectedOrderId by remember(selectedCustomer?.id, customerOrders.size) { mutableStateOf(customerOrders.firstOrNull()?.id ?: "") }
    val selectedOrder = customerOrders.firstOrNull { it.id == selectedOrderId }

    var channel by remember { mutableStateOf("WHATSAPP") }
    var category by remember { mutableStateOf("PRETE") }
    var message by remember { mutableStateOf(settings.whatsappTemplateReady) }
    var dispatchStatus by remember { mutableStateOf<String?>(null) }

    fun applySavedTemplate(targetChannel: String) {
        val rawTpl = if (targetChannel == "SMS") settings.smsTemplateReminder else settings.whatsappTemplateReady
        message = ExternalChannelLauncher.renderMessageTemplate(
            template = rawTpl,
            customerName = selectedCustomer?.name ?: selectedOrder?.customerName ?: "Client",
            orderNumber = selectedOrder?.number ?: "",
            totalFormatted = selectedOrder?.totalXof?.formatXof().orEmpty(),
            balanceFormatted = selectedOrder?.balanceXof?.formatXof().orEmpty()
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Notifications", "${state.ops.notifications.size} message(s)")
            if (state.currentRole != UserRole.CLIENT) {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (activeCustomers.isNotEmpty()) {
                            Text("Destinataire client :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                activeCustomers.take(12).forEach { cust ->
                                    FilterChip(
                                        selected = selectedCustomer?.id == cust.id,
                                        onClick = { selectedCustomerId = cust.id },
                                        label = { Text(cust.name, maxLines = 1) }
                                    )
                                }
                            }
                        }
                        if (customerOrders.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                customerOrders.take(8).forEach { ord ->
                                    FilterChip(
                                        selected = selectedOrder?.id == ord.id,
                                        onClick = { selectedOrderId = ord.id },
                                        label = { Text(ord.number, maxLines = 1) }
                                    )
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("WHATSAPP", "SMS", "IN_APP", "PORTAIL").forEach { ch ->
                                FilterChip(
                                    selected = channel == ch,
                                    onClick = {
                                        channel = ch
                                        applySavedTemplate(ch)
                                    },
                                    label = { Text(ch) }
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("DEPOT", "PRETE", "RAPPEL_RETRAIT", "RAPPEL_SOLDE", "RETARD", "COLLECTE").forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        if (selectedCustomer != null) {
                            val consentOk = when (channel) {
                                "WHATSAPP" -> selectedCustomer.consentWhatsapp
                                "SMS" -> selectedCustomer.consentSms
                                else -> true
                            }
                            if (!consentOk) {
                                Text(
                                    "Attention : consentement $channel non activé sur la fiche de ${selectedCustomer.name}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarningAmber
                                )
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { applySavedTemplate(channel) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) { Text("Appliquer le modèle") }
                        }
                        PressingTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = "Message *",
                            singleLine = false,
                            modifier = Modifier.testTag("notif_message_input")
                        )
                        if (!dispatchStatus.isNullOrBlank()) {
                            Text(dispatchStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                        }
                        Button(
                            enabled = message.isNotBlank(),
                            onClick = {
                                val targetName = selectedCustomer?.name ?: selectedOrder?.customerName ?: "Client"
                                val targetPhone = selectedCustomer?.phonePrimary ?: selectedOrder?.customerPhone.orEmpty()
                                val rendered = ExternalChannelLauncher.renderMessageTemplate(
                                    template = message,
                                    customerName = targetName,
                                    orderNumber = selectedOrder?.number.orEmpty(),
                                    totalFormatted = selectedOrder?.totalXof?.formatXof().orEmpty(),
                                    balanceFormatted = selectedOrder?.balanceXof?.formatXof().orEmpty()
                                )
                                viewModel.sendNotification(selectedCustomer?.id.orEmpty(), targetName, channel, category, rendered)
                                when (channel) {
                                    "WHATSAPP" -> ExternalChannelLauncher.openWhatsApp(context, targetPhone, rendered)
                                        .onSuccess { dispatchStatus = "Notification tracée et WhatsApp ouvert." }
                                        .onFailure { dispatchStatus = "Notification enregistrée (WhatsApp indisponible sur cet appareil)." }
                                    "SMS" -> ExternalChannelLauncher.openSms(context, targetPhone, rendered)
                                        .onSuccess { dispatchStatus = "Notification tracée et SMS ouvert." }
                                        .onFailure { dispatchStatus = "Notification enregistrée (application SMS indisponible)." }
                                    else -> dispatchStatus = "Notification $channel enregistrée pour $targetName."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("notif_send_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (channel) {
                                    "WHATSAPP" -> "Enregistrer & ouvrir WhatsApp"
                                    "SMS" -> "Enregistrer & ouvrir SMS"
                                    else -> "Envoyer notification"
                                }
                            )
                        }
                    }
                }
            }
        }
        items(state.ops.notifications, key = { it.id }) { notif ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${notif.channel} • ${notif.category} • ${notif.customerName}", fontWeight = FontWeight.Bold)
                        Text(notif.message, style = MaterialTheme.typography.bodySmall)
                    }
                    if (notif.status != "LU") {
                        OutlinedButton(onClick = { viewModel.updateNotificationStatus(notif.id, "LU", notif.rating) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Marquer lu")
                        }
                    } else {
                        StatusChip("Lu", SuccessGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPreferencesScreen(viewModel: PressingViewModel) {
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    var orderAlerts by remember(settings) { mutableStateOf(settings.clientPortalOrderNotifs) }
    var promoAlerts by remember(settings) { mutableStateOf(settings.clientPortalPromoNotifs) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Préférences de notifications")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Alertes suivi commandes & retraits")
                        Switch(checked = orderAlerts, onCheckedChange = { orderAlerts = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Offres & actualités pressing")
                        Switch(checked = promoAlerts, onCheckedChange = { promoAlerts = it })
                    }
                    Button(
                        onClick = { viewModel.saveClientPortalNotifPrefs(orderAlerts, promoAlerts) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Enregistrer préférences") }
                }
            }
        }
    }
}

@Composable
private fun MessageTemplatesScreen(viewModel: PressingViewModel) {
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    var waTpl by remember(settings) { mutableStateOf(settings.whatsappTemplateReady) }
    var smsTpl by remember(settings) { mutableStateOf(settings.smsTemplateReminder) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Modèles de messages", "Variables : {client}, {commande}, {total}, {solde}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = waTpl, onValueChange = { waTpl = it }, label = "Modèle WhatsApp", singleLine = false)
                    PressingTextField(value = smsTpl, onValueChange = { smsTpl = it }, label = "Modèle SMS", singleLine = false)
                    Text("Aperçu : ${waTpl.replace("{client}", "[Client]").replace("{commande}", "[N° commande]").replace("{solde}", "[Montant]")}", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { viewModel.saveMessageTemplates(waTpl, smsTpl) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Sauvegarder modèles") }
                }
            }
        }
    }
}

@Composable
private fun NotificationSendHistoryScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var filterChannel by remember { mutableStateOf<String?>(null) }
    val items = state.ops.notifications.filter { filterChannel == null || it.channel == filterChannel }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Historique des envois", "${items.size} envoi(s)")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = filterChannel == null, onClick = { filterChannel = null }, label = { Text("Tous") })
                listOf("IN_APP", "SMS", "WHATSAPP", "PORTAIL").forEach { ch ->
                    FilterChip(selected = filterChannel == ch, onClick = { filterChannel = ch }, label = { Text(ch) })
                }
            }
        }
        items(items, key = { it.id }) { notif ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${notif.channel} • ${notif.customerName}", fontWeight = FontWeight.Bold)
                        Text(notif.message, style = MaterialTheme.typography.bodySmall)
                    }
                    if (notif.status == "ECHOUE") {
                        OutlinedButton(onClick = { viewModel.updateNotificationStatus(notif.id, "ENVOYE") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text("Réessayer") }
                    } else {
                        StatusChip(notif.status, SuccessGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientPortalOrdersScreen(state: PressingAppUiState, navigator: AppNavigator) {
    var query by remember { mutableStateOf("") }
    val orders = state.workflow.orders.filter {
        query.isBlank() || it.number.contains(query, true) || it.customerPhone.contains(query, true)
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Portail client — Mes commandes")
            PressingTextField(value = query, onValueChange = { query = it }, label = "Rechercher par N° commande ou téléphone")
        }
        items(orders, key = { it.id }) { ord ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E150, ord.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${ord.number} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                        Text("Total ${ord.totalXof.formatXof()} • Solde ${ord.balanceXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(OrderStatus.fromRaw(ord.status).labelFr, RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun ClientPortalOrderDetailScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    if (order == null) {
        EmptyStateView(Icons.Filled.Notifications, "Aucune commande", "Sélectionnez une commande dans votre liste.")
        return
    }
    val garments = state.workflow.garments.filter { it.orderId == order.id }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Suivi commande ${order.number}", OrderStatus.fromRaw(order.status).labelFr)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Total : ${order.totalXof.formatXof()} • Solde à régler : ${order.balanceXof.formatXof()}")
                    garments.forEach { g -> Text("• ${g.articleName} (${g.stage})", style = MaterialTheme.typography.bodySmall) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        if (order.balanceXof > 0L) {
                            Button(onClick = { navigator.openScreen(ScreenId.E151, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Régler en ligne")
                            }
                        }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E152, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Contacter")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientPortalPaymentScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull { it.balanceXof > 0L }
    if (order == null) {
        EmptyStateView(Icons.Filled.Notifications, "Aucun solde à régler", "Toutes vos commandes sont soldées.")
        return
    }
    var method by remember { mutableStateOf(PaymentMethod.WAVE) }
    var ref by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Paiement en ligne", "${order.number} • Solde : ${order.balanceXof.formatXof()}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PaymentMethod.WAVE, PaymentMethod.ORANGE_MONEY, PaymentMethod.MTN_MONEY).forEach { pm ->
                            FilterChip(selected = method == pm, onClick = { method = pm }, label = { Text(pm.labelFr) })
                        }
                    }
                    PressingTextField(value = ref, onValueChange = { ref = it }, label = "Numéro / Référence de transaction *")
                    Button(
                        enabled = order.balanceXof > 0L && ref.isNotBlank(),
                        onClick = {
                            viewModel.collectPayment(order, order.balanceXof, method.name, ref, confirmImmediately = false)
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Initier paiement (${order.balanceXof.formatXof()})") }
                }
            }
        }
    }
}

@Composable
private fun ClientClaimScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    var orderRef by remember(entityId) { mutableStateOf(state.workflow.orders.firstOrNull { it.id == entityId }?.number ?: "") }
    var reason by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Réclamation & avis client")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = orderRef, onValueChange = { orderRef = it }, label = "N° commande concernée")
                    PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { s ->
                            FilterChip(selected = rating == s, onClick = { rating = s }, label = { Text("$s★") })
                        }
                    }
                    PressingTextField(value = message, onValueChange = { message = it }, label = "Votre message *", singleLine = false)
                    Button(
                        enabled = message.isNotBlank(),
                        onClick = {
                            viewModel.sendNotification(
                                customerId = "",
                                customerName = "Portail Client",
                                channel = "PORTAIL",
                                category = "TICKET_SUPPORT",
                                message = "[$orderRef - $reason] $message",
                                rating = rating.toLong()
                            )
                            message = ""
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Envoyer réclamation / avis") }
                }
            }
        }
    }
}
