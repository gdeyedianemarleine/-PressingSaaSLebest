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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

internal object AuthBrandTokens {
    val Navy = Color(0xFF081839)
    val Blue = Color(0xFF0968DC)
    val DarkBlue = Color(0xFF0345A1)
    val DeepBlue = Color(0xFF003A83)
    val MidBlue = Color(0xFF065FC8)
    val Border = Color(0xFFCDD6E5)
    val Pale = Color(0xFFEAF5FF)
    val DisabledBlue = Color(0xFF9CBDE7)
    val FieldShape = RoundedCornerShape(16.dp)
}

private data class WelcomeSlide(
    val title: String,
    val subtitle: String
)

private val WelcomeSlides = listOf(
    WelcomeSlide(
        title = "Gérez votre pressing\ntout-en-un",
        subtitle = "Clients, commandes, lavage, repassage,\ncaisse et comptabilité SYSCOHADA."
    ),
    WelcomeSlide(
        title = "Suivi pièce par pièce\nà l'atelier",
        subtitle = "Étiquettes thermiques, photos de contrôle,\nreprises et alertes de délais en temps réel."
    ),
    WelcomeSlide(
        title = "Encaissements rapides\nen FCFA & Mobile Money",
        subtitle = "Espèces, Wave, Orange Money, MTN Money\net clôture journalière de caisse sécurisée."
    ),
    WelcomeSlide(
        title = "Pilotage multi-agences\n& travail hors ligne",
        subtitle = "Synchronisation automatique dès le retour\ndu réseau et rapports détaillés par agence."
    )
)

@Composable
internal fun WelcomeAuthScreen(
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit
) {
    var activeSlide by rememberSaveable { mutableIntStateOf(0) }
    var showOverviewDialog by remember { mutableStateOf(false) }
    val slide = WelcomeSlides[activeSlide.coerceIn(0, WelcomeSlides.lastIndex)]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        AuthBrandTokens.Pale,
                        AuthBrandTokens.MidBlue,
                        AuthBrandTokens.DeepBlue
                    )
                )
            )
            .testTag("screen_welcome_auth")
    ) {
        val isWide = maxWidth >= 680.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.82f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.welcome_hero_1796290034900),
                        contentDescription = "Logo Pressing Pro et intérieur du pressing",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        LanguageBadge()
                    }
                    Spacer(Modifier.height(16.dp))
                    WelcomeActionContent(
                        slide = slide,
                        activeSlide = activeSlide,
                        onSelectSlide = { activeSlide = it },
                        onOpenLogin = onOpenLogin,
                        onOpenRegister = onOpenRegister,
                        onOpenInfo = { showOverviewDialog = true }
                    )
                }
            }
        } else {
            val heroHeight = (maxHeight * 0.48f).coerceIn(260.dp, 430.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AuthBrandTokens.Pale)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    LanguageBadge()
                }
                Image(
                    painter = painterResource(R.drawable.welcome_hero_1796290034900),
                    contentDescription = "Logo Pressing Pro et intérieur du pressing",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight),
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WelcomeActionContent(
                        slide = slide,
                        activeSlide = activeSlide,
                        onSelectSlide = { activeSlide = it },
                        onOpenLogin = onOpenLogin,
                        onOpenRegister = onOpenRegister,
                        onOpenInfo = { showOverviewDialog = true }
                    )
                }
            }
        }
    }

    if (showOverviewDialog) {
        AlertDialog(
            onDismissRequest = { showOverviewDialog = false },
            title = { Text("Pressing Pro", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Centralisez vos clients, réceptions, photos de vêtements, étiquettes thermiques, " +
                        "suivi atelier, caisse FCFA, livraisons, stocks et comptabilité SYSCOHADA."
                )
            },
            confirmButton = {
                TextButton(onClick = { showOverviewDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}

@Composable
private fun LanguageBadge() {
    Surface(shape = CircleShape, color = Color.White, shadowElevation = 1.dp) {
        Text(
            text = "FR",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            fontWeight = FontWeight.Bold,
            color = AuthBrandTokens.Navy,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun WelcomeActionContent(
    slide: WelcomeSlide,
    activeSlide: Int,
    onSelectSlide: (Int) -> Unit,
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenInfo: () -> Unit
) {
    Text(
        text = slide.title,
        fontSize = 29.sp,
        lineHeight = 34.sp,
        color = Color.White,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = slide.subtitle,
        color = Color.White.copy(alpha = 0.94f),
        fontSize = 15.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(18.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        WelcomeSlides.indices.forEach { index ->
            val selected = index == activeSlide
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                    .clickable(
                        role = Role.Tab,
                        onClickLabel = "Présentation ${index + 1}"
                    ) { onSelectSlide(index) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = if (selected) 22.dp else 9.dp, height = 9.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (selected) 1f else 0.36f))
                )
            }
        }
    }
    Spacer(Modifier.height(22.dp))
    Button(
        onClick = onOpenLogin,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("welcome_login_button"),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = AuthBrandTokens.DarkBlue
        )
    ) {
        Box(Modifier.fillMaxWidth()) {
            Text(
                text = "Se connecter",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    OutlinedButton(
        onClick = onOpenRegister,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("welcome_register_button"),
        shape = CircleShape,
        border = BorderStroke(1.4.dp, Color.White),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
    ) {
        Text("Créer un compte", fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(4.dp))
    TextButton(
        onClick = onOpenInfo,
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Text("En savoir plus sur Pressing Pro  ›", color = Color.White.copy(alpha = 0.92f))
    }
}

@Composable
internal fun AuthBackButton(
    onBack: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onBack,
        enabled = enabled,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag("auth_back_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Retour",
            tint = AuthBrandTokens.Navy
        )
    }
}

@Composable
internal fun AuthHeading(title: String, subtitle: String) {
    Text(
        text = title,
        color = AuthBrandTokens.Navy,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        fontWeight = FontWeight.ExtraBold
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = subtitle,
        color = AuthBrandTokens.Navy.copy(alpha = 0.78f),
        fontSize = 15.sp,
        lineHeight = 21.sp
    )
}

@Composable
internal fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    passwordToggleTag: String? = null,
    errorText: String? = null,
    errorTag: String? = null,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        placeholder = {
            Text(
                text = placeholder,
                color = AuthBrandTokens.Navy.copy(alpha = 0.65f),
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AuthBrandTokens.Navy,
                modifier = Modifier.size(21.dp)
            )
        },
        trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
            {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    modifier = if (passwordToggleTag != null) Modifier.testTag(passwordToggleTag) else Modifier
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = if (passwordVisible) "Masquer le mot de passe" else "Afficher le mot de passe",
                        tint = AuthBrandTokens.Navy
                    )
                }
            }
        } else null,
        singleLine = true,
        shape = AuthBrandTokens.FieldShape,
        isError = errorText != null,
        supportingText = errorText?.let { err ->
            {
                Text(
                    text = err,
                    modifier = if (errorTag != null) Modifier.testTag(errorTag) else Modifier
                )
            }
        },
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = AuthBrandTokens.Border,
            focusedBorderColor = AuthBrandTokens.Blue,
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedTextColor = AuthBrandTokens.Navy,
            focusedTextColor = AuthBrandTokens.Navy,
            cursorColor = AuthBrandTokens.Blue
        )
    )
}

@Composable
internal fun AuthGradientButton(
    label: String,
    busy: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !busy,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = AuthBrandTokens.DisabledBlue
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (busy) Brush.verticalGradient(listOf(AuthBrandTokens.DisabledBlue, AuthBrandTokens.DisabledBlue))
                    else Brush.verticalGradient(listOf(AuthBrandTokens.Blue, AuthBrandTokens.DarkBlue))
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = label,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(12.dp))
                Icon(imageVector = icon, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
internal fun AccountOptionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        color = if (selected) AuthBrandTokens.Blue else Color.White,
        shape = CircleShape,
        border = if (selected) null else BorderStroke(1.dp, AuthBrandTokens.Border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else AuthBrandTokens.Navy,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = if (selected) Color.White else AuthBrandTokens.Navy,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun EmailAuthProviderNoticeCard(
    email: String,
    primaryActionLabel: String,
    onContinueWithGoogle: () -> Unit
) {
    Surface(
        color = AuthBrandTokens.Pale,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AuthBrandTokens.Border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_provider_notice")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "Information de connexion",
                    tint = AuthBrandTokens.Blue
                )
                Text(
                    text = "Informations validées ($email)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AuthBrandTokens.Navy
                )
            }
            Text(
                text = "Finalisez votre accès sécurisé avec votre compte Google pour ouvrir immédiatement votre espace Pressing Pro.",
                style = MaterialTheme.typography.bodySmall,
                color = AuthBrandTokens.Navy.copy(alpha = 0.85f)
            )
            Button(
                onClick = onContinueWithGoogle,
                colors = ButtonDefaults.buttonColors(containerColor = AuthBrandTokens.Blue),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("notice_continue_google_button")
            ) {
                Text(primaryActionLabel, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
