package com.example.feature.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.KpiCard
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.FeatureModule
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.SaasSubscriptionPlan
import com.example.core.model.Tenant
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.navigation.ScreenId
import com.example.core.security.RbacGuard
import com.example.ui.PressingAppUiState
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

enum class SuperAdminSection(val labelFr: String) {
    PLANS_FEATURES("Abonnements & Fonctions"),
    ROLES_RBAC("Rôles & Droits"),
    TENANTS("Pressings SaaS"),
    OPERATIONS("Gestion complète")
}

@Composable
fun SuperAdminSaasDashboardScreen(
    state: PressingAppUiState,
    onTogglePlanFeature: (SaasSubscriptionPlan, String, Boolean) -> Unit,
    onAddCustomFeature: (SaasSubscriptionPlan, String, Boolean) -> Unit,
    onRemoveCustomFeature: (SaasSubscriptionPlan, String) -> Unit = { _, _ -> },
    onSavePlan: (SaasSubscriptionPlan) -> Unit,
    onApplyPlanToTenants: (SaasSubscriptionPlan) -> Unit,
    onUpdateTenantSubscription: (tenantId: String, planCode: String, status: String, enabledModules: List<String>) -> Unit,
    onSwitchTenant: (String) -> Unit,
    onOpenScreen: (ScreenId) -> Unit,
    onSaveRolePolicy: (RoleAccessPolicy) -> Unit = {},
    onResetRolePolicy: (UserRole) -> Unit = {},
    onPreviewRoleDashboard: (UserRole) -> Unit = {}
) {
    val plans = remember(state.saasAdmin.plans) {
        state.saasAdmin.plans.ifEmpty { SaasPlanDefaults.defaultPlans() }.sortedBy { it.monthlyPriceXof }
    }
    val allTenants = remember(state.saasAdmin.allTenants, state.core.tenant) {
        state.saasAdmin.allTenants.ifEmpty { listOfNotNull(state.core.tenant) }
    }
    val activeTenantsCount = allTenants.count { it.canOperate() }
    val estimatedMrrXof = allTenants.filter { it.canOperate() }.sumOf { tenant ->
        SaasPlanDefaults.priceForPlanCode(tenant.subscriptionPlan, plans)
    }
    val plan5000Count = allTenants.count {
        SaasPlanDefaults.priceForPlanCode(it.subscriptionPlan, plans) <= 5000L
    }
    val plan8000Count = allTenants.count {
        SaasPlanDefaults.priceForPlanCode(it.subscriptionPlan, plans) > 5000L
    }

    var activeSection by rememberSaveable { mutableStateOf(SuperAdminSection.PLANS_FEATURES) }
    var selectedPlanId by rememberSaveable { mutableStateOf(plans.firstOrNull()?.id ?: SaasPlanDefaults.PLAN_5000_ID) }
    var selectedRbacRoleName by rememberSaveable { mutableStateOf(UserRole.OWNER.name) }
    val selectedRbacRole = UserRole.fromRaw(selectedRbacRoleName).let {
        if (it == UserRole.SUPER_ADMIN) UserRole.OWNER else it
    }
    val selectedPlan = plans.firstOrNull { it.id == selectedPlanId } ?: plans.first()

    var showAddFeatureDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<SaasSubscriptionPlan?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize()
                .testTag("dash_e035"),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(MidnightNavy, RoyalBlue)))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "Console Super-Admin SaaS",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Pilotage complet Pressing Pro • ${state.profile?.email?.ifBlank { RbacGuard.DEFAULT_SUPER_ADMIN_EMAIL } ?: RbacGuard.DEFAULT_SUPER_ADMIN_EMAIL}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = TurquoiseTeal.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Text("Tous privilèges", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text("Revenu mensuel estimé (MRR)", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                                    Text(
                                        text = estimatedMrrXof.formatXof(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.testTag("superadmin_mrr_value")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onOpenScreen(ScreenId.E054) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("superadmin_counter_cta")
                                ) {
                                    Icon(Icons.Filled.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Comptoir", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { onOpenScreen(ScreenId.E046) },
                                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("superadmin_garments_cta")
                                ) {
                                    Icon(Icons.Filled.Sell, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Vêtements & Prix", color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val wide = maxWidth >= 600.dp
                    if (wide) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard(title = "Pressings", value = allTenants.size.toString(), icon = Icons.Filled.Business, modifier = Modifier.weight(1f), accentColor = RoyalBlue, subtitle = "$activeTenantsCount actif(s)")
                            KpiCard(title = "Offre 5 000 F", value = plan5000Count.toString(), icon = Icons.Filled.WorkspacePremium, modifier = Modifier.weight(1f), accentColor = TurquoiseTealAccessible, subtitle = "Essentiel / mois")
                            KpiCard(title = "Offre 8 000 F", value = plan8000Count.toString(), icon = Icons.Filled.WorkspacePremium, modifier = Modifier.weight(1f), accentColor = SuccessGreen, subtitle = "Pro Complet / mois")
                            KpiCard(title = "Articles", value = state.core.catalogItems.size.toString(), icon = Icons.Filled.Sell, modifier = Modifier.weight(1f), accentColor = WarningAmber, subtitle = "Catalogue actif")
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard(title = "Pressings", value = allTenants.size.toString(), icon = Icons.Filled.Business, modifier = Modifier.weight(1f), accentColor = RoyalBlue, subtitle = "$activeTenantsCount actif(s)")
                                KpiCard(title = "Offre 5 000 F", value = plan5000Count.toString(), icon = Icons.Filled.WorkspacePremium, modifier = Modifier.weight(1f), accentColor = TurquoiseTealAccessible, subtitle = "Essentiel")
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard(title = "Offre 8 000 F", value = plan8000Count.toString(), icon = Icons.Filled.WorkspacePremium, modifier = Modifier.weight(1f), accentColor = SuccessGreen, subtitle = "Pro Complet")
                                KpiCard(title = "Articles", value = state.core.catalogItems.size.toString(), icon = Icons.Filled.Sell, modifier = Modifier.weight(1f), accentColor = WarningAmber, subtitle = "Catalogue")
                            }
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
                    SuperAdminSection.entries.forEach { sec ->
                        FilterChip(
                            selected = activeSection == sec,
                            onClick = { activeSection = sec },
                            label = { Text(sec.labelFr) },
                            modifier = Modifier.testTag("superadmin_tab_${sec.name.lowercase()}")
                        )
                    }
                }
            }

            when (activeSection) {
                SuperAdminSection.PLANS_FEATURES -> {
                    item {
                        SectionHeader(
                            title = "Abonnements mensuels SaaS",
                            subtitle = "Sélectionnez une formule (5 000 ou 8 000 FCFA/mois) pour gérer ses fonctionnalités",
                            actionText = "+ Formule",
                            onAction = {
                                val nextIdx = plans.size + 1
                                editingPlan = SaasSubscriptionPlan(
                                    id = "plan_custom_$nextIdx",
                                    code = "OFFRE_$nextIdx",
                                    name = "Nouvelle Formule",
                                    monthlyPriceXof = 10000L,
                                    billingCycle = "MENSUEL",
                                    description = "Formule personnalisée SaaS",
                                    maxAgencies = 3L,
                                    maxStaff = 15L,
                                    enabledFeatures = SaasPlanDefaults.essentielFeatures,
                                    customFeatures = emptyList(),
                                    active = true
                                )
                            }
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            plans.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { plan ->
                                        val isSelected = plan.id == selectedPlan.id
                                        ElevatedCard(
                                            onClick = { selectedPlanId = plan.id },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.elevatedCardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("superadmin_plan_card_${plan.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = plan.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                                }
                                                Text(
                                                    text = "${plan.monthlyPriceXof.formatXof()} / mois",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "${plan.enabledFeatures.size} fonction(s) active(s)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = "${selectedPlan.name} • ${selectedPlan.monthlyPriceXof.formatXof()}/mois",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Jusqu'à ${selectedPlan.maxAgencies} agence(s) • ${selectedPlan.maxStaff} collaborateurs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusChip(
                                        label = if (selectedPlan.active) "Active" else "Désactivée",
                                        color = if (selectedPlan.active) SuccessGreen else WarningAmber
                                    )
                                }
                                if (selectedPlan.description.isNotBlank()) {
                                    Text(selectedPlan.description, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { editingPlan = selectedPlan },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("superadmin_edit_plan_button")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Tarif & limites", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Button(
                                        onClick = { showAddFeatureDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("superadmin_add_feature_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Fonctionnalité", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onApplyPlanToTenants(selectedPlan) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("superadmin_sync_plan_button")
                                ) {
                                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Appliquer ces fonctionnalités aux pressings de cette formule")
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = "Fonctionnalités de ${selectedPlan.name}",
                            subtitle = "Activez ou désactivez librement chaque service pour cet abonnement"
                        )
                    }

                    if (selectedPlan.customFeatures.isNotEmpty()) {
                        items(selectedPlan.customFeatures, key = { "custom_$it" }) { customFeature ->
                            val isEnabled = customFeature in selectedPlan.enabledFeatures
                            val slug = customFeature.lowercase().replace(" ", "_")
                            PlanFeatureToggleRow(
                                title = customFeature,
                                subtitle = "Fonctionnalité ajoutée par le Super-Admin",
                                checked = isEnabled,
                                tag = "plan_feature_switch_custom_$slug",
                                onCheckedChange = { checked ->
                                    onTogglePlanFeature(selectedPlan, customFeature, checked)
                                },
                                onDelete = {
                                    onRemoveCustomFeature(selectedPlan, customFeature)
                                },
                                deleteTag = "plan_feature_delete_custom_$slug"
                            )
                        }
                    }

                    items(FeatureModule.entries, key = { it.code }) { module ->
                        val isEnabled = module.code in selectedPlan.enabledFeatures
                        PlanFeatureToggleRow(
                            title = module.titleFr,
                            subtitle = if (isEnabled) "Activée dans ${selectedPlan.name}" else "Désactivée dans ${selectedPlan.name}",
                            checked = isEnabled,
                            tag = "plan_feature_switch_${module.code.lowercase()}",
                            onCheckedChange = { checked ->
                                onTogglePlanFeature(selectedPlan, module.code, checked)
                            }
                        )
                    }
                }

                SuperAdminSection.ROLES_RBAC -> {
                    superAdminRoleMatrixItems(
                        rolePolicies = state.saasAdmin.rolePolicies,
                        selectedRole = selectedRbacRole,
                        onSelectRole = { selectedRbacRoleName = it.name },
                        onSaveRolePolicy = onSaveRolePolicy,
                        onResetRolePolicy = onResetRolePolicy,
                        onPreviewRoleDashboard = onPreviewRoleDashboard
                    )
                }

                SuperAdminSection.TENANTS -> {
                    item {
                        SectionHeader(
                            title = "Gestion des pressings SaaS (${allTenants.size})",
                            subtitle = "Attribuez une formule 5 000 F ou 8 000 F, activez/suspendez ou supervisez un espace"
                        )
                        Button(
                            onClick = { onOpenScreen(ScreenId.E015) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("superadmin_create_tenant_button")
                        ) {
                            Icon(Icons.Filled.AddBusiness, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Créer un nouveau pressing")
                        }
                    }
                    if (allTenants.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Filled.Business,
                                title = "Aucun pressing enregistré",
                                description = "Créez votre premier espace pressing ou attendez l'inscription d'un établissement."
                            )
                        }
                    } else {
                        items(allTenants, key = { it.id.ifBlank { it.name } }) { tenant ->
                            SuperAdminTenantCard(
                                tenant = tenant,
                                isCurrentWorkspace = tenant.id == state.activeTenantId,
                                plans = plans,
                                onAssignPlan = { targetPlan ->
                                    onUpdateTenantSubscription(
                                        tenant.id,
                                        targetPlan.code,
                                        tenant.status,
                                        targetPlan.enabledFeatures
                                    )
                                },
                                onToggleStatus = {
                                    val nextStatus = if (tenant.status == "ACTIVE") "SUSPENDED" else "ACTIVE"
                                    onUpdateTenantSubscription(
                                        tenant.id,
                                        tenant.subscriptionPlan,
                                        nextStatus,
                                        tenant.enabledModules
                                    )
                                },
                                onOpenTenant = {
                                    onSwitchTenant(tenant.id)
                                    onOpenScreen(ScreenId.E025)
                                }
                            )
                        }
                    }
                }

                SuperAdminSection.OPERATIONS -> {
                    item {
                        SectionHeader(
                            title = "Gestion complète de la plateforme",
                            subtitle = "Accès direct à tous les modules opérationnels, financiers et d'administration"
                        )
                    }
                    val shortcuts = listOf(
                        Triple("Vêtements & Tarifs", Icons.Filled.Sell, ScreenId.E046),
                        Triple("Commandes", Icons.Filled.LocalLaundryService, ScreenId.E052),
                        Triple("Clients & CRM", Icons.Filled.People, ScreenId.E036),
                        Triple("Atelier", Icons.Filled.Store, ScreenId.E081),
                        Triple("Caisse FCFA", Icons.Filled.Payments, ScreenId.E103),
                        Triple("Comptabilité", Icons.Filled.AccountBalance, ScreenId.E113),
                        Triple("Stocks & Achats", Icons.Filled.Inventory, ScreenId.E125),
                        Triple("Entreprise & Agences", Icons.Filled.Business, ScreenId.E016),
                        Triple("Utilisateurs & Rôles", Icons.Filled.Security, ScreenId.E012),
                        Triple("Facturation SaaS", Icons.Filled.AttachMoney, ScreenId.E161),
                        Triple("Incidents techniques", Icons.Filled.AdminPanelSettings, ScreenId.E162),
                        Triple("Audit global", Icons.Filled.Security, ScreenId.E163)
                    )
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            shortcuts.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { (label, icon, target) ->
                                        ElevatedCard(
                                            onClick = { onOpenScreen(target) },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 76.dp)
                                                .testTag("superadmin_op_${target.code.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(22.dp))
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFeatureDialog) {
        AddCustomFeatureDialog(
            planName = selectedPlan.name,
            onDismiss = { showAddFeatureDialog = false },
            onAdd = { label, enableNow ->
                onAddCustomFeature(selectedPlan, label, enableNow)
                showAddFeatureDialog = false
            }
        )
    }

    editingPlan?.let { plan ->
        EditSaasPlanDialog(
            plan = plan,
            onDismiss = { editingPlan = null },
            onSave = { updated ->
                onSavePlan(updated)
                editingPlan = null
            }
        )
    }
}

@Composable
private fun PlanFeatureToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
    deleteTag: String? = null
) {
    ElevatedCard(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .let { m -> if (deleteTag != null) m.testTag(deleteTag) else m }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Retirer $title",
                            tint = ErrorRedAccessible
                        )
                    }
                }
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.testTag(tag)
                )
            }
        }
    }
}

@Composable
private fun SuperAdminTenantCard(
    tenant: Tenant,
    isCurrentWorkspace: Boolean,
    plans: List<SaasSubscriptionPlan>,
    onAssignPlan: (SaasSubscriptionPlan) -> Unit,
    onToggleStatus: () -> Unit,
    onOpenTenant: () -> Unit
) {
    val currentPrice = SaasPlanDefaults.priceForPlanCode(tenant.subscriptionPlan, plans)
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("superadmin_tenant_${tenant.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = tenant.name.ifBlank { "Pressing sans nom" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${SaasPlanDefaults.labelForPlanCode(tenant.subscriptionPlan, plans)} • ${tenant.enabledModules.size} fonction(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(
                    label = if (tenant.status == "ACTIVE") "Actif" else tenant.status,
                    color = if (tenant.status == "ACTIVE") SuccessGreen else ErrorRedAccessible
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                plans.forEach { plan ->
                    val matched = tenant.subscriptionPlan.equals(plan.code, ignoreCase = true) ||
                        currentPrice == plan.monthlyPriceXof
                    FilterChip(
                        selected = matched,
                        onClick = { onAssignPlan(plan) },
                        label = { Text("${plan.monthlyPriceXof.formatXof()}/mois") }
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (tenant.status == "ACTIVE") "Suspendre" else "Réactiver",
                        color = if (tenant.status == "ACTIVE") ErrorRedAccessible else SuccessGreen
                    )
                }
                Button(
                    onClick = onOpenTenant,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (isCurrentWorkspace) "Espace ouvert" else "Superviser")
                }
            }
        }
    }
}

@Composable
fun AddCustomFeatureForm(
    planName: String,
    onAdd: (label: String, enableImmediately: Boolean) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var featureName by remember { mutableStateOf("") }
    var enableNow by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Cette fonctionnalité sera ajoutée à « $planName » et pourra être activée ou désactivée à tout moment.",
            style = MaterialTheme.typography.bodySmall
        )
        OutlinedTextField(
            value = featureName,
            onValueChange = { featureName = it },
            label = { Text("Nom de la fonctionnalité *") },
            placeholder = { Text("Ex. Relance WhatsApp VIP, Livraison Express") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("custom_feature_name_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Activer immédiatement")
            Switch(checked = enableNow, onCheckedChange = { enableNow = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onCancel != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                ) { Text("Annuler") }
            }
            Button(
                enabled = featureName.trim().length >= 2,
                onClick = { onAdd(featureName.trim(), enableNow) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("custom_feature_save_button")
            ) {
                Text("Ajouter")
            }
        }
    }
}

@Composable
private fun AddCustomFeatureDialog(
    planName: String,
    onDismiss: () -> Unit,
    onAdd: (label: String, enableImmediately: Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter une fonctionnalité", fontWeight = FontWeight.Bold) },
        text = {
            AddCustomFeatureForm(
                planName = planName,
                onAdd = onAdd,
                onCancel = onDismiss
            )
        },
        confirmButton = {}
    )
}

@Composable
private fun EditSaasPlanDialog(
    plan: SaasSubscriptionPlan,
    onDismiss: () -> Unit,
    onSave: (SaasSubscriptionPlan) -> Unit
) {
    var name by remember(plan) { mutableStateOf(plan.name) }
    var price by remember(plan) { mutableStateOf(plan.monthlyPriceXof.toString()) }
    var description by remember(plan) { mutableStateOf(plan.description) }
    var maxAgencies by remember(plan) { mutableStateOf(plan.maxAgencies.toString()) }
    var maxStaff by remember(plan) { mutableStateOf(plan.maxStaff.toString()) }
    var active by remember(plan) { mutableStateOf(plan.active) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifier ${plan.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la formule *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter(Char::isDigit) },
                    label = { Text("Tarif mensuel (FCFA) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = maxAgencies,
                        onValueChange = { maxAgencies = it.filter(Char::isDigit) },
                        label = { Text("Max agences") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxStaff,
                        onValueChange = { maxStaff = it.filter(Char::isDigit) },
                        label = { Text("Max staff") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Formule ouverte aux abonnements")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotBlank() && (price.toLongOrNull() ?: 0L) > 0L,
                onClick = {
                    onSave(
                        plan.copy(
                            name = name.trim(),
                            monthlyPriceXof = price.toLongOrNull() ?: plan.monthlyPriceXof,
                            description = description.trim(),
                            maxAgencies = (maxAgencies.toLongOrNull() ?: plan.maxAgencies).coerceAtLeast(1L),
                            maxStaff = (maxStaff.toLongOrNull() ?: plan.maxStaff).coerceAtLeast(1L),
                            active = active
                        )
                    )
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
