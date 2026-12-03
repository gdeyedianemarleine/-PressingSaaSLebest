package com.example.feature.company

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
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.Agency
import com.example.core.model.FeatureModule
import com.example.core.model.Garment
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.addAgency
import com.example.ui.createTenantOnboarding
import com.example.ui.switchActiveAgency
import com.example.ui.transferGarmentInterAgency
import com.example.ui.updateAgencyDetails
import com.example.ui.updateTenantConfig
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

@Composable
fun Group02CompanyAgenciesRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E015 -> CreatePressingCompanyScreen(viewModel, navigator)
        ScreenId.E016 -> CompanyIdentityScreen(state, viewModel)
        ScreenId.E017 -> AgenciesListScreen(state, viewModel, navigator)
        ScreenId.E018 -> AgencyDetailScreen(entityId, state, viewModel)
        ScreenId.E019 -> AgencyHoursHolidaysScreen(state, viewModel)
        ScreenId.E020 -> CommercialParametersScreen(state, viewModel)
        ScreenId.E021 -> InterAgencyTransferScreen(state, viewModel)
        ScreenId.E022 -> SubscriptionPlanScreen(state)
        ScreenId.E023 -> ActiveModulesScreen(state, viewModel)
        ScreenId.E024 -> CompanyExportArchiveScreen(state, viewModel)
        else -> CompanyIdentityScreen(state, viewModel)
    }
}

@Composable
private fun CreatePressingCompanyScreen(viewModel: PressingViewModel, navigator: AppNavigator) {
    var companyName by remember { mutableStateOf("") }
    var agencyName by remember { mutableStateOf("Agence Principale") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var receiptPrefix by remember { mutableStateOf("PP-") }
    var delayHours by remember { mutableStateOf("48") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Nouveau pressing SaaS", "Créer un nouvel espace pressing indépendant")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PressingTextField(
                    value = companyName,
                    onValueChange = { companyName = it; errorText = null },
                    label = "Nom du pressing *",
                    errorText = errorText,
                    modifier = Modifier.testTag("create_company_name_input")
                )
                PressingTextField(
                    value = agencyName,
                    onValueChange = { agencyName = it },
                    label = "Nom de l'agence initiale *",
                    modifier = Modifier.testTag("create_company_agency_input")
                )
                PressingTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Adresse / Ville"
                )
                PressingTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Téléphone",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(
                        value = receiptPrefix,
                        onValueChange = { receiptPrefix = it },
                        label = "Préfixe reçu",
                        modifier = Modifier.weight(1f)
                    )
                    PressingTextField(
                        value = delayHours,
                        onValueChange = { delayHours = it.filter(Char::isDigit) },
                        label = "Délai (h)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        if (companyName.trim().length < 2) {
                            errorText = "Veuillez saisir le nom du pressing"
                        } else {
                            viewModel.createTenantOnboarding(
                                companyName = companyName.trim(),
                                agencyName = agencyName.trim().ifBlank { "Agence Principale" },
                                address = address.trim(),
                                phone = phone.trim(),
                                taxRatePercent = 0.0,
                                receiptPrefix = receiptPrefix.trim().ifBlank { "PP-" },
                                defaultDelayHours = delayHours.toLongOrNull() ?: 48L,
                                confirmCatalogImmediately = true
                            )
                            navigator.back()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("create_company_submit_button")
                ) {
                    Icon(Icons.Filled.AddBusiness, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Créer l'espace pressing")
                }
            }
        }
    }
}

@Composable
private fun CompanyIdentityScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val tenant = state.core.tenant ?: return
    var name by remember(tenant.id) { mutableStateOf(tenant.name) }
    var address by remember(tenant.id) { mutableStateOf(tenant.address) }
    var phone by remember(tenant.id) { mutableStateOf(tenant.phone) }
    var err by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Identité commerciale", "Informations affichées sur les reçus, factures et le portail client")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PressingTextField(name, { name = it }, "Raison sociale / Enseigne *", errorText = err)
                PressingTextField(address, { address = it }, "Adresse / Commune")
                PressingTextField(phone, { phone = it }, "Téléphone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Text("Devise : ${tenant.currency} • Fuseau : ${tenant.timezone}", style = MaterialTheme.typography.bodySmall)
                StatusChip(
                    label = if (tenant.canOperate()) "Entreprise active (${tenant.subscriptionPlan})" else "Statut : ${tenant.status}",
                    color = if (tenant.canOperate()) SuccessGreen else WarningAmber
                )
                Button(
                    onClick = {
                        if (name.trim().length < 2) {
                            err = "Nom commercial requis"
                        } else {
                            err = null
                            viewModel.updateTenantConfig(
                                name, address, phone, tenant.taxRatePercent, tenant.receiptPrefix,
                                tenant.defaultDelayHours, tenant.catalogConfirmed, tenant.photoRetentionDays, tenant.enabledModules
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) { Text("Enregistrer l'identité") }
            }
        }
        if (state.tenantLinks.size > 1) {
            SectionHeader("Mes entreprises rattachées (${state.tenantLinks.size})", "Bascule multi-entreprises isolée")
            state.tenantLinks.forEach { link ->
                val isCurrent = link.tenantId == state.activeTenantId
                ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(link.tenantName.ifBlank { link.tenantId }, fontWeight = FontWeight.Bold)
                            Text("Rôle : ${UserRole.fromRaw(link.roleId).labelFr}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (isCurrent) {
                            StatusChip("Active", TurquoiseTealAccessible, icon = Icons.Filled.CheckCircle)
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.switchActiveTenant(link.tenantId) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) { Text("Ouvrir") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgenciesListScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                "Liste des agences",
                "Agences de ${state.core.tenant?.name ?: "votre entreprise"} (${state.accessibleAgencies.size} accessible(s))"
            )
        }
        items(state.accessibleAgencies, key = { it.id }) { ag ->
            val isActive = ag.id == state.activeAgencyId
            ElevatedCard(
                onClick = { navigator.openScreen(ScreenId.E018, entityId = ag.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(ag.name, fontWeight = FontWeight.Bold)
                        Text("${ag.address} • ${ag.openingHours}", style = MaterialTheme.typography.bodySmall)
                        StatusChip(
                            label = if (ag.active) "Ouverte" else "Désactivée",
                            color = if (ag.active) SuccessGreen else ErrorRedAccessible,
                            icon = Icons.Filled.Business
                        )
                    }
                    if (isActive) {
                        StatusChip("Active", TurquoiseTealAccessible, icon = Icons.Filled.CheckCircle)
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.switchActiveAgency(ag.id) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Basculer") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ajouter une agence", fontWeight = FontWeight.Bold)
                    PressingTextField(name, { name = it }, "Nom de l'agence *")
                    PressingTextField(address, { address = it }, "Adresse")
                    PressingTextField(phone, { phone = it }, "Téléphone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    PressingTextField(hours, { hours = it }, "Horaires d'ouverture")
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                viewModel.addAgency(name, address, phone, hours)
                                name = ""; address = ""; phone = ""; hours = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.AddBusiness, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Créer l'agence")
                    }
                }
            }
        }
    }
}

@Composable
private fun AgencyDetailScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val agency = state.accessibleAgencies.firstOrNull { it.id == entityId } ?: state.activeAgency
    if (agency == null) {
        EmptyStateView(Icons.Filled.Business, "Aucune agence", "Créez une agence depuis la liste.")
        return
    }
    var name by remember(agency.id) { mutableStateOf(agency.name) }
    var address by remember(agency.id) { mutableStateOf(agency.address) }
    var phone by remember(agency.id) { mutableStateOf(agency.phone) }
    var hours by remember(agency.id) { mutableStateOf(agency.openingHours) }
    var active by remember(agency.id) { mutableStateOf(agency.active) }
    var confirmDeactivate by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Fiche agence", agency.name)
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PressingTextField(name, { name = it }, "Nom de l'agence *")
                PressingTextField(address, { address = it }, "Adresse")
                PressingTextField(phone, { phone = it }, "Téléphone")
                PressingTextField(hours, { hours = it }, "Horaires d'ouverture")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Agence active")
                    Switch(checked = active, onCheckedChange = { next ->
                        if (!next) confirmDeactivate = true else active = true
                    })
                }
                Button(
                    onClick = { viewModel.updateAgencyDetails(agency, name, address, phone, hours, active) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) { Text("Enregistrer la fiche agence") }
            }
        }
    }
    if (confirmDeactivate) {
        ConfirmIrreversibleDialog(
            title = "Désactiver l'agence ?",
            message = "L'agence ${agency.name} ne sera plus sélectionnable pour les nouvelles commandes.",
            confirmLabel = "Désactiver",
            onConfirm = { active = false; confirmDeactivate = false },
            onDismiss = { confirmDeactivate = false }
        )
    }
}

@Composable
private fun AgencyHoursHolidaysScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val ag = state.activeAgency ?: return
    var hours by remember(ag.id) { mutableStateOf(ag.openingHours) }
    var holidayNote by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Horaires & jours fériés", ag.name)
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = RoyalBlue)
                PressingTextField(hours, { hours = it }, "Plage horaire standard")
                PressingTextField(holidayNote, { holidayNote = it }, "Calendrier jours fériés / fermeture", singleLine = false)
                Button(
                    onClick = { viewModel.updateAgencyDetails(ag, ag.name, ag.address, ag.phone, hours, ag.active) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) { Text("Mettre à jour les horaires") }
            }
        }
    }
}

@Composable
private fun CommercialParametersScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val tenant = state.core.tenant ?: return
    var prefix by remember(tenant.id) { mutableStateOf(tenant.receiptPrefix) }
    var tax by remember(tenant.id) { mutableStateOf(tenant.taxRatePercent.toString()) }
    var delay by remember(tenant.id) { mutableStateOf(tenant.defaultDelayHours.toString()) }
    var retention by remember(tenant.id) { mutableStateOf(tenant.photoRetentionDays.toString()) }
    var confirmed by remember(tenant.id) { mutableStateOf(tenant.catalogConfirmed) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Paramètres commerciaux", "Numérotation, TVA, délais et rétention photos")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PressingTextField(prefix, { prefix = it }, "Préfixe des reçus")
                PressingTextField(tax, { tax = it }, "TVA par défaut (%)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                PressingTextField(delay, { delay = it }, "Délai standard (heures)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(retention, { retention = it }, "Rétention photos (jours)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
                    Text("Tarifs catalogue confirmés et actifs")
                }
                Button(
                    onClick = {
                        viewModel.updateTenantConfig(
                            tenant.name, tenant.address, tenant.phone,
                            tax.toDoubleOrNull() ?: tenant.taxRatePercent,
                            prefix, delay.toLongOrNull() ?: tenant.defaultDelayHours,
                            confirmed, retention.toLongOrNull() ?: tenant.photoRetentionDays, tenant.enabledModules
                        )
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) { Text("Enregistrer les paramètres") }
            }
        }
    }
}

@Composable
private fun InterAgencyTransferScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val activeGarments = state.workflow.garments.filter { it.stage != "REMISE" }
    var selectedGarment by remember { mutableStateOf<Garment?>(activeGarments.firstOrNull()) }
    var targetAgency by remember { mutableStateOf<Agency?>(state.core.agencies.firstOrNull { it.id != state.activeAgencyId } ?: state.activeAgency) }
    var reason by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Transfert inter-agences", "Tracer l'envoi de pièces vers une autre agence")
        if (activeGarments.isEmpty()) {
            EmptyStateView(Icons.Filled.SwapHoriz, "Aucune pièce en cours", "Créez une commande pour transférer une pièce.")
        } else {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pièce à transférer :", fontWeight = FontWeight.Bold)
                    activeGarments.take(6).forEach { g ->
                        FilterChip(
                            selected = selectedGarment?.id == g.id,
                            onClick = { selectedGarment = g },
                            label = { Text("${g.code} • ${g.articleName}") }
                        )
                    }
                    Text("Agence destinataire :", fontWeight = FontWeight.Bold)
                    state.core.agencies.forEach { ag ->
                        FilterChip(
                            selected = targetAgency?.id == ag.id,
                            onClick = { targetAgency = ag },
                            label = { Text(ag.name) }
                        )
                    }
                    PressingTextField(reason, { reason = it }, "Motif du transfert")
                    Button(
                        onClick = {
                            val g = selectedGarment; val ag = targetAgency
                            if (g != null && ag != null) viewModel.transferGarmentInterAgency(g, ag.name, reason)
                        },
                        enabled = selectedGarment != null && targetAgency != null,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Valider le transfert inter-agences") }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionPlanScreen(state: PressingAppUiState) {
    val tenant = state.core.tenant ?: return
    val plans = state.saasAdmin.plans.ifEmpty { SaasPlanDefaults.defaultPlans() }
    val planLabel = SaasPlanDefaults.labelForPlanCode(tenant.subscriptionPlan, plans)
    val planPrice = SaasPlanDefaults.priceForPlanCode(tenant.subscriptionPlan, plans)
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Abonnement entreprise", "Statut et tarif mensuel de votre formule")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = RoyalBlue)
                    Text(
                        "$planLabel — ${planPrice.formatXof()} / mois",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusChip(tenant.status, if (tenant.status == "ACTIVE") SuccessGreen else WarningAmber)
                Text("Agences : ${state.core.agencies.size} • Collaborateurs : ${state.core.memberships.size}")
                Text("Fonctionnalités actives : ${tenant.enabledModules.size}")
            }
        }
    }
}

@Composable
private fun ActiveModulesScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val tenant = state.core.tenant ?: return
    var enabled by remember(tenant.id) { mutableStateOf(tenant.enabledModules.toSet()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SectionHeader("Modules actifs", "Activer ou masquer les espaces de gestion") }
        items(FeatureModule.entries, key = { it.code }) { mod ->
            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(mod.titleFr, fontWeight = FontWeight.SemiBold)
                    }
                    Switch(
                        checked = mod.code in enabled,
                        onCheckedChange = { c ->
                            enabled = if (c) enabled + mod.code else enabled - mod.code
                        }
                    )
                }
            }
        }
        item {
            Button(
                onClick = {
                    viewModel.updateTenantConfig(
                        tenant.name, tenant.address, tenant.phone, tenant.taxRatePercent, tenant.receiptPrefix,
                        tenant.defaultDelayHours, tenant.catalogConfirmed, tenant.photoRetentionDays, enabled.toList()
                    )
                },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) { Text("Enregistrer les modules actifs") }
        }
    }
}

@Composable
private fun CompanyExportArchiveScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    var showArchiveConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Export & archivage entreprise", "Sauvegarde globale CSV")
        Button(
            onClick = {
                val csv = buildString {
                    appendLine("Numero;Client;Statut;Total_XOF;Paye_XOF;Reste_XOF")
                    state.workflow.orders.forEach { o ->
                        appendLine("${o.number};${o.customerName};${o.status};${o.totalXof};${o.paidXof};${o.balanceXof}")
                    }
                }
                ThermalPrinterEngine.exportCsvFile(context, "export_entreprise_${state.activeTenantId}.csv", csv)
                    .onSuccess { file ->
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, file, "text/csv", "Export Entreprise"))
                        viewModel.showFeedback("Export CSV généré (${state.workflow.orders.size} commandes)")
                    }
            },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Filled.Archive, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Exporter les commandes en CSV")
        }
        OutlinedButton(
            onClick = { showArchiveConfirm = true },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("archive_company_btn")
        ) { Text("Demander l'archivage de l'entreprise", color = ErrorRedAccessible) }
    }
    if (showArchiveConfirm) {
        ConfirmIrreversibleDialog(
            title = "Archiver cet espace pressing ?",
            message = "L'archivage verrouille les écritures comptables et l'accès opérationnel. Exportez d'abord vos données CSV.",
            confirmLabel = "Confirmer l'archivage",
            onConfirm = {
                showArchiveConfirm = false
                viewModel.showFeedback("Demande d'archivage enregistrée — contactez l'administrateur pour validation finale.")
            },
            onDismiss = { showArchiveConfirm = false }
        )
    }
}
