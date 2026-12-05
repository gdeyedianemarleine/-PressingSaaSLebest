package com.example.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun LoginScreenE001(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onSwitchToRegister: () -> Unit,
    onBack: () -> Unit = {},
    onResetPassword: (String) -> Unit = {}
) {
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var validation by remember { mutableStateOf(LoginValidationResult()) }
    var showEmailProviderNotice by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    AuthAdaptiveScrollContainer(
        testTagName = "screen_e001_login"
    ) { isWide ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AuthBrandTokens.Pale)
        ) {
            Image(
                painter = painterResource(R.drawable.login_hero_1796290035330),
                contentDescription = "Pressing Pro, chemise et serviettes",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
                    .aspectRatio(2.04f),
                contentScale = ContentScale.FillWidth
            )
            AuthBackButton(
                onBack = onBack,
                enabled = !isLoading,
                modifier = Modifier.padding(6.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthHeading(
                title = "Connexion",
                subtitle = "Accédez à votre espace de gestion"
            )
            Spacer(Modifier.height(4.dp))

            AuthInputField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    validation = validation.copy(emailError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Email ou téléphone",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                errorText = validation.emailError,
                errorTag = "login_email_error",
                enabled = !isLoading,
                modifier = Modifier.testTag("login_email_input")
            )

            AuthInputField(
                value = password,
                onValueChange = {
                    password = it
                    validation = validation.copy(passwordError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Mot de passe",
                icon = Icons.Outlined.Lock,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                passwordToggleTag = "login_password_toggle",
                errorText = validation.passwordError,
                errorTag = "login_password_error",
                enabled = !isLoading,
                modifier = Modifier.testTag("login_password_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        enabled = !isLoading,
                        colors = CheckboxDefaults.colors(checkedColor = AuthBrandTokens.Blue)
                    )
                    Text(
                        text = "Se souvenir de moi",
                        fontSize = 13.sp,
                        color = AuthBrandTokens.Navy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = { showResetDialog = true },
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Mot de passe oublié ?",
                        fontSize = 13.sp,
                        color = AuthBrandTokens.Blue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AuthGradientButton(
                label = "Se connecter",
                busy = isLoading,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    val res = AuthInputValidator.validateLoginForm(identifier, password)
                    validation = res
                    showEmailProviderNotice = res.isValid
                },
                modifier = Modifier.testTag("login_email_submit_button")
            )

            if (showEmailProviderNotice) {
                EmailAuthProviderNoticeCard(
                    email = identifier.trim(),
                    primaryActionLabel = "Continuer avec Google",
                    onContinueWithGoogle = onGoogleSignIn
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_error_text")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(Modifier.weight(1f), color = AuthBrandTokens.Border)
                Text(
                    text = "ou continuer avec",
                    color = AuthBrandTokens.Navy.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
                HorizontalDivider(Modifier.weight(1f), color = AuthBrandTokens.Border)
            }

            OutlinedButton(
                onClick = onGoogleSignIn,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_sign_in_button"),
                shape = AuthBrandTokens.FieldShape,
                border = BorderStroke(1.2.dp, AuthBrandTokens.Border)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    tint = AuthBrandTokens.Blue
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Continuer avec Google",
                    color = AuthBrandTokens.Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pas encore de compte ?",
                    fontSize = 14.sp,
                    color = AuthBrandTokens.Navy
                )
                TextButton(
                    onClick = onSwitchToRegister,
                    enabled = !isLoading,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("switch_to_register_button")
                ) {
                    Text(
                        text = "S'inscrire",
                        color = AuthBrandTokens.Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showResetDialog) {
        var resetAddress by remember(identifier) { mutableStateOf(identifier) }
        val resetValid = AuthInputValidator.validateIdentifier(resetAddress) == null
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Mot de passe oublié", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Saisissez votre adresse e-mail pour recevoir un lien de réinitialisation.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    AuthInputField(
                        value = resetAddress,
                        onValueChange = { resetAddress = it },
                        placeholder = "Email ou téléphone",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = resetValid,
                    onClick = {
                        showResetDialog = false
                        onResetPassword(resetAddress.trim())
                    }
                ) { Text("Envoyer") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
fun RegistrationScreenE002(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleRegister: (RegistrationDraft) -> Unit,
    onSwitchToLogin: () -> Unit,
    onBack: () -> Unit = {}
) {
    var accountType by rememberSaveable { mutableStateOf(RegistrationAccountType.OWNER) }
    var companyName by rememberSaveable { mutableStateOf("") }
    var invitationCode by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var countryCode by rememberSaveable { mutableStateOf("+225") }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var acceptTerms by rememberSaveable { mutableStateOf(false) }
    var validation by remember { mutableStateOf(RegistrationValidationResult()) }
    var companyOrInviteError by remember { mutableStateOf<String?>(null) }
    var showEmailProviderNotice by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf(false) }

    val isEmployee = accountType == RegistrationAccountType.STAFF
    val strength = remember(password) { AuthInputValidator.passwordStrength(password) }

    fun normalizedPhone(): String {
        val trimmed = phone.trim()
        return when {
            trimmed.isEmpty() -> ""
            trimmed.startsWith("+") -> trimmed
            else -> "$countryCode $trimmed"
        }
    }

    fun currentDraft(): RegistrationDraft = RegistrationDraft(
        fullName = fullName.trim(),
        companyName = if (isEmployee) "" else companyName.trim(),
        phone = normalizedPhone(),
        accountType = accountType,
        invitationCode = if (isEmployee) invitationCode.trim() else ""
    )

    AuthAdaptiveScrollContainer(
        testTagName = "screen_e002_registration"
    ) { isWide ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AuthBrandTokens.Pale)
        ) {
            Image(
                painter = painterResource(R.drawable.register_hero_1796290036219),
                contentDescription = "Machine à laver et serviettes bleues",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3.28f),
                contentScale = ContentScale.FillWidth
            )
            Surface(
                color = AuthBrandTokens.Pale.copy(alpha = 0.92f),
                shape = CircleShape,
                modifier = Modifier.padding(6.dp)
            ) {
                AuthBackButton(onBack = onBack, enabled = !isLoading)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AuthHeading(
                title = "Créer un compte",
                subtitle = "Démarrez la gestion de votre pressing\nen quelques étapes"
            )
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AuthBrandTokens.Border, CircleShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AccountOptionPill(
                    label = "Entreprise / Pressing",
                    icon = Icons.Outlined.Storefront,
                    selected = !isEmployee,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1.38f)
                        .testTag("register_role_owner")
                ) {
                    accountType = RegistrationAccountType.OWNER
                    companyOrInviteError = null
                }
                AccountOptionPill(
                    label = "Employé",
                    icon = Icons.Outlined.PeopleOutline,
                    selected = isEmployee,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("register_role_employee")
                ) {
                    accountType = RegistrationAccountType.STAFF
                    companyOrInviteError = null
                }
            }

            if (isEmployee) {
                AuthInputField(
                    value = invitationCode,
                    onValueChange = {
                        invitationCode = it
                        companyOrInviteError = null
                        showEmailProviderNotice = false
                    },
                    placeholder = "Code d'invitation *",
                    icon = Icons.Outlined.VpnKey,
                    errorText = companyOrInviteError,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("register_invitation_input")
                )
            } else {
                AuthInputField(
                    value = companyName,
                    onValueChange = {
                        companyName = it
                        companyOrInviteError = null
                        showEmailProviderNotice = false
                    },
                    placeholder = "Nom du pressing / entreprise",
                    icon = Icons.Outlined.Storefront,
                    errorText = companyOrInviteError,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("register_company_input")
                )
            }

            AuthInputField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    validation = validation.copy(fullNameError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Nom et prénom *",
                icon = Icons.Outlined.PersonOutline,
                errorText = validation.fullNameError,
                enabled = !isLoading,
                modifier = Modifier.testTag("register_name_input")
            )

            AuthInputField(
                value = email,
                onValueChange = {
                    email = it
                    validation = validation.copy(emailError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Email *",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                errorText = validation.emailError,
                errorTag = "register_email_error",
                enabled = !isLoading,
                modifier = Modifier.testTag("register_email_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box {
                    OutlinedButton(
                        onClick = { countryMenuExpanded = true },
                        enabled = !isLoading,
                        modifier = Modifier.height(56.dp),
                        shape = AuthBrandTokens.FieldShape,
                        border = BorderStroke(1.dp, AuthBrandTokens.Border),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = when (countryCode) {
                                "+225" -> "CI +225"
                                "+33" -> "FR +33"
                                "+221" -> "SN +221"
                                else -> "BF +226"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AuthBrandTokens.Navy,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Outlined.ArrowDropDown,
                            contentDescription = "Choisir l'indicatif pays",
                            tint = AuthBrandTokens.Navy,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = countryMenuExpanded,
                        onDismissRequest = { countryMenuExpanded = false }
                    ) {
                        listOf(
                            "Côte d'Ivoire" to "+225",
                            "France" to "+33",
                            "Sénégal" to "+221",
                            "Burkina Faso" to "+226"
                        ).forEach { (countryLabel, code) ->
                            DropdownMenuItem(
                                text = { Text("$countryLabel ($code)") },
                                onClick = {
                                    countryCode = code
                                    countryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f)) {
                    AuthInputField(
                        value = phone,
                        onValueChange = { raw ->
                            phone = raw.filter { c -> c.isDigit() || c == ' ' || c == '+' }
                            validation = validation.copy(phoneError = null)
                            showEmailProviderNotice = false
                        },
                        placeholder = "Téléphone",
                        icon = Icons.Outlined.Phone,
                        keyboardType = KeyboardType.Phone,
                        errorText = validation.phoneError,
                        enabled = !isLoading,
                        modifier = Modifier.testTag("register_phone_input")
                    )
                }
            }

            AuthInputField(
                value = password,
                onValueChange = {
                    password = it
                    validation = validation.copy(passwordError = null, confirmPasswordError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Mot de passe *",
                helperText = "8+ caractères, 1 majuscule et 1 chiffre",
                icon = Icons.Outlined.Lock,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                passwordToggleTag = "register_password_toggle",
                errorText = validation.passwordError,
                errorTag = "register_password_error",
                enabled = !isLoading,
                modifier = Modifier.testTag("register_password_input")
            )

            if (strength != PasswordStrength.EMPTY) {
                val strengthColor = when (strength) {
                    PasswordStrength.WEAK -> ErrorRedAccessible
                    PasswordStrength.MEDIUM -> WarningAmber
                    PasswordStrength.STRONG -> SuccessGreen
                    PasswordStrength.EMPTY -> Color.Transparent
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { strength.score / 3f },
                        color = strengthColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Sécurité du mot de passe : ${strength.labelFr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = strengthColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("register_password_strength")
                    )
                }
            }

            AuthInputField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    validation = validation.copy(confirmPasswordError = null)
                    showEmailProviderNotice = false
                },
                placeholder = "Confirmer le mot de passe",
                icon = Icons.Outlined.Lock,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                errorText = validation.confirmPasswordError,
                errorTag = "register_confirm_password_error",
                enabled = !isLoading,
                modifier = Modifier.testTag("register_confirm_password_input")
            )

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = acceptTerms,
                    onCheckedChange = {
                        acceptTerms = it
                        validation = validation.copy(termsError = null)
                    },
                    enabled = !isLoading,
                    colors = CheckboxDefaults.colors(checkedColor = AuthBrandTokens.Blue),
                    modifier = Modifier.testTag("register_terms_checkbox")
                )
                Text(
                    text = buildAnnotatedString {
                        append("J'accepte les conditions d'utilisation et la ")
                        withStyle(
                            SpanStyle(
                                color = AuthBrandTokens.Blue,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append("Politique de confidentialité")
                        }
                    },
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = AuthBrandTokens.Navy,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 10.dp)
                        .clickable { showLegalDialog = true }
                )
            }

            val shownError = companyOrInviteError ?: validation.firstError ?: errorMessage
            if (!shownError.isNullOrBlank()) {
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("register_error_text")
                )
            }

            AuthGradientButton(
                label = "S'inscrire avec Google",
                busy = isLoading,
                icon = Icons.Outlined.Check,
                onClick = {
                    val res = AuthInputValidator.validateGoogleRegistration(fullName, phone, acceptTerms)
                    val inviteErr = if (isEmployee) AuthInputValidator.validateInvitationCode(invitationCode) else null
                    validation = res
                    companyOrInviteError = inviteErr
                    showEmailProviderNotice = false
                    if (res.isValid && inviteErr == null) {
                        onGoogleRegister(currentDraft())
                    }
                },
                modifier = Modifier.testTag("google_register_button")
            )

            OutlinedButton(
                onClick = {
                    val res = AuthInputValidator.validateEmailRegistration(
                        fullName = fullName,
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword,
                        phone = phone,
                        acceptTerms = acceptTerms
                    )
                    val inviteErr = if (isEmployee) AuthInputValidator.validateInvitationCode(invitationCode) else null
                    validation = res
                    companyOrInviteError = inviteErr
                    showEmailProviderNotice = res.isValid && inviteErr == null
                },
                enabled = !isLoading,
                shape = AuthBrandTokens.FieldShape,
                border = BorderStroke(1.2.dp, AuthBrandTokens.Border),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("register_email_submit_button")
            ) {
                Text(
                    text = "Valider avec e-mail et mot de passe",
                    color = AuthBrandTokens.Navy,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            if (showEmailProviderNotice) {
                EmailAuthProviderNoticeCard(
                    email = email.trim(),
                    primaryActionLabel = "Finaliser avec Google",
                    onContinueWithGoogle = { onGoogleRegister(currentDraft()) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Déjà un compte ?",
                    fontSize = 14.sp,
                    color = AuthBrandTokens.Navy
                )
                TextButton(
                    onClick = onSwitchToLogin,
                    enabled = !isLoading,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("switch_to_login_button")
                ) {
                    Text(
                        text = "Se connecter",
                        color = AuthBrandTokens.Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showLegalDialog) {
        AlertDialog(
            onDismissRequest = { showLegalDialog = false },
            title = { Text("Conditions & Confidentialité", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Vos données d'exploitation (clients, commandes, photos de vêtements et écritures de caisse) " +
                        "sont protégées par votre compte entreprise et accessibles uniquement aux collaborateurs autorisés."
                )
            },
            confirmButton = {
                TextButton(onClick = { showLegalDialog = false }) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun AuthAdaptiveScrollContainer(
    testTagName: String,
    content: @Composable (isWide: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag(testTagName)
    ) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AuthBrandTokens.Pale)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        content(true)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                content(false)
            }
        }
    }
}
