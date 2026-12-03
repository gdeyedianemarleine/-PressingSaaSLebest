package com.example.feature.admin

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.design.isNetworkOffline
import com.example.core.model.FeatureModule
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.formatXof
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.addCustomFeatureToPlan
import com.example.ui.applySaasPlanFeaturesToTenants
import com.example.ui.deleteDraftAfterSync
import com.example.ui.markLocalPhotoSynced
import com.example.ui.removeCustomFeatureFromPlan
import com.example.ui.resolveSyncOperation
import com.example.ui.saveLanguageCode
import com.example.ui.saveReducedMotionOverride
import com.example.ui.saveSaasPlan
import com.example.ui.sendNotification
import com.example.core.model.UserRole
import com.example.ui.setDarkModePref
import com.example.ui.switchActiveAgency
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.toggleSaasPlanFeature
import com.example.ui.updateTenantConfig
import com.example.ui.updateTenantSaasSubscription

@Composable
fun Group17AdminRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E158 -> SaasTenantsScreen(state, viewModel, navigator)
        ScreenId.E159 -> SaasTenantDetailScreen(state, viewModel)
        ScreenId.E160 -> SuperAdminSaasDashboardScreen(
            state = state,
            onTogglePlanFeature = { plan, featureKey, enabled ->
                viewModel.toggleSaasPlanFeature(plan, featureKey, enabled)
            },
            onAddCustomFeature = { plan, label, enableNow ->
                viewModel.addCustomFeatureToPlan(plan, label, enableNow)
            },
            onRemoveCustomFeature = { plan, label ->
                viewModel.removeCustomFeatureFromPlan(plan, label)
            },
            onSavePlan = { plan -> viewModel.saveSaasPlan(plan) },
            onApplyPlanToTenants = { plan -> viewModel.applySaasPlanFeaturesToTenants(plan) },
            onUpdateTenantSubscription = { tenantId, planCode, status, modules ->
                viewModel.updateTenantSaasSubscription(tenantId, planCode, status, modules)
            },
            onSwitchTenant = { tenantId -> viewModel.switchActiveTenant(tenantId) },
            onOpenScreen = { target -> navigator.openScreen(target) }
        )
        ScreenId.E161 -> SaasBillingScreen(state)
        ScreenId.E162 -> TechnicalIncidentsScreen(state, navigator)
        ScreenId.E163 -> GlobalAuditScreen(state)
        ScreenId.E164 -> SyncStatusScreen(state, viewModel, navigator)
        ScreenId.E165 -> ConflictResolutionScreen(state, viewModel)
        ScreenId.E166 -> AppSettingsScreen(state, viewModel)
        ScreenId.E167 -> BackupRestoreScreen(state)
        ScreenId.E168 -> PrivacyDataScreen(state, viewModel)
        ScreenId.E169 -> HelpSupportScreen(state, viewModel)
        ScreenId.E170 -> ErrorMaintenanceScreen(navigator)
        else -> SyncStatusScreen(state, viewModel, navigator)
    }
}

@Composable
private fun SaasTenantsScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val tenant = state.core.tenant
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Entreprises", "${state.tenantLinks.size} rattachement(s)") }
        if (tenant != null) {
            item {
                ElevatedCard(onClick = { navigator.openScreen(ScreenId.E159, tenant.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tenant.name, fontWeight = FontWeight.Bold)
                            Text("Plan ${tenant.subscriptionPlan} • ${tenant.currency} • ${state.core.agencies.size} agence(s)", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusChip(tenant.status, if (tenant.canOperate()) SuccessGreen else WarningAmber)
                    }
                }
            }
        }
        val otherLinks = state.tenantLinks.filter { it.tenantId != state.activeTenantId }
        items(otherLinks, key = { it.id.ifBlank { it.tenantId } }) { link ->
            ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(link.tenantName.ifBlank { "Entreprise" }, fontWeight = FontWeight.Bold)
                        Text("Rôle : ${UserRole.fromRaw(link.roleId).labelFr}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = { viewModel.switchActiveTenant(link.tenantId) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) { Text("Ouvrir") }
                }
            }
        }
    }
}

@Composable
private fun SaasTenantDetailScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val tenant = state.core.tenant ?: return
    var showConfirm by remember { mutableStateOf(false) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Détail de l'entreprise", tenant.name)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Formule : ${tenant.subscriptionPlan} • Devise : ${tenant.currency}", fontWeight = FontWeight.SemiBold)
                    Text("Espaces activés : ${tenant.enabledModules.size}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { showConfirm = true }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                        Text("Réactiver tous les espaces")
                    }
                }
            }
        }
    }
    if (showConfirm) {
        ConfirmIrreversibleDialog(
            title = "Réactiver tous les espaces ?",
            message = "Tous les espaces de gestion seront activés pour ${tenant.name}.",
            confirmLabel = "Confirmer",
            onConfirm = {
                showConfirm = false
                viewModel.updateTenantConfig(
                    tenant.name, tenant.address, tenant.phone, tenant.taxRatePercent,
                    tenant.receiptPrefix, tenant.defaultDelayHours, tenant.catalogConfirmed,
                    tenant.photoRetentionDays, FeatureModule.entries.map { it.code }
                )
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun SaasBillingScreen(state: PressingAppUiState) {
    val plans = state.saasAdmin.plans.ifEmpty { SaasPlanDefaults.defaultPlans() }.sortedBy { it.monthlyPriceXof }
    val allTenants = state.saasAdmin.allTenants.ifEmpty { listOfNotNull(state.core.tenant) }
    val activeTenants = allTenants.filter { it.canOperate() }
    val totalMrrXof = activeTenants.sumOf { SaasPlanDefaults.priceForPlanCode(it.subscriptionPlan, plans) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Facturation SaaS & Revenus mensuels",
                subtitle = "${activeTenants.size} pressing(s) actif(s) • MRR estimé ${totalMrrXof.formatXof()} / mois"
            )
        }
        items(plans, key = { it.id.ifBlank { it.code } }) { plan ->
            val count = activeTenants.count { it.subscriptionPlan.equals(plan.code, ignoreCase = true) }
            val subtotal = count * plan.monthlyPriceXof
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${plan.name} (${plan.monthlyPriceXof.formatXof()} / mois)", fontWeight = FontWeight.Bold)
                        Text(
                            "$count pressing(s) actif(s) • ${plan.enabledFeatures.size} fonctionnalité(s)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(subtotal.formatXof(), fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                }
            }
        }
        if (state.core.tenant != null) {
            item {
                val tenant = state.core.tenant
                val label = SaasPlanDefaults.labelForPlanCode(tenant.subscriptionPlan, plans)
                val price = SaasPlanDefaults.priceForPlanCode(tenant.subscriptionPlan, plans)
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pressing courant : ${tenant.name}", fontWeight = FontWeight.Bold)
                        Text("Formule : $label (${price.formatXof()} / mois)")
                        Text("Statut compte : ${tenant.status} • Devise : XOF (FCFA)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun TechnicalIncidentsScreen(state: PressingAppUiState, navigator: AppNavigator) {
    val syncErrors = state.workflow.syncOps.filter { it.state != "SYNCED" }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Incidents de synchronisation", "${syncErrors.size} opération(s) non synchronisée(s)")
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E165) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                Text("Résoudre les conflits")
            }
        }
        items(syncErrors, key = { it.operationId }) { op ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text("${op.entityType} • ${op.state}", fontWeight = FontWeight.Bold, color = WarningAmber)
                    if (op.lastError.isNotBlank()) Text(op.lastError, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun GlobalAuditScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val events = state.ops.auditEvents.filter { query.isBlank() || it.action.contains(query, true) || it.summary.contains(query, true) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader(
                title = "Audit global",
                subtitle = "${events.size} événement(s)",
                actionText = "CSV",
                onAction = {
                    val csv = buildString {
                        appendLine("Action;Entite;Resume;Date")
                        events.forEach { appendLine("${it.action};${it.entityType};${it.summary};${it.createdAt.toAbidjanFormatted()}") }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "audit_global.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Audit"))
                    }
                }
            )
            PressingTextField(value = query, onValueChange = { query = it }, label = "Filtrer les événements")
        }
        items(events, key = { it.id }) { ev ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text("${ev.action} • ${ev.entityType}", fontWeight = FontWeight.Bold)
                    Text(ev.summary, style = MaterialTheme.typography.bodySmall)
                    Text(ev.createdAt.toAbidjanFormatted(), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun SyncStatusScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val offline = LocalContext.current.isNetworkOffline()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Synchronisation", if (offline) "Réseau hors ligne" else "Réseau disponible")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Brouillons hors ligne : ${state.workflow.drafts.size}")
                    Text("Opérations en attente : ${state.workflow.syncOps.size}")
                    Text("Photos en attente d'envoi : ${state.workflow.localPhotos.size}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E165) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Conflits") }
                        Button(
                            onClick = {
                                state.workflow.localPhotos.filter { it.uploadState != "SYNCED" }.forEach { viewModel.markLocalPhotoSynced(it.id) }
                                state.workflow.syncOps.filter { it.state == "PENDING" }.forEach { viewModel.resolveSyncOperation(it.operationId, "SYNCED") }
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Synchroniser") }
                    }
                }
            }
        }
        items(state.workflow.drafts, key = { it.id }) { d ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Brouillon ${d.customerName.ifBlank { "Client" }}", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${d.customerPhone.ifBlank { "Hors ligne" }}${if (d.express) " • Express" else ""} • Acompte ${d.paidXof} F",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { navigator.openScreen(ScreenId.E054) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Finaliser") }
                        OutlinedButton(
                            onClick = { viewModel.deleteDraftAfterSync(d.id) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Purger") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConflictResolutionScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val conflicts = state.workflow.syncOps.filter { it.state != "SYNCED" }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Résolution des conflits", "${conflicts.size} conflit(s) / échec(s)") }
        items(conflicts, key = { it.operationId }) { op ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${op.entityType} • ${op.state}", fontWeight = FontWeight.Bold, color = ErrorRedAccessible)
                    Text(op.lastError.ifBlank { "Opération en attente de validation." }, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.resolveSyncOperation(op.operationId, "ABANDONED") }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Abandonner") }
                        Button(onClick = { viewModel.resolveSyncOperation(op.operationId, "SYNCED") }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Marquer résolu") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppSettingsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Paramètres de l'application", "Langue, thème, accessibilité et agence active")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Langue", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = settings.languageCode == "fr", onClick = { viewModel.saveLanguageCode("fr") }, label = { Text("Français") })
                        FilterChip(selected = settings.languageCode == "en", onClick = { viewModel.saveLanguageCode("en") }, label = { Text("English") })
                    }
                    Text("Thème", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to "Système", "light" to "Clair", "dark" to "Sombre").forEach { (k, lbl) ->
                            FilterChip(selected = state.profile?.darkModePref == k, onClick = { viewModel.setDarkModePref(k) }, label = { Text(lbl) })
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Réduire les animations (accessibilité)")
                        Switch(checked = settings.reducedMotionOverride == true, onCheckedChange = { viewModel.saveReducedMotionOverride(if (it) true else null) })
                    }
                    Text("Agence active", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.accessibleAgencies.forEach { ag ->
                            FilterChip(selected = ag.id == state.activeAgencyId, onClick = { viewModel.switchActiveAgency(ag.id) }, label = { Text(ag.name) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupRestoreScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Sauvegardes et exports", "Export complet JSON & CSV")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Entreprise : ${state.core.tenant?.name ?: "-"} • ${state.core.agencies.size} agence(s)", fontWeight = FontWeight.Bold)
                    Text("Commandes : ${state.workflow.orders.size} • Pièces : ${state.workflow.garments.size} • Clients : ${state.core.customers.size}")
                    Text("Paiements : ${state.finance.payments.size} • Écritures SYSCOHADA : ${state.finance.journalEntries.size} • Stocks : ${state.ops.stockItems.size}", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = {
                            val json = buildString {
                                appendLine("{")
                                appendLine("  \"tenant\": \"${state.core.tenant?.name.orEmpty().replace("\"", "'")}\",")
                                appendLine("  \"agenciesCount\": ${state.core.agencies.size},")
                                appendLine("  \"customersCount\": ${state.core.customers.size},")
                                appendLine("  \"catalogCount\": ${state.core.catalogItems.size},")
                                appendLine("  \"ordersCount\": ${state.workflow.orders.size},")
                                appendLine("  \"garmentsCount\": ${state.workflow.garments.size},")
                                appendLine("  \"paymentsCount\": ${state.finance.payments.size},")
                                appendLine("  \"journalEntriesCount\": ${state.finance.journalEntries.size},")
                                appendLine("  \"orders\": [")
                                state.workflow.orders.forEachIndexed { idx, ord ->
                                    val comma = if (idx < state.workflow.orders.lastIndex) "," else ""
                                    appendLine("    {\"number\":\"${ord.number}\",\"customer\":\"${ord.customerName.replace("\"", "'")}\",\"status\":\"${ord.status}\",\"totalXof\":${ord.totalXof},\"paidXof\":${ord.paidXof}}$comma")
                                }
                                appendLine("  ]")
                                appendLine("}")
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "sauvegarde_pressing_pro.json", json).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "application/json", "Sauvegarde JSON Pressing Pro"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter snapshot complet JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            val csv = buildString {
                                appendLine("Type;Reference;Info;Statut")
                                state.workflow.orders.forEach { appendLine("ORDER;${it.number};${it.totalXof};${it.status}") }
                                state.core.customers.forEach { appendLine("CUSTOMER;${it.name};${it.phonePrimary};${it.customerType}") }
                                state.finance.payments.forEach { appendLine("PAYMENT;${it.orderNumber};${it.amountXof};${it.status}") }
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "sauvegarde_pressing_pro.csv", csv).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Sauvegarde CSV"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter sauvegarde tabulaire CSV")
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyDataScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    val tenant = state.core.tenant
    val retention = tenant?.photoRetentionDays ?: 365L
    val smsConsentCount = state.core.customers.count { it.consentSms }
    val waConsentCount = state.core.customers.count { it.consentWhatsapp }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Confidentialité et données", "Rétention des photos et consentements clients")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Rétention des photos pièces : $retention jours", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(90L, 180L, 365L, 730L).forEach { days ->
                            FilterChip(
                                selected = retention == days,
                                onClick = {
                                    if (tenant != null) {
                                        viewModel.updateTenantConfig(
                                            tenant.name, tenant.address, tenant.phone, tenant.taxRatePercent,
                                            tenant.receiptPrefix, tenant.defaultDelayHours, tenant.catalogConfirmed,
                                            days, tenant.enabledModules
                                        )
                                    }
                                },
                                label = { Text("${days}j") }
                            )
                        }
                    }
                    Text("Consentements actifs : $waConsentCount WhatsApp • $smsConsentCount SMS (sur ${state.core.customers.size} clients)", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = {
                            val csv = buildString {
                                appendLine("Client;Telephone;Consentement_SMS;Consentement_WhatsApp;Archive")
                                state.core.customers.forEach {
                                    appendLine("${it.name};${it.phonePrimary};${it.consentSms};${it.consentWhatsapp};${it.archived}")
                                }
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "registre_consentements.csv", csv).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Registre consentements"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Exporter registre des consentements CSV")
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpSupportScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var msg by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Aide et support")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("FAQ : Les commandes validées hors connexion restent en brouillon sur l'appareil jusqu'au retour du réseau. Les paiements Mobile Money nécessitent une référence vérifiée.", style = MaterialTheme.typography.bodySmall)
                    PressingTextField(value = msg, onValueChange = { msg = it }, label = "Créer un ticket support *", singleLine = false)
                    Button(
                        enabled = msg.isNotBlank(),
                        onClick = { viewModel.sendNotification("", state.profile?.displayName ?: "Équipe", "IN_APP", "TICKET_SUPPORT", msg); msg = "" },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Envoyer ticket") }
                }
            }
        }
    }
}

@Composable
private fun ErrorMaintenanceScreen(navigator: AppNavigator) {
    val offline = LocalContext.current.isNetworkOffline()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("État du service")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("État connexion : ${if (offline) "Hors connexion" else "En ligne"}", fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { navigator.back() }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Réessayer") }
                        Button(onClick = { navigator.home() }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Retour accueil") }
                    }
                }
            }
        }
    }
}
