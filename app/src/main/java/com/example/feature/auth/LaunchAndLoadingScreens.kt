package com.example.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.design.YangoKineticProgressBar
import com.example.core.design.YangoPulseRadarCanvas
import com.example.core.design.YangoShimmerBar
import com.example.ui.theme.LocalReducedMotion
import kotlinx.coroutines.delay

private val LaunchDeepStart = Color(0xFF06132E)
private val LaunchMidBlue = Color(0xFF0A2E6E)
private val LaunchTealGlow = Color(0xFF0D7D8C)
private val LaunchSkyAccent = Color(0xFF38BDF8)
private val LaunchMintAccent = Color(0xFF2DD4BF)

private val DefaultLoadingSteps = listOf(
    "Connexion sécurisée au cloud…",
    "Synchronisation de vos commandes…",
    "Chargement du catalogue 216 modèles…",
    "Préparation de votre tableau de bord…"
)

/**
 * Full-bleed Yango-inspired animated launch splash screen with concentric radar pulse,
 * spring-animated emblem pop, kinetic wordmark reveal, and fluid bottom progress track.
 */
@Composable
fun PressingLaunchSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    minDurationMs: Long = 1750L
) {
    val reduced = LocalReducedMotion.current
    val logoScale = remember { Animatable(if (reduced) 1f else 0.52f) }
    val logoAlpha = remember { Animatable(if (reduced) 1f else 0f) }
    val progressAnim = remember { Animatable(if (reduced) 1f else 0f) }
    var showWordmark by remember { mutableStateOf(reduced) }
    var showTagline by remember { mutableStateOf(reduced) }
    var phaseText by remember { mutableStateOf("Initialisation de Pressing Pro…") }

    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val ambientDrift by infinite.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_drift"
    )

    LaunchedEffect(reduced, minDurationMs) {
        if (minDurationMs <= 0L) {
            onFinished()
            return@LaunchedEffect
        }
        if (reduced) {
            delay(minDurationMs.coerceAtMost(220L))
            onFinished()
            return@LaunchedEffect
        }

        // Phase 1: Emblem spring entrance
        logoAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.58f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        showWordmark = true
        progressAnim.animateTo(0.45f, tween(380, easing = FastOutSlowInEasing))

        // Phase 2: Tagline + status transition
        showTagline = true
        phaseText = "Chargement de l'espace pressing…"
        progressAnim.animateTo(0.84f, tween(480, easing = FastOutSlowInEasing))

        // Phase 3: Final glide to 100%
        phaseText = "Prêt !"
        progressAnim.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        delay(160L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LaunchDeepStart, LaunchMidBlue, Color(0xFF07234D))
                )
            )
            .testTag("launch_splash_screen")
    ) {
        // Ambient luminous orbs (Yango-style atmospheric depth)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val drift = if (reduced) 0f else ambientDrift
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LaunchSkyAccent.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.18f + drift, size.height * 0.22f),
                    radius = size.minDimension * 0.58f
                ),
                radius = size.minDimension * 0.58f,
                center = Offset(size.width * 0.18f + drift, size.height * 0.22f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LaunchTealGlow.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.85f - drift, size.height * 0.74f),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.85f - drift, size.height * 0.74f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            // Center emblem + concentric radar pulse
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(230.dp)
                ) {
                    YangoPulseRadarCanvas(
                        modifier = Modifier.fillMaxSize(),
                        ringColor = LaunchSkyAccent,
                        orbitAccent = LaunchMintAccent,
                        showOrbitDot = true
                    )
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Color.White,
                        shadowElevation = 14.dp,
                        border = BorderStroke(2.5.dp, LaunchSkyAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .size(98.dp)
                            .graphicsLayer {
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                                alpha = logoAlpha.value
                            }
                            .testTag("launch_splash_logo")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pressing_logo_1796124498388),
                            contentDescription = "Logo Pressing Pro",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(28.dp))
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showWordmark,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(320)) { 26 },
                    exit = fadeOut()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PRESSING PRO",
                            color = Color.White,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.4.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        AnimatedVisibility(
                            visible = showTagline,
                            enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { 18 },
                            exit = fadeOut()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Text(
                                    text = "Votre pressing nouvelle génération",
                                    color = Color(0xFFE0F2FE),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Yango-style kinetic progress track
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YangoKineticProgressBar(
                    progress = progressAnim.value,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    accentStart = LaunchSkyAccent,
                    accentEnd = LaunchMintAccent,
                    height = 6.dp,
                    modifier = Modifier.testTag("launch_splash_progress")
                )
                AnimatedContent(
                    targetState = phaseText,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(180)) { 10 }) togetherWith
                            (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -10 })
                    },
                    label = "splash_status_text"
                ) { caption ->
                    Text(
                        text = caption,
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Yango-style branded loading screen used while loading tenant profile, authenticating,
 * or syncing workspace data. Features pulsing radar waves, rotating status messages,
 * kinetic ribbon bar, and bottom shimmer skeleton preview card.
 */
@Composable
fun PressingYangoLoadingScreen(
    modifier: Modifier = Modifier,
    title: String = "Pressing Pro",
    statusSteps: List<String> = DefaultLoadingSteps,
    showSkeletonCard: Boolean = true
) {
    val reduced = LocalReducedMotion.current
    val safeSteps = statusSteps.ifEmpty { DefaultLoadingSteps }
    var activeStepIndex by remember(safeSteps) { mutableIntStateOf(0) }

    val infinite = rememberInfiniteTransition(label = "yango_loading_pulse")
    val badgePulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_breath"
    )

    LaunchedEffect(safeSteps, reduced) {
        if (safeSteps.size <= 1 || reduced) return@LaunchedEffect
        while (true) {
            delay(1650L)
            activeStepIndex = (activeStepIndex + 1) % safeSteps.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LaunchDeepStart, LaunchMidBlue, Color(0xFF082046))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .testTag("yango_loading_screen")
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(12.dp))

            // Radar pulse centerpiece + rotating status pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(204.dp)
                ) {
                    YangoPulseRadarCanvas(
                        modifier = Modifier.fillMaxSize(),
                        ringColor = LaunchSkyAccent,
                        orbitAccent = LaunchMintAccent,
                        showOrbitDot = true
                    )
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 10.dp,
                        border = BorderStroke(2.dp, LaunchMintAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .size(78.dp)
                            .graphicsLayer {
                                val s = if (reduced) 1f else badgePulse
                                scaleX = s
                                scaleY = s
                            }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pressing_logo_1796124498388),
                            contentDescription = "Chargement $title",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                }

                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    AnimatedContent(
                        targetState = safeSteps[activeStepIndex.coerceIn(0, safeSteps.lastIndex)],
                        transitionSpec = {
                            if (reduced) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                (fadeIn(tween(240)) + slideInVertically(tween(260)) { 18 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -18 })
                            }
                        },
                        label = "yango_loading_ticker"
                    ) { status ->
                        Text(
                            text = status,
                            color = Color(0xFFE0F2FE),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                                .testTag("yango_loading_status")
                        )
                    }
                }

                YangoKineticProgressBar(
                    progress = null,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    accentStart = LaunchSkyAccent,
                    accentEnd = LaunchMintAccent,
                    height = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .testTag("yango_loading_bar")
                )
            }

            // Bottom Yango-like preview skeleton sheet
            if (showSkeletonCard) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            YangoShimmerBar(
                                modifier = Modifier.size(44.dp),
                                cornerRadius = 12.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                YangoShimmerBar(
                                    modifier = Modifier
                                        .fillMaxWidth(0.68f)
                                        .height(12.dp)
                                )
                                YangoShimmerBar(
                                    modifier = Modifier
                                        .fillMaxWidth(0.45f)
                                        .height(10.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            YangoShimmerBar(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                cornerRadius = 14.dp
                            )
                            YangoShimmerBar(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                cornerRadius = 14.dp
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
