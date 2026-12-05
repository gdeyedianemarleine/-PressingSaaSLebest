package com.example.feature.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.UserRole
import com.example.core.navigation.PressingRoutes
import com.example.core.security.RbacGuard
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

fun LazyListScope.superAdminRoleMatrixItems(
    rolePolicies: Map<UserRole, RoleAccessPolicy>,
    selectedRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    onSaveRolePolicy: (RoleAccessPolicy) -> Unit,
    onResetRolePolicy: (UserRole) -> Unit,
    onPreviewRoleDashboard: (UserRole) -> Unit
) {
    val configurableRoles = UserRole.entries.filter { it != UserRole.SUPER_ADMIN }
    val activePolicy = RbacGuard.resolvePolicy(selectedRole, rolePolicies)
    val dashScreen = PressingRoutes.dashboardScreenForRole(selectedRole)
    val groupedPermissions = AppPermission.configurableBySuperAdmin.groupBy { it.categoryFr }

    item {
        SectionHeader(
            title = "Gouvernance RBAC stricte (${configurableRoles.size} rôles)",
            subtitle = "Définissez finement les droits, modules autorisés, remises et cloisonnement par rôle"
        )
    }

    item {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = RoyalBlue,
                    modifier = Modifier.size(22.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Super-Admin : privilèges immuables (100%)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Seul le Super-Admin peut modifier les matrices ci-dessous. Aucun autre rôle ne peut s'élever au rang Super-Admin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("rbac_role_selector_strip"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            configurableRoles.forEach { role ->
                val policy = RbacGuard.resolvePolicy(role, rolePolicies)
                val permCount = policy.resolvedPermissions().size
                val statusPrefix = if (policy.enabled) "" else "✕ "
                FilterChip(
                    selected = selectedRole == role,
                    onClick = { onSelectRole(role) },
                    label = {
                        Text(
                            text = "$statusPrefix${role.shortLabelFr} ($permCount)",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("rbac_role_chip_${role.name.lowercase()}")
                )
            }
        }
    }

    item {
        RolePolicySummaryCard(
            role = selectedRole,
            policy = activePolicy,
            dashboardTitle = "${dashScreen.code} • ${dashScreen.titleFr}",
            onToggleEnabled = { enabled ->
                onSaveRolePolicy(activePolicy.copy(enabled = enabled))
            },
            onToggleIsolation = { isolated ->
                onSaveRolePolicy(activePolicy.copy(strictDashboardIsolation = isolated))
            },
            onSelectMaxDiscount = { maxPct ->
                onSaveRolePolicy(activePolicy.copy(maxDiscountPercent = maxPct.toLong()))
            },
            onApplyStandard = {
                onResetRolePolicy(selectedRole)
            },
            onApplyReadOnly = {
                onSaveRolePolicy(RbacGuard.readOnlyPolicyFor(selectedRole))
            },
            onPreviewDashboard = {
                onPreviewRoleDashboard(selectedRole)
            }
        )
    }

    item {
        SectionHeader(
            title = "Permissions granulaires (${activePolicy.resolvedPermissions().size}/${AppPermission.configurableBySuperAdmin.size})",
            subtitle = "Chaque action métier est bloquée côté interface et logique dès sa désactivation"
        )
    }

    groupedPermissions.forEach { (category, perms) ->
        item(key = "perm_cat_$category") {
            Text(
                text = category,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = RoyalBlue,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(perms, key = { "rbac_perm_${selectedRole.name}_${it.name}" }) { perm ->
            val granted = perm in activePolicy.resolvedPermissions()
            RoleToggleRow(
                title = perm.labelFr,
                subtitle = perm.descriptionFr,
                checked = granted,
                enabled = activePolicy.enabled,
                tag = "role_perm_switch_${perm.name.lowercase()}",
                onCheckedChange = { isChecked ->
                    val nextPerms = if (isChecked) {
                        (activePolicy.permissions + perm.name).distinct()
                    } else {
                        activePolicy.permissions.filterNot { it == perm.name }
                    }
                    onSaveRolePolicy(activePolicy.copy(permissions = nextPerms))
                }
            )
        }
    }

    item {
        SectionHeader(
            title = "Modules accessibles (${activePolicy.resolvedModules().size}/${FeatureModule.entries.size})",
            subtitle = "Contrôle strict des modules visibles dans la navigation et les écrans du rôle"
        )
    }

    items(FeatureModule.entries, key = { "rbac_mod_${selectedRole.name}_${it.code}" }) { module ->
        val isCoreAuth = module == FeatureModule.M01
        val allowed = isCoreAuth || module.code in activePolicy.resolvedModules()
        RoleToggleRow(
            title = "${module.code} • ${module.titleFr}",
            subtitle = if (isCoreAuth) {
                "Module socle de session (toujours actif)"
            } else if (allowed) {
                "Autorisé pour ${selectedRole.labelFr}"
            } else {
                "Bloqué pour ${selectedRole.labelFr}"
            },
            checked = allowed,
            enabled = activePolicy.enabled && !isCoreAuth,
            tag = "role_module_switch_${module.code.lowercase()}",
            onCheckedChange = { isChecked ->
                val nextModules = if (isChecked) {
                    (activePolicy.allowedModules + module.code).distinct()
                } else {
                    activePolicy.allowedModules.filterNot { it == module.code }
                }
                onSaveRolePolicy(activePolicy.copy(allowedModules = nextModules))
            }
        )
    }
}

@Composable
private fun RolePolicySummaryCard(
    role: UserRole,
    policy: RoleAccessPolicy,
    dashboardTitle: String,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleIsolation: (Boolean) -> Unit,
    onSelectMaxDiscount: (Int) -> Unit,
    onApplyStandard: () -> Unit,
    onApplyReadOnly: () -> Unit,
    onPreviewDashboard: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rbac_policy_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = role.labelFr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = role.missionSummaryFr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                StatusChip(
                    label = if (policy.enabled) "Rôle actif" else "Suspendu",
                    color = if (policy.enabled) SuccessGreen else ErrorRedAccessible
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Dashboard, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Tableau de bord dédié", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(dashboardTitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Activation du rôle", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (policy.enabled) "Les utilisateurs de ce rôle peuvent se connecter et opérer." else "Accès suspendu sur tous les écrans métier.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = policy.enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("role_policy_enabled_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Cloisonnement strict tableau de bord", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Empêche l'accès aux tableaux de bord d'autres rôles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = policy.strictDashboardIsolation,
                    onCheckedChange = onToggleIsolation,
                    enabled = policy.enabled,
                    modifier = Modifier.testTag("role_policy_isolation_switch")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Plafond de remise autorisé : ${policy.maxDiscountPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0, 5, 10, 15, 25, 50).forEach { pct ->
                        FilterChip(
                            selected = policy.maxDiscountPercent.toInt() == pct,
                            enabled = policy.enabled,
                            onClick = { onSelectMaxDiscount(pct) },
                            label = { Text("$pct%") },
                            modifier = Modifier.testTag("role_discount_chip_$pct")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onApplyReadOnly,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("role_preset_readonly_btn")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Lecture seule", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onApplyStandard,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("role_preset_reset_btn")
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Réinitialiser", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Button(
                onClick = onPreviewDashboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("role_policy_preview_dash")
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Aperçu du tableau de bord « ${role.shortLabelFr} »", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RoleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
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
            Row(
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = if (checked && enabled) RoyalBlue else WarningAmber.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}
