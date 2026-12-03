package com.example.feature.more

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.Membership
import com.example.core.model.OrderStatus
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.printer.ThermalPrinterEngine
import com.example.core.security.RbacGuard
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.addAgency
import com.example.ui.saveMembership
import com.example.ui.sendNotification
import com.example.ui.setBiometricLockPref
import com.example.ui.switchActiveAgency
import com.example.ui.updateTenantConfig
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun NotificationsPortalScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var tab by remember { mutableIntStateOf(0) }
    var channel by remember { mutableStateOf("IN_APP") }
    var category by remember { mutableStateOf("PRETE") }
    var selectedCustomer by remember { mutableStateOf(state.core.customers.firstOrNull()) }
    var message by remember { mutableStateOf("") }
    var trackOrderNumber by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    var supportMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Notifications") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Portail Client") })
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (tab == 0) {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Envoyer / Journaliser une notification", fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("IN_APP", "SMS", "WHATSAPP", "PORTAIL").forEach { ch ->
                                        FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(ch) })
                                    }
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("DEPOT", "PRETE", "RAPPEL_RETRAIT", "RAPPEL_SOLDE", "RETARD", "COLLECTE").forEach { cat ->
                                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                                    }
                                }
                                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    enabled = message.trim().isNotBlank(),
                                    onClick = {
                                        viewModel.sendNotification(
                                            customerId = selectedCustomer?.id ?: "",
                                            customerName = selectedCustomer?.name ?: "Client",
                                            channel = channel,
                                            category = category,
                                            message = message
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Enregistrer l'envoi")
                                }
                            }
                        }
                    }

                    items(state.ops.notifications, key = { it.id }) { notif ->
                        Card(shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${notif.channel} • ${notif.category}", fontWeight = FontWeight.Bold)
                                    StatusChip(notif.status, SuccessGreen)
                                }
                                if (notif.customerName.isNotBlank()) Text("Client : ${notif.customerName}", style = MaterialTheme.typography.bodySmall)
                                Text(notif.message, style = MaterialTheme.typography.bodySmall)
                                if (notif.rating > 0L) Text("Note client : ${notif.rating}/5", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                } else {
                    item {
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Espace Client : Suivi commande & Avis", fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = trackOrderNumber,
                                    onValueChange = { trackOrderNumber = it },
                                    label = { Text("N° de commande") },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val found = state.workflow.orders.firstOrNull {
                                    it.number.equals(trackOrderNumber.trim(), ignoreCase = true)
                                }
                                if (trackOrderNumber.isNotBlank()) {
                                    if (found == null) {
                                        Text("Aucune commande trouvée pour ce numéro.", color = WarningAmber)
                                    } else {
                                        Text("Statut : ${OrderStatus.fromRaw(found.status).labelFr}", fontWeight = FontWeight.Bold, color = RoyalBlue)
                                        Text("Client : ${found.customerName} • Total : ${found.totalXof.formatXof()} • Reste : ${found.balanceXof.formatXof()}")
                                    }
                                }
                                Text("Avis & Ticket d'assistance :", fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    (1..5).forEach { star ->
                                        FilterChip(
                                            selected = rating == star,
                                            onClick = { rating = star },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Filled.Star, contentDescription = null)
                                                    Text("$star")
                                                }
                                            }
                                        )
                                    }
                                }
                                OutlinedTextField(value = supportMsg, onValueChange = { supportMsg = it }, label = { Text("Commentaire ou demande de collecte") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    enabled = supportMsg.isNotBlank(),
                                    onClick = {
                                        viewModel.sendNotification(
                                            customerId = "",
                                            customerName = "Portail Client",
                                            channel = "PORTAIL",
                                            category = "AVIS",
                                            message = supportMsg,
                                            rating = rating.toLong()
                                        )
                                        supportMsg = ""
                                    }
                                ) { Text("Envoyer avis / ticket") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompanySettingsScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    val tenant = state.core.tenant
    var name by remember(tenant) { mutableStateOf(tenant?.name ?: "") }
    var address by remember(tenant) { mutableStateOf(tenant?.address ?: "") }
    var phone by remember(tenant) { mutableStateOf(tenant?.phone ?: "") }
    var tax by remember(tenant) { mutableStateOf((tenant?.taxRatePercent ?: 0.0).toString()) }
    var prefix by remember(tenant) { mutableStateOf(tenant?.receiptPrefix ?: "PP-") }
    var delay by remember(tenant) { mutableStateOf((tenant?.defaultDelayHours ?: 48L).toString()) }
    var retention by remember(tenant) { mutableStateOf((tenant?.photoRetentionDays ?: 365L).toString()) }
    var showNewAgency by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Paramètres entreprise")
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom commercial") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adresse") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = prefix, onValueChange = { prefix = it }, label = { Text("Préfixe reçus") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = tax, onValueChange = { tax = it }, label = { Text("TVA (%)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = delay, onValueChange = { delay = it.filter(Char::isDigit) }, label = { Text("Délai (h)") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = retention, onValueChange = { retention = it.filter(Char::isDigit) }, label = { Text("Rétention photos (jours)") }, modifier = Modifier.fillMaxWidth())
                        if (state.can(AppPermission.MANAGE_TENANT_SETTINGS)) {
                            Button(onClick = {
                                viewModel.updateTenantConfig(
                                    name = name,
                                    address = address,
                                    phone = phone,
                                    taxRatePercent = tax.toDoubleOrNull() ?: 0.0,
                                    receiptPrefix = prefix,
                                    defaultDelayHours = delay.toLongOrNull() ?: 48L,
                                    catalogConfirmed = tenant?.catalogConfirmed ?: true,
                                    photoRetentionDays = retention.toLongOrNull() ?: 365L,
                                    enabledModules = tenant?.enabledModules ?: FeatureModule.entries.map { it.code }
                                )
                            }, modifier = Modifier.fillMaxWidth()) { Text("Enregistrer paramètres") }
                        }
                    }
                }
            }

            if (state.tenantLinks.size > 1) {
                item {
                    SectionHeader(title = "Mes entreprises (${state.tenantLinks.size})")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.tenantLinks.forEach { link ->
                            FilterChip(
                                selected = link.tenantId == state.activeTenantId,
                                onClick = { viewModel.switchActiveTenant(link.tenantId) },
                                label = { Text("${link.tenantName} (${UserRole.fromRaw(link.roleId).labelFr})") }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Agences accessibles (${state.accessibleAgencies.size}/${state.core.agencies.size})",
                    actionText = if (state.can(AppPermission.MANAGE_AGENCIES)) "+ Ajouter" else null,
                    onAction = { showNewAgency = true }
                )
            }

            items(state.accessibleAgencies, key = { it.id }) { ag ->
                ElevatedCard(onClick = { viewModel.switchActiveAgency(ag.id) }, shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ag.name, fontWeight = FontWeight.Bold)
                            Text("${ag.address} • ${ag.openingHours}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (ag.id == state.activeAgencyId) {
                            StatusChip("Active", SuccessGreen)
                        }
                    }
                }
            }
        }
    }

    if (showNewAgency) {
        var agName by remember { mutableStateOf("") }
        var agAddr by remember { mutableStateOf("") }
        var agPhone by remember { mutableStateOf("") }
        var hours by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewAgency = false },
            title = { Text("Nouvelle agence") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = agName, onValueChange = { agName = it }, label = { Text("Nom agence *") }, singleLine = true)
                    OutlinedTextField(value = agAddr, onValueChange = { agAddr = it }, label = { Text("Adresse") }, singleLine = true)
                    OutlinedTextField(value = agPhone, onValueChange = { agPhone = it }, label = { Text("Téléphone") }, singleLine = true)
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Horaires") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(enabled = agName.trim().isNotBlank(), onClick = {
                    viewModel.addAgency(agName, agAddr, agPhone, hours)
                    showNewAgency = false
                }) { Text("Créer") }
            },
            dismissButton = { TextButton(onClick = { showNewAgency = false }) { Text("Annuler") } }
        )
    }
}

@Composable
fun SecurityAdminScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMembership by remember { mutableStateOf<Membership?>(null) }
    val canManageRbac = state.can(AppPermission.MANAGE_STAFF_RBAC)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader(title = "Sécurité & contrôle d'accès")
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Verrouillage PIN / Biométrie local", fontWeight = FontWeight.Bold)
                                Text("Protège le poste lors d'un changement d'opérateur", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = state.profile?.biometricLockEnabled == true,
                                onCheckedChange = { viewModel.setBiometricLockPref(it) }
                            )
                        }
                        Text(
                            text = "Authentification sécurisée active. Votre rôle actuel : ${state.currentRole.labelFr}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Membres & rôles (${state.core.memberships.size})",
                    subtitle = if (canManageRbac) "Appuyez sur un membre pour modifier son rôle ou ses agences" else null,
                    actionText = if (canManageRbac) "+ Ajouter" else null,
                    onAction = {
                        editingMembership = null
                        showMemberDialog = true
                    }
                )
            }

            items(state.core.memberships, key = { it.uid }) { mem ->
                val resolvedRole = mem.resolvedRole()
                val agencyNames = if (resolvedRole.isEnterpriseWide || mem.agencyIds.isEmpty()) {
                    "Toutes agences"
                } else {
                    mem.agencyIds.mapNotNull { id -> state.core.agencies.firstOrNull { it.id == id }?.name ?: id }
                        .joinToString(", ")
                }
                ElevatedCard(
                    onClick = {
                        if (canManageRbac) {
                            editingMembership = mem
                            showMemberDialog = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mem.displayName, fontWeight = FontWeight.Bold)
                            Text("${resolvedRole.labelFr} • ${mem.email.ifBlank { "Compte associé" }}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Périmètre : $agencyNames",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(
                            if (mem.active) "Actif" else "Révoqué",
                            if (mem.active) SuccessGreen else ErrorRed
                        )
                    }
                }
            }

        }
    }

    if (showMemberDialog) {
        val editing = editingMembership
        var uidInput by remember(editing) { mutableStateOf(editing?.uid ?: "") }
        var nameInput by remember(editing) { mutableStateOf(editing?.displayName ?: "") }
        var emailInput by remember(editing) { mutableStateOf(editing?.email ?: "") }
        var role by remember(editing) { mutableStateOf(editing?.resolvedRole() ?: UserRole.RECEPTIONIST) }
        var selectedAgencyIds by remember(editing) {
            mutableStateOf(
                editing?.agencyIds?.takeIf { it.isNotEmpty() }?.toSet()
                    ?: setOfNotNull(state.activeAgencyId.takeIf { it.isNotBlank() })
            )
        }
        var active by remember(editing) { mutableStateOf(editing?.active ?: true) }

        AlertDialog(
            onDismissRequest = { showMemberDialog = false },
            title = { Text(if (editing == null) "Attribuer un accès" else "Modifier accès collaborateur") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uidInput,
                        onValueChange = { if (editing == null) uidInput = it },
                        enabled = editing == null,
                        label = { Text("Identifiant du collaborateur *") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nom complet *") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email") },
                        singleLine = true
                    )
                    Text("Rôle :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserRole.entries.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.labelFr) })
                        }
                    }
                    Text(
                        text = "Remise maximale autorisée : ${RbacGuard.maxDiscountPercent(role)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.core.agencies.isNotEmpty()) {
                        Text("Agences autorisées :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        state.core.agencies.forEach { ag ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = ag.id in selectedAgencyIds,
                                    onCheckedChange = { checked ->
                                        selectedAgencyIds = if (checked) selectedAgencyIds + ag.id else selectedAgencyIds - ag.id
                                    }
                                )
                                Text(ag.name, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (editing != null && editing.uid != state.uid) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Accès actif", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = active, onCheckedChange = { active = it })
                        }
                    }
                }
            },
            confirmButton = {
                Button(enabled = uidInput.trim().length >= 4 && nameInput.trim().isNotBlank(), onClick = {
                    val finalAgencies = selectedAgencyIds.toList().ifEmpty {
                        listOfNotNull(state.activeAgencyId.takeIf { it.isNotBlank() })
                    }
                    viewModel.saveMembership(
                        targetUid = uidInput.trim(),
                        displayName = nameInput.trim(),
                        email = emailInput.trim(),
                        role = role,
                        agencyIds = finalAgencies,
                        active = active
                    )
                    showMemberDialog = false
                }) { Text("Enregistrer") }
            },
            dismissButton = { TextButton(onClick = { showMemberDialog = false }) { Text("Annuler") } }
        )
    }
}

@Composable
fun TechnicalAdminScreen(
    state: PressingAppUiState
) {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader(title = "Fiabilité, hors ligne & audit")
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Brouillons hors connexion : ${state.workflow.drafts.size}", fontWeight = FontWeight.SemiBold)
                        Text("Opérations de synchronisation : ${state.workflow.syncOps.size}", style = MaterialTheme.typography.bodySmall)
                        Text("Photos en attente d'envoi : ${state.workflow.localPhotos.size}", style = MaterialTheme.typography.bodySmall)
                        Text("Événements d'audit : ${state.ops.auditEvents.size}", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = {
                            val csv = buildString {
                                appendLine("Action;Entite;IdEntite;Resume;Date")
                                state.ops.auditEvents.forEach { ev ->
                                    appendLine("${ev.action};${ev.entityType};${ev.entityId};${ev.summary};${ev.createdAt.toAbidjanFormatted()}")
                                }
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "export_audit_pressing_pro.csv", csv)
                                .onSuccess { f ->
                                    context.startActivity(ThermalPrinterEngine.shareFileIntent(context, f, "text/csv", "Export Audit & Données"))
                                }
                        }) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Exporter journal & données (CSV)")
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Journal d'audit (${state.ops.auditEvents.size})")
            }

            items(state.ops.auditEvents, key = { it.id }) { ev ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("${ev.action} • ${ev.entityType}", fontWeight = FontWeight.Bold)
                        Text(ev.summary, style = MaterialTheme.typography.bodySmall)
                        Text(ev.createdAt.toAbidjanFormatted(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
