package com.example.feature.auth

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Membership
import com.example.core.model.UserRole
import com.example.core.model.toAbidjanFormatted
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.security.RbacGuard
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.saveMembership
import com.example.ui.setBiometricLockPref
import com.example.feature.dashboard.E003DashboardRouteScreen
import com.example.ui.updateUserProfileDetails
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible

@Composable
fun Group01AuthSecurityRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator,
    onSignOut: () -> Unit
) {
    when (screenId) {
        ScreenId.E001 -> SplashStatusScreen(state, navigator)
        ScreenId.E002 -> WelcomeOverviewScreen(state, navigator)
        ScreenId.E003 -> E003DashboardRouteScreen(state, navigator)
        ScreenId.E004, ScreenId.E005, ScreenId.E006, ScreenId.E007 ->
            GoogleIdentitySecurityInfoScreen(screenId, state, navigator)
        ScreenId.E008 -> BiometricPinSettingsScreen(state, viewModel)
        ScreenId.E009 -> SessionsDevicesScreen(state, viewModel, onSignOut)
        ScreenId.E010 -> UserProfileScreen(state, viewModel)
        ScreenId.E011 -> StaffInviteScreen(state, viewModel)
        ScreenId.E012 -> RolesPermissionsScreen(state, viewModel, navigator)
        ScreenId.E013 -> AccessLogScreen(state)
        ScreenId.E014 -> AccessDeniedScreen(
            screenTitle = "Zone restreinte",
            requiredRoleHint = "Autorisation insuffisante pour votre rôle (${state.currentRole.labelFr}).",
            onBackHome = { navigator.home() }
        )
        else -> AccessDeniedScreen("Écran inconnu", "", onBackHome = { navigator.home() })
    }
}

@Composable
fun AccessDeniedScreen(
    screenTitle: String,
    requiredRoleHint: String,
    onBackHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("access_denied_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = "Accès refusé",
                    tint = ErrorRedAccessible,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Accès refusé",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$screenTitle\n$requiredRoleHint",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onBackHome,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        .testTag("access_denied_home_btn")
                ) {
                    Text("Retour à l'accueil")
                }
            }
        }
    }
}

@Composable
private fun SplashStatusScreen(state: PressingAppUiState, navigator: AppNavigator) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(48.dp))
        Text("Pressing Pro Mobile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Session active : ${state.core.tenant?.name ?: "Aucune entreprise"} • ${state.activeAgency?.name ?: "Agence"}",
            style = MaterialTheme.typography.bodyMedium
        )
        StatusChip("Connexion sécurisée active", SuccessGreen, icon = Icons.Filled.CheckCircle)
        Button(
            onClick = { navigator.home() },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Accéder au tableau de bord") }
    }
}

@Composable
private fun WelcomeOverviewScreen(state: PressingAppUiState, navigator: AppNavigator) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Bienvenue sur Pressing Pro", "Architecture multi-agences FCFA & SYSCOHADA")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Compte connecté : ${state.profile?.displayName ?: "Utilisateur"}", fontWeight = FontWeight.Bold)
                Text("Rôle actuel : ${state.currentRole.labelFr}", style = MaterialTheme.typography.bodyMedium)
                Text("Agences accessibles : ${state.accessibleAgencies.size}", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(
            onClick = { navigator.openScreen(ScreenId.E054) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Démarrer une commande") }
    }
}

@Composable
private fun AuthInfoConnectedScreen(state: PressingAppUiState, navigator: AppNavigator, onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Connexion Google active", "Compte Google associé à cet espace")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(state.profile?.displayName ?: "Utilisateur", fontWeight = FontWeight.Bold)
                Text(state.profile?.email.orEmpty(), style = MaterialTheme.typography.bodySmall)
                StatusChip("Authentifié avec Google", SuccessGreen, icon = Icons.Filled.CheckCircle)
            }
        }
        OutlinedButton(
            onClick = { navigator.openScreen(ScreenId.E010) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Modifier mon profil") }
        Button(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Se déconnecter") }
    }
}

@Composable
private fun GoogleIdentitySecurityInfoScreen(
    screenId: ScreenId,
    state: PressingAppUiState,
    navigator: AppNavigator
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(screenId.titleFr, "Sécurité du compte Google")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.MarkEmailRead, contentDescription = null, tint = TurquoiseTealAccessible, modifier = Modifier.size(32.dp))
                Text(
                    "L'application utilise l'authentification Google sécurisée ainsi que votre code PIN local.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Adresse vérifiée : ${state.profile?.email?.ifBlank { "Gérée par votre compte Google" } ?: "Gérée par Google"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "La récupération d'accès, la vérification d'e-mail et la validation 2FA/OTP s'effectuent directement depuis les paramètres de sécurité de votre compte Google.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Button(
            onClick = { navigator.openScreen(ScreenId.E008) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Configurer le verrouillage PIN local") }
    }
}

@Composable
private fun BiometricPinSettingsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val enabled = state.profile?.biometricLockEnabled == true
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Verrouillage local", "Protection rapide du poste caisse/réception")
        Card(shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Verrouillage PIN / Biométrie", fontWeight = FontWeight.Bold)
                    Text("Exige un code PIN local à 4 chiffres lors de la reprise de session.", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { viewModel.setBiometricLockPref(it) }
                )
            }
        }
        if (enabled) {
            Button(
                onClick = { viewModel.setPinUnlocked(false) },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Verrouiller l'écran maintenant")
            }
        }
    }
}

@Composable
private fun SessionsDevicesScreen(state: PressingAppUiState, viewModel: PressingViewModel, onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Sessions & appareils", "Appareil actif et entreprises liées")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Devices, contentDescription = null, tint = RoyalBlue)
                    Text("${Build.MANUFACTURER} ${Build.MODEL}", fontWeight = FontWeight.Bold)
                }
                Text("Android ${Build.VERSION.RELEASE}", style = MaterialTheme.typography.bodySmall)
                StatusChip("Session courante active", SuccessGreen, icon = Icons.Filled.CheckCircle)
            }
        }
        Text("Espaces Pressing liés (${state.tenantLinks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        state.tenantLinks.forEach { link ->
            val isCurrent = link.tenantId == state.activeTenantId
            ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(link.tenantName.ifBlank { link.tenantId }, fontWeight = FontWeight.SemiBold)
                        Text("Rôle : ${UserRole.fromRaw(link.roleId).labelFr}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (isCurrent) {
                        StatusChip("Active", SuccessGreen, icon = Icons.Filled.CheckCircle)
                    } else if (link.active) {
                        OutlinedButton(
                            onClick = { viewModel.switchActiveTenant(link.tenantId) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Basculer") }
                    } else {
                        StatusChip("Inactif", ErrorRedAccessible)
                    }
                }
            }
        }
        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) { Text("Déconnecter cet appareil") }
    }
}

@Composable
private fun UserProfileScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var displayName by remember(state.profile?.displayName) { mutableStateOf(state.profile?.displayName.orEmpty()) }
    var email by remember(state.profile?.email) { mutableStateOf(state.profile?.email.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Profil utilisateur", "Identité affichée sur les reçus et journaux")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = RoyalBlue)
                    Text(state.currentRole.labelFr, fontWeight = FontWeight.Bold)
                }
                PressingTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = "Nom affiché *",
                    errorText = errorMsg
                )
                PressingTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "E-mail professionnel"
                )
                Button(
                    onClick = {
                        if (displayName.trim().length < 2) {
                            errorMsg = "Nom requis (2 caractères min.)"
                        } else {
                            errorMsg = null
                            viewModel.updateUserProfileDetails(displayName, email)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("profile_save_btn")
                ) { Text("Enregistrer le profil") }
            }
        }
    }
}

@Composable
private fun StaffInviteScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var targetUid by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.RECEPTIONIST) }
    var active by remember { mutableStateOf(true) }
    val selectedAgencies = remember(state.activeAgencyId) {
        mutableStateOf(listOf(state.activeAgencyId).filter { it.isNotBlank() })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Invitation personnel", "Associer un collaborateur à une agence et un rôle")
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(targetUid, { targetUid = it }, "Identifiant du collaborateur *")
                    PressingTextField(displayName, { displayName = it }, "Nom complet *")
                    PressingTextField(email, { email = it }, "Adresse e-mail")
                    Text("Rôle attribué", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    val assignableRoles = RbacGuard.assignableRolesFor(state.currentRole)
                    assignableRoles.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { r ->
                                FilterChip(
                                    selected = selectedRole == r,
                                    onClick = { selectedRole = r },
                                    label = { Text(r.shortLabelFr, maxLines = 1) }
                                )
                            }
                        }
                    }
                    Text("Agences autorisées", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    state.core.agencies.forEach { ag ->
                        val checked = ag.id in selectedAgencies.value
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { c ->
                                    selectedAgencies.value = if (c) (selectedAgencies.value + ag.id).distinct()
                                    else selectedAgencies.value - ag.id
                                }
                            )
                            Text(ag.name, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Compte actif", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                    Button(
                        onClick = {
                            if (targetUid.isNotBlank() && displayName.isNotBlank()) {
                                viewModel.saveMembership(
                                    targetUid.trim(),
                                    displayName.trim(),
                                    email.trim(),
                                    selectedRole,
                                    selectedAgencies.value,
                                    active
                                )
                                targetUid = ""; displayName = ""; email = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Enregistrer l'accès")
                    }
                }
            }
        }
    }
}

@Composable
private fun RolesPermissionsScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var editingMember by remember { mutableStateOf<Membership?>(null) }
    val assignableRoles = remember(state.currentRole) {
        RbacGuard.assignableRolesFor(state.currentRole)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Gestion des accès (${state.core.memberships.size})",
                subtitle = "Les droits détaillés de chaque rôle sont définis de façon stricte par le Super-Admin"
            )
            if (state.isPlatformSuperAdmin || state.currentRole == UserRole.SUPER_ADMIN) {
                Button(
                    onClick = { navigator.openScreen(ScreenId.E035) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("e012_open_superadmin_rbac_btn")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Configurer la matrice RBAC stricte (Super-Admin)")
                }
            }
        }
        items(state.core.memberships, key = { it.id }) { m ->
            val role = m.resolvedRole()
            val policy = RbacGuard.resolvePolicy(role, state.saasAdmin.rolePolicies)
            val canModifyTarget = state.can(AppPermission.MANAGE_STAFF_RBAC) &&
                (role != UserRole.SUPER_ADMIN || state.currentRole == UserRole.SUPER_ADMIN)
            val agencySummary = if (role.isEnterpriseWide || m.agencyIds.isEmpty()) {
                "Toutes agences"
            } else {
                m.agencyIds.mapNotNull { aid -> state.core.agencies.firstOrNull { it.id == aid }?.name }
                    .ifEmpty { m.agencyIds }
                    .joinToString(", ")
            }
            ElevatedCard(
                onClick = { if (canModifyTarget) editingMember = m },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(m.displayName, fontWeight = FontWeight.Bold)
                        Text("${role.labelFr} • $agencySummary", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = if (policy.enabled) {
                                "${policy.resolvedPermissions().size} permissions • Remise max ${policy.maxDiscountPercent}%"
                            } else {
                                "Rôle suspendu par le Super-Admin"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (policy.enabled) RoyalBlue else ErrorRedAccessible
                        )
                        if (m.email.isNotBlank()) {
                            Text(m.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = m.active,
                        enabled = canModifyTarget,
                        onCheckedChange = { newActive ->
                            viewModel.saveMembership(m.uid, m.displayName, m.email, role, m.agencyIds, newActive)
                        }
                    )
                }
            }
        }
    }

    editingMember?.let { target ->
        var editRole by remember(target.id) { mutableStateOf(target.resolvedRole()) }
        var editAgencies by remember(target.id) { mutableStateOf(target.agencyIds) }
        var editActive by remember(target.id) { mutableStateOf(target.active) }

        AlertDialog(
            onDismissRequest = { editingMember = null },
            title = { Text("Modifier accès : ${target.displayName}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Rôle attribué", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    assignableRoles.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { r ->
                                FilterChip(
                                    selected = editRole == r,
                                    onClick = { editRole = r },
                                    label = { Text(r.shortLabelFr, maxLines = 1) }
                                )
                            }
                        }
                    }
                    if (!editRole.isEnterpriseWide) {
                        Text("Agences autorisées", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        state.core.agencies.forEach { ag ->
                            val checked = ag.id in editAgencies
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { c ->
                                        editAgencies = if (c) (editAgencies + ag.id).distinct() else editAgencies - ag.id
                                    }
                                )
                                Text(ag.name, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        Text("Ce rôle dispose automatiquement d'un accès multi-agences.", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Accès actif")
                        Switch(checked = editActive, onCheckedChange = { editActive = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val finalAgencies = if (editRole.isEnterpriseWide) state.core.agencies.map { it.id } else editAgencies
                    viewModel.saveMembership(target.uid, target.displayName, target.email, editRole, finalAgencies, editActive)
                    editingMember = null
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                TextButton(onClick = { editingMember = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun AccessLogScreen(state: PressingAppUiState) {
    val events = state.ops.auditEvents.sortedByDescending { it.createdAt?.seconds ?: 0L }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SectionHeader("Journal des accès & sécurité", "${events.size} événements tracés") }
        if (events.isEmpty()) {
            item { EmptyStateView(Icons.Filled.History, "Aucun événement", "Les actions sensibles apparaissent ici.") }
        } else {
            items(events.take(80), key = { it.id }) { ev ->
                ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ev.action, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = RoyalBlue)
                            Text(ev.createdAt.toAbidjanFormatted(), style = MaterialTheme.typography.labelSmall)
                        }
                        Text(ev.summary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
