package com.example.feature.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import com.example.core.design.yangoContentTransform
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.pressingAnimDurationMs
import kotlinx.coroutines.launch

enum class AuthFlowMode {
    WELCOME,
    LOGIN,
    REGISTER
}

enum class RegistrationAccountType(val labelFr: String) {
    OWNER("Propriétaire"),
    STAFF("Collaborateur"),
    CLIENT("Client")
}

data class RegistrationDraft(
    val fullName: String = "",
    val companyName: String = "",
    val phone: String = "",
    val accountType: RegistrationAccountType = RegistrationAccountType.OWNER,
    val invitationCode: String = ""
)

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onGoogleRegister: (RegistrationDraft) -> Unit = { onGoogleSignIn() },
    initialMode: AuthFlowMode = AuthFlowMode.WELCOME,
    onResetPassword: (String, (String) -> Unit) -> Unit = { identifier, onMessage ->
        onMessage("Instructions de récupération préparées pour $identifier.")
    }
) {
    var mode by rememberSaveable { mutableStateOf(initialMode) }
    val animMs = pressingAnimDurationMs(220)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = mode != AuthFlowMode.WELCOME && !isLoading) {
        mode = AuthFlowMode.WELCOME
    }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    yangoContentTransform(forward = forward, durationMs = animMs)
                },
                label = "auth_screen_transition"
            ) { activeMode ->
                when (activeMode) {
                    AuthFlowMode.WELCOME -> WelcomeAuthScreen(
                        onOpenLogin = { mode = AuthFlowMode.LOGIN },
                        onOpenRegister = { mode = AuthFlowMode.REGISTER }
                    )
                    AuthFlowMode.LOGIN -> LoginScreenE001(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onGoogleSignIn = onGoogleSignIn,
                        onSwitchToRegister = { mode = AuthFlowMode.REGISTER },
                        onBack = { mode = AuthFlowMode.WELCOME },
                        onResetPassword = { identifier ->
                            onResetPassword(identifier) { feedback ->
                                scope.launch { snackbarHostState.showSnackbar(feedback) }
                            }
                        }
                    )
                    AuthFlowMode.REGISTER -> RegistrationScreenE002(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onGoogleRegister = onGoogleRegister,
                        onSwitchToLogin = { mode = AuthFlowMode.LOGIN },
                        onBack = { mode = AuthFlowMode.WELCOME }
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    busy: Boolean,
    userDisplayName: String,
    initialCompanyName: String = "",
    initialPhone: String = "",
    onSignOut: (() -> Unit)? = null,
    onCreatePressing: (
        companyName: String,
        agencyName: String,
        address: String,
        phone: String,
        taxRatePercent: Double,
        receiptPrefix: String,
        defaultDelayHours: Long,
        confirmCatalog: Boolean
    ) -> Unit
) {
    var companyName by remember(initialCompanyName) { mutableStateOf(initialCompanyName) }
    var agencyName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var taxRate by remember { mutableStateOf("0") }
    var prefix by remember { mutableStateOf("PP-") }
    var delayHours by remember { mutableStateOf("48") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pressing_logo_1796124498388),
                        contentDescription = "Logo Pressing Pro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bienvenue, $userDisplayName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Configurez votre pressing & votre première agence (FCFA)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onSignOut != null) {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Changer de compte",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Card(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Nom commercial du pressing *") },
                        placeholder = { Text("Saisissez le nom de votre pressing") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_company_input")
                    )
                    OutlinedTextField(
                        value = agencyName,
                        onValueChange = { agencyName = it },
                        label = { Text("Nom de la première agence *") },
                        placeholder = { Text("Saisissez le nom de l'agence") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_agency_input")
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Adresse / Commune") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Téléphone agence") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = prefix,
                            onValueChange = { prefix = it },
                            label = { Text("Préfixe reçus") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = taxRate,
                            onValueChange = { taxRate = it },
                            label = { Text("TVA (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = delayHours,
                            onValueChange = { delayHours = it },
                            label = { Text("Délai (h)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Catalogue et tarifs FCFA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Vous pourrez ajouter vos articles et grilles tarifaires dans la section Catalogue dès l'ouverture de votre espace.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    if (companyName.trim().length < 2) {
                        validationError = "Veuillez saisir le nom de votre pressing."
                    } else if (agencyName.trim().length < 2) {
                        validationError = "Veuillez saisir le nom de votre première agence."
                    } else {
                        validationError = null
                        onCreatePressing(
                            companyName.trim(),
                            agencyName.trim(),
                            address.trim(),
                            phone.trim(),
                            taxRate.toDoubleOrNull() ?: 0.0,
                            prefix.trim().ifBlank { "PP-" },
                            delayHours.toLongOrNull() ?: 48L,
                            true
                        )
                    }
                },
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_submit_button")
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Créer mon espace Pressing Pro")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
