package com.example.feature.customers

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
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Customer
import com.example.core.model.formatXof
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.mergeCustomers
import com.example.ui.saveCustomer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun CustomersScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Customer?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedDetail by remember { mutableStateOf<Customer?>(null) }

    val customers = state.core.customers
        .filter { showArchived || !it.archived }
        .filter {
            searchQuery.isBlank() ||
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.phonePrimary.contains(searchQuery, ignoreCase = true) ||
                it.quarter.contains(searchQuery, ignoreCase = true)
        }

    // Duplicate detection by normalized primary phone
    val duplicatesByPhone = remember(state.core.customers) {
        state.core.customers
            .filter { !it.archived }
            .groupBy { it.phonePrimary.filter { ch -> ch.isDigit() } }
            .filter { (key, list) -> key.length >= 6 && list.size > 1 }
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (state.can(AppPermission.MANAGE_CUSTOMERS)) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("add_customer_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nouveau client")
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
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Rechercher par nom, téléphone ou quartier") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_search_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${customers.size} fiche(s) client(s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { showArchived = !showArchived }) {
                            Text(if (showArchived) "Masquer archivés" else "Voir archivés")
                        }
                    }
                }

                if (duplicatesByPhone.isNotEmpty() && state.can(AppPermission.MERGE_CUSTOMERS)) {
                    item {
                        val firstGroup = duplicatesByPhone.values.first()
                        Surface(
                            color = WarningAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Doublon détecté : ${firstGroup[0].name} & ${firstGroup[1].name}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(onClick = { viewModel.mergeCustomers(firstGroup[0], firstGroup[1]) }) {
                                    Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Fusionner")
                                }
                            }
                        }
                    }
                }

                if (customers.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.People,
                            title = "Aucun client trouvé",
                            description = "Ajoutez un client particulier ou entreprise avec son numéro FCFA/Mobile Money.",
                            actionLabel = if (state.can(AppPermission.MANAGE_CUSTOMERS)) "Ajouter un client" else null,
                            onAction = { showCreateDialog = true }
                        )
                    }
                } else {
                    items(customers, key = { it.id }) { customer ->
                        ElevatedCard(
                            onClick = { selectedDetail = customer },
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
                                            text = customer.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        StatusChip(
                                            label = if (customer.customerType == "ENTREPRISE") "Pro" else "Particulier",
                                            color = if (customer.customerType == "ENTREPRISE") TurquoiseTeal else RoyalBlue
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                                        Text(customer.phonePrimary, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (customer.quarter.isNotBlank()) {
                                        Text(
                                            text = customer.quarter,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${customer.loyaltyPoints} pts",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TurquoiseTeal
                                    )
                                    if (customer.balanceDueXof > 0L) {
                                        Text(
                                            text = "Solde : ${customer.balanceDueXof.formatXof()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ErrorRed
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

    if (showCreateDialog || showEditDialog != null) {
        CustomerEditDialog(
            initial = showEditDialog,
            existingPhones = state.core.customers.map { it.phonePrimary.filter(Char::isDigit) },
            onDismiss = {
                showCreateDialog = false
                showEditDialog = null
            },
            onSave = { name, phone1, phone2, address, quarter, email, type, prefs, sms, wa ->
                viewModel.saveCustomer(
                    existingId = showEditDialog?.id,
                    name = name,
                    phonePrimary = phone1,
                    phoneSecondary = phone2,
                    address = address,
                    quarter = quarter,
                    email = email,
                    customerType = type,
                    preferences = prefs,
                    consentSms = sms,
                    consentWhatsapp = wa,
                    archived = showEditDialog?.archived ?: false
                )
                showCreateDialog = false
                showEditDialog = null
            }
        )
    }

    selectedDetail?.let { customer ->
        val customerOrders = state.workflow.orders.filter { it.customerId == customer.id }
        val customerPayments = state.finance.payments.filter { it.customerId == customer.id }
        AlertDialog(
            onDismissRequest = { selectedDetail = null },
            title = { Text(customer.name) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Tél. principal : ${customer.phonePrimary}")
                    if (customer.phoneSecondary.isNotBlank()) Text("Tél. secondaire : ${customer.phoneSecondary}")
                    if (customer.quarter.isNotBlank() || customer.address.isNotBlank()) {
                        Text("Adresse : ${customer.quarter} ${customer.address}".trim())
                    }
                    if (customer.email.isNotBlank()) Text("Email : ${customer.email}")
                    Text("Type : ${customer.customerType}")
                    if (customer.preferences.isNotBlank()) Text("Préférences : ${customer.preferences}")
                    Text("Consentement : SMS=${if (customer.consentSms) "Oui" else "Non"} | WhatsApp=${if (customer.consentWhatsapp) "Oui" else "Non"}")
                    Text("Fidélité : ${customer.loyaltyPoints} pts • Réclamations : ${customer.claimsCount}")
                    Text("Solde dû : ${customer.balanceDueXof.formatXof()}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Historique : ${customerOrders.size} commande(s), ${customerPayments.size} paiement(s)", style = MaterialTheme.typography.titleSmall)
                    customerOrders.take(5).forEach { ord ->
                        Text("• ${ord.number} : ${ord.totalXof.formatXof()} (${ord.status})", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.can(AppPermission.MANAGE_CUSTOMERS)) {
                        OutlinedButton(onClick = {
                            val target = customer
                            selectedDetail = null
                            showEditDialog = target
                        }) {
                            Text("Modifier")
                        }
                    }
                    if (state.can(AppPermission.MANAGE_TENANT_SETTINGS)) {
                        TextButton(onClick = {
                            viewModel.saveCustomer(
                                existingId = customer.id,
                                name = customer.name,
                                phonePrimary = customer.phonePrimary,
                                phoneSecondary = customer.phoneSecondary,
                                address = customer.address,
                                quarter = customer.quarter,
                                email = customer.email,
                                customerType = customer.customerType,
                                preferences = customer.preferences,
                                consentSms = customer.consentSms,
                                consentWhatsapp = customer.consentWhatsapp,
                                archived = !customer.archived
                            )
                            selectedDetail = null
                        }) {
                            Icon(Icons.Filled.Archive, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (customer.archived) "Restaurer" else "Archiver")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDetail = null }) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun CustomerEditDialog(
    initial: Customer?,
    existingPhones: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, Boolean, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone1 by remember { mutableStateOf(initial?.phonePrimary ?: "") }
    var phone2 by remember { mutableStateOf(initial?.phoneSecondary ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var quarter by remember { mutableStateOf(initial?.quarter ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var customerType by remember { mutableStateOf(initial?.customerType ?: "PARTICULIER") }
    var prefs by remember { mutableStateOf(initial?.preferences ?: "") }
    var sms by remember { mutableStateOf(initial?.consentSms ?: true) }
    var wa by remember { mutableStateOf(initial?.consentWhatsapp ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cleanDigits = phone1.filter(Char::isDigit)
    val potentialDuplicate = initial == null && cleanDigits.length >= 6 && existingPhones.contains(cleanDigits)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nouveau client" else "Modifier client") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("PARTICULIER" to "Particulier", "ENTREPRISE" to "Entreprise").forEachIndexed { idx, (code, label) ->
                        SegmentedButton(
                            selected = customerType == code,
                            onClick = { customerType = code },
                            shape = SegmentedButtonDefaults.itemShape(idx, 2)
                        ) { Text(label) }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom et prénoms *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("customer_name_input")
                )
                OutlinedTextField(
                    value = phone1,
                    onValueChange = { phone1 = it },
                    label = { Text("Téléphone principal *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("customer_phone_input")
                )
                if (potentialDuplicate) {
                    Text(
                        "Attention : ce numéro existe déjà dans les fiches clients.",
                        color = WarningAmber,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedTextField(
                    value = phone2,
                    onValueChange = { phone2 = it },
                    label = { Text("Téléphone secondaire") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quarter,
                    onValueChange = { quarter = it },
                    label = { Text("Quartier / Commune") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Adresse précise") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (facultatif)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prefs,
                    onValueChange = { prefs = it },
                    label = { Text("Préférences (cintre, plié, parfum...)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sms, onCheckedChange = { sms = it })
                    Text("SMS", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.width(12.dp))
                    Checkbox(checked = wa, onCheckedChange = { wa = it })
                    Text("WhatsApp", style = MaterialTheme.typography.bodySmall)
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().length < 2 || phone1.trim().length < 4) {
                        errorMsg = "Nom et téléphone valide (4+ caractères) requis."
                    } else {
                        onSave(name, phone1, phone2, address, quarter, email, customerType, prefs, sms, wa)
                    }
                },
                modifier = Modifier.testTag("customer_save_button")
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
