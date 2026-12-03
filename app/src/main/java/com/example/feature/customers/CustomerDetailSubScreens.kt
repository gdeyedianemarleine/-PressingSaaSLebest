package com.example.feature.customers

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.PagedListFooter
import com.example.core.design.PressingTextField
import com.example.core.design.ResponsiveListDetailPane
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.design.StickyBottomActionBar
import com.example.core.design.UnsavedDraftBackHandler
import com.example.core.model.AppPermission
import com.example.core.model.Customer
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.ExternalChannelLauncher
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.DuplicateCustomerPair
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.mergeCustomers
import com.example.ui.saveCustomer
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

@Composable
fun Group04CustomersRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val selected = state.core.customers.firstOrNull { it.id == entityId }
    when (screenId) {
        ScreenId.E036 -> CustomersResponsiveListScreen(state, viewModel, navigator)
        ScreenId.E037 -> CustomerFormScreen(null, state, viewModel, navigator)
        ScreenId.E038 -> CustomerDetailHubScreen(selected, state, viewModel, navigator)
        ScreenId.E039 -> CustomerFormScreen(selected, state, viewModel, navigator)
        ScreenId.E040 -> CustomersDuplicatesScreen(state, viewModel)
        ScreenId.E041 -> CustomerOrderHistoryScreen(selected, state, navigator)
        ScreenId.E042 -> CustomerPaymentHistoryScreen(selected, state)
        ScreenId.E043 -> CustomerReceivablesScreen(selected, state, navigator)
        ScreenId.E044 -> CustomerLoyaltyPreferencesScreen(selected, state, viewModel)
        ScreenId.E045 -> CustomersImportExportScreen(state, viewModel)
        else -> CustomersScreen(state, viewModel)
    }
}

@Composable
private fun CustomersResponsiveListScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("TOUS") }
    var visibleLimit by remember { mutableIntStateOf(20) }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }

    val filtered = state.core.customers
        .filter { !it.archived }
        .filter { typeFilter == "TOUS" || it.customerType == typeFilter }
        .filter {
            query.isBlank() || it.name.contains(query, true) ||
                it.phonePrimary.contains(query, true) || it.quarter.contains(query, true)
        }
    val paged = filtered.take(visibleLimit)

    ResponsiveListDetailPane(
        hasSelection = selectedCustomer != null,
        listPane = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(
                        title = "Clients",
                        subtitle = "${filtered.size} actif(s)",
                        actionText = if (state.can(AppPermission.MANAGE_CUSTOMERS)) "+ Nouveau" else null,
                        onAction = { navigator.openScreen(ScreenId.E037) }
                    )
                    PressingTextField(
                        value = query,
                        onValueChange = { query = it; visibleLimit = 20 },
                        label = "Rechercher nom, téléphone, quartier",
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        listOf("TOUS", "PARTICULIER", "ENTREPRISE").forEach { t ->
                            FilterChip(selected = typeFilter == t, onClick = { typeFilter = t }, label = { Text(t) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E040) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Doublons")
                        }
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E045) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Import/Export")
                        }
                    }
                }
                if (paged.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.People,
                            title = "Aucun client",
                            description = "Enregistrez vos clients particuliers et entreprises.",
                            actionLabel = if (state.can(AppPermission.MANAGE_CUSTOMERS)) "Nouveau client" else null,
                            onAction = { navigator.openScreen(ScreenId.E037) }
                        )
                    }
                } else {
                    items(paged, key = { it.id }) { c ->
                        ElevatedCard(
                            onClick = { selectedCustomer = c },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, fontWeight = FontWeight.Bold)
                                    Text("${c.phonePrimary} • ${c.quarter.ifBlank { c.customerType }}", style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    StatusChip(
                                        label = "${c.loyaltyPoints} pts",
                                        color = TurquoiseTealAccessible,
                                        icon = Icons.Filled.Star
                                    )
                                    if (c.balanceDueXof > 0L) {
                                        Text(c.balanceDueXof.formatXof(), style = MaterialTheme.typography.labelSmall, color = ErrorRedAccessible)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        PagedListFooter(paged.size, filtered.size, onShowMore = { visibleLimit += 20 })
                    }
                }
            }
        },
        detailPane = {
            val current = selectedCustomer
            if (current == null) {
                EmptyStateView(Icons.Filled.People, "Sélectionnez un client", "Consultez sa fiche, ses créances et son historique.")
            } else {
                CustomerDetailHubScreen(
                    customer = current,
                    state = state,
                    viewModel = viewModel,
                    navigator = navigator,
                    onBackInline = { selectedCustomer = null }
                )
            }
        }
    )
}

@Composable
private fun CustomerFormScreen(
    existing: Customer?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var phone1 by remember(existing?.id) { mutableStateOf(existing?.phonePrimary.orEmpty()) }
    var phone2 by remember(existing?.id) { mutableStateOf(existing?.phoneSecondary.orEmpty()) }
    var quarter by remember(existing?.id) { mutableStateOf(existing?.quarter.orEmpty()) }
    var address by remember(existing?.id) { mutableStateOf(existing?.address.orEmpty()) }
    var email by remember(existing?.id) { mutableStateOf(existing?.email.orEmpty()) }
    var customerType by remember(existing?.id) { mutableStateOf(existing?.customerType ?: "PARTICULIER") }
    var prefs by remember(existing?.id) { mutableStateOf(existing?.preferences.orEmpty()) }
    var sms by remember(existing?.id) { mutableStateOf(existing?.consentSms ?: true) }
    var wa by remember(existing?.id) { mutableStateOf(existing?.consentWhatsapp ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val hasUnsaved = name != (existing?.name ?: "") || phone1 != (existing?.phonePrimary ?: "")
    UnsavedDraftBackHandler(
        hasUnsavedChanges = hasUnsaved,
        onSaveDraft = null,
        onDiscardAndBack = { navigator.back() }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(if (existing == null) "Nouveau client" else "Modifier client")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = customerType == "PARTICULIER", onClick = { customerType = "PARTICULIER" }, label = { Text("Particulier") })
                FilterChip(selected = customerType == "ENTREPRISE", onClick = { customerType = "ENTREPRISE" }, label = { Text("Entreprise / Pro") })
            }
            PressingTextField(name, { name = it }, "Nom complet *", errorText = errorMsg)
            PressingTextField(phone1, { phone1 = it }, "Téléphone principal *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            PressingTextField(phone2, { phone2 = it }, "Téléphone secondaire", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            PressingTextField(quarter, { quarter = it }, "Quartier / Commune")
            PressingTextField(address, { address = it }, "Adresse")
            PressingTextField(email, { email = it }, "E-mail", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            PressingTextField(prefs, { prefs = it }, "Préférences (cintre, plié, sans parfum)")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = sms, onCheckedChange = { sms = it }); Text("SMS")
                Spacer(Modifier.width(12.dp))
                Checkbox(checked = wa, onCheckedChange = { wa = it }); Text("WhatsApp")
            }
        }
        StickyBottomActionBar {
            OutlinedButton(onClick = { navigator.back() }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                Text("Annuler")
            }
            Button(
                onClick = {
                    if (name.trim().length < 2 || phone1.trim().length < 4) {
                        errorMsg = "Nom (2+ car.) et téléphone (4+ chiffres) requis."
                    } else {
                        errorMsg = null
                        viewModel.saveCustomer(
                            existing?.id, name, phone1, phone2, address, quarter, email, customerType, prefs, sms, wa,
                            existing?.archived ?: false
                        )
                        navigator.back()
                    }
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) { Text("Enregistrer") }
        }
    }
}

@Composable
private fun CustomerDetailHubScreen(
    customer: Customer?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator,
    onBackInline: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val target = customer ?: state.core.customers.firstOrNull()
    if (target == null) {
        EmptyStateView(Icons.Filled.People, "Client introuvable", "Sélectionnez un client depuis la liste.")
        return
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (onBackInline != null) {
            OutlinedButton(onClick = onBackInline, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Retour liste")
            }
        }
        SectionHeader("Fiche client", target.name)
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Téléphone : ${target.phonePrimary}", fontWeight = FontWeight.Bold)
                if (target.quarter.isNotBlank()) Text("Quartier : ${target.quarter}")
                if (target.address.isNotBlank()) Text("Adresse : ${target.address}")
                Text("Type : ${target.customerType} • Fidélité : ${target.loyaltyPoints} pts")
                Text("Solde dû : ${target.balanceDueXof.formatXof()}", color = if (target.balanceDueXof > 0L) ErrorRedAccessible else SuccessGreen, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { ExternalChannelLauncher.dialPhone(context, target.phonePrimary) },
                        enabled = target.phonePrimary.isNotBlank(),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Appeler")
                    }
                    OutlinedButton(
                        onClick = {
                            val msg = "Bonjour ${target.name}, merci pour votre confiance chez ${state.core.tenant?.name ?: "Pressing Pro"}."
                            ExternalChannelLauncher.openWhatsApp(context, target.phonePrimary, msg)
                        },
                        enabled = target.phonePrimary.isNotBlank(),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "WhatsApp")
                    }
                    OutlinedButton(
                        onClick = {
                            val msg = "Bonjour ${target.name}, votre pressing ${state.core.tenant?.name ?: "Pressing Pro"} reste à votre écoute."
                            ExternalChannelLauncher.openSms(context, target.phonePrimary, msg)
                        },
                        enabled = target.phonePrimary.isNotBlank(),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = "SMS")
                    }
                }
            }
        }
        Button(
            onClick = { navigator.openScreen(ScreenId.E054) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Nouvelle commande pour ce client")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E039, target.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Modifier") }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E041, target.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Commandes") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E042, target.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Paiements") }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E043, target.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Créances") }
        }
        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E044, target.id) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
            Text("Fidélité & Préférences")
        }
    }
}

@Composable
private fun CustomersDuplicatesScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val pairs = remember(state.core.customers) { PressingCalculations.findDuplicateCustomers(state.core.customers) }
    var pendingMerge by remember { mutableStateOf<DuplicateCustomerPair?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Doublons clients", "${pairs.size} paire(s) potentielle(s)") }
        if (pairs.isEmpty()) {
            item { EmptyStateView(Icons.Filled.People, "Aucun doublon détecté", "Toutes vos fiches clients sont uniques.") }
        } else {
            items(pairs, key = { "${it.primary.id}_${it.duplicate.id}" }) { pair ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusChip(pair.reason, WarningAmber)
                        Text("Principal : ${pair.primary.name} (${pair.primary.phonePrimary})", fontWeight = FontWeight.Bold)
                        Text("Doublon : ${pair.duplicate.name} (${pair.duplicate.phonePrimary})", style = MaterialTheme.typography.bodySmall)
                        if (state.can(AppPermission.MERGE_CUSTOMERS)) {
                            Button(
                                onClick = { pendingMerge = pair },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Fusionner vers ${pair.primary.name}")
                            }
                        }
                    }
                }
            }
        }
    }
    pendingMerge?.let { p ->
        ConfirmIrreversibleDialog(
            title = "Fusionner ${p.duplicate.name} ?",
            message = "Les points et soldes seront cumulés sur ${p.primary.name} et la fiche doublon sera archivée.",
            confirmLabel = "Fusionner",
            onConfirm = {
                viewModel.mergeCustomers(p.primary, p.duplicate)
                pendingMerge = null
            },
            onDismiss = { pendingMerge = null }
        )
    }
}

@Composable
private fun CustomerOrderHistoryScreen(entity: Customer?, state: PressingAppUiState, navigator: AppNavigator) {
    val c = entity ?: state.core.customers.firstOrNull()
    val orders = if (c == null) state.workflow.orders else state.workflow.orders.filter { it.customerId == c.id }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Historique commandes", c?.name ?: "Tous clients") }
        items(orders, key = { it.id }) { o ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E065, o.id) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(o.number, fontWeight = FontWeight.Bold)
                        Text("${o.status} • ${o.createdAt.toAbidjanFormatted()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(o.totalXof.formatXof(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CustomerPaymentHistoryScreen(entity: Customer?, state: PressingAppUiState) {
    val c = entity ?: state.core.customers.firstOrNull()
    val payments = if (c == null) state.finance.payments else state.finance.payments.filter { it.customerId == c.id }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Historique paiements", c?.name ?: "Tous clients") }
        items(payments, key = { it.id }) { p ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${p.orderNumber} • ${p.method}", fontWeight = FontWeight.Bold)
                        Text("${p.status} • ${p.createdAt.toAbidjanFormatted()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(p.amountXof.formatXof(), fontWeight = FontWeight.Bold, color = RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun CustomerReceivablesScreen(entity: Customer?, state: PressingAppUiState, navigator: AppNavigator) {
    val context = LocalContext.current
    val debtors = state.core.customers.filter { it.balanceDueXof > 0L && (entity == null || it.id == entity.id) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Créances clients", "Total dû : ${debtors.sumOf { it.balanceDueXof }.formatXof()}") }
        if (debtors.isEmpty()) {
            item { EmptyStateView(Icons.Filled.People, "Aucune créance client", "Tous les comptes sélectionnés sont soldés.") }
        } else {
            items(debtors, key = { it.id }) { c ->
                val unpaidOrder = state.workflow.orders.firstOrNull { it.customerId == c.id && it.balanceXof > 0L }
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.name, fontWeight = FontWeight.Bold)
                                Text("Solde : ${c.balanceDueXof.formatXof()}${unpaidOrder?.let { " • ${it.number}" } ?: ""}", color = ErrorRedAccessible, style = MaterialTheme.typography.bodySmall)
                            }
                            StatusChip(c.customerType, WarningAmber)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val msg = "Bonjour ${c.name}, rappel amical concernant votre solde de ${c.balanceDueXof.formatXof()} chez ${state.core.tenant?.name ?: "Pressing Pro"}."
                                    ExternalChannelLauncher.openWhatsApp(context, c.phonePrimary, msg)
                                },
                                enabled = c.phonePrimary.isNotBlank(),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Relancer WA") }
                            Button(
                                onClick = { navigator.openScreen(ScreenId.E104, unpaidOrder?.id) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Encaisser") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerLoyaltyPreferencesScreen(entity: Customer?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val target = entity ?: state.core.customers.firstOrNull()
    if (target == null) {
        EmptyStateView(Icons.Filled.Star, "Aucun client", "Créez d'abord un client.")
        return
    }
    val pts = target.loyaltyPoints
    val (tierLabel, nextGoal) = when {
        pts >= 500L -> "VIP Or" to 1000L
        pts >= 200L -> "Argent" to 500L
        pts >= 50L -> "Bronze" to 200L
        else -> "Standard" to 50L
    }
    val progress = (pts.toFloat() / nextGoal.toFloat()).coerceIn(0f, 1f)
    var prefs by remember(target.id) { mutableStateOf(target.preferences) }
    var sms by remember(target.id) { mutableStateOf(target.consentSms) }
    var wa by remember(target.id) { mutableStateOf(target.consentWhatsapp) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Fidélité & Préférences", "${target.name} • $pts pts")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Palier fidélité : $tierLabel", fontWeight = FontWeight.Bold)
                    StatusChip("$pts / $nextGoal pts", TurquoiseTealAccessible, icon = Icons.Filled.Star)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = TurquoiseTealAccessible,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Plus que ${(nextGoal - pts).coerceAtLeast(0L)} pt(s) avant le palier supérieur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PressingTextField(prefs, { prefs = it }, "Préférences lavage / finition")
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = sms, onCheckedChange = { sms = it }); Text("Alertes SMS") }
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = wa, onCheckedChange = { wa = it }); Text("Alertes WhatsApp") }
                Button(
                    onClick = {
                        viewModel.saveCustomer(
                            target.id, target.name, target.phonePrimary, target.phoneSecondary,
                            target.address, target.quarter, target.email, target.customerType, prefs, sms, wa, target.archived
                        )
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) { Text("Mettre à jour") }
            }
        }
    }
}

@Composable
private fun CustomersImportExportScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    var csvInput by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Import / Export clients", "Format CSV : Nom;Telephone;Quartier")
        Button(
            onClick = {
                val csv = buildString {
                    appendLine("Nom;Telephone;Quartier;Type;Points;Solde_XOF")
                    state.core.customers.forEach { c ->
                        appendLine("${c.name};${c.phonePrimary};${c.quarter};${c.customerType};${c.loyaltyPoints};${c.balanceDueXof}")
                    }
                }
                ThermalPrinterEngine.exportCsvFile(context, "clients_${state.activeTenantId}.csv", csv).onSuccess { f ->
                    context.startActivity(ThermalPrinterEngine.shareFileIntent(context, f, "text/csv", "Export clients CSV"))
                }
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Exporter ${state.core.customers.size} client(s) en CSV")
        }
        PressingTextField(csvInput, { csvInput = it }, "Importer lignes CSV (Nom;Téléphone;Quartier)", singleLine = false)
        OutlinedButton(
            onClick = {
                val lines = csvInput.lines().filter { it.isNotBlank() }
                var imported = 0
                lines.forEach { line ->
                    val cols = line.split(";", ",")
                    if (cols.size >= 2 && cols[0].trim().length >= 2 && cols[1].trim().length >= 4) {
                        viewModel.saveCustomer(null, cols[0].trim(), cols[1].trim(), "", "", cols.getOrNull(2)?.trim().orEmpty(), "", "PARTICULIER", "", true, true)
                        imported++
                    }
                }
                if (imported > 0) {
                    csvInput = ""
                    viewModel.showFeedback("$imported client(s) importé(s)")
                } else {
                    viewModel.showFeedback("Format attendu : Nom;Téléphone;Quartier")
                }
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Importer les clients")
        }
    }
}
