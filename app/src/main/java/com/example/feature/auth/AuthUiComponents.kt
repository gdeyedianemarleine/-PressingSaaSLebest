package com.example.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.core.design.GarmentGalleryRegistry
import com.example.core.design.GarmentVectorIllustration
import com.example.core.design.YangoPulseRadarCanvas
import com.example.core.design.pressBounce
import com.example.ui.theme.LocalReducedMotion
import kotlinx.coroutines.launch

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
    val badge: String,
    val title: String,
    val subtitle: String,
    val accentColor: Color
)

private val WelcomeSlides = listOf(
    WelcomeSlide(
        badge = "GESTION TOUT-EN-UN",
        title = "Gérez votre pressing\nen toute fluidité",
        subtitle = "Clients, commandes, lavage, repassage,\ncaisse et comptabilité SYSCOHADA.",
        accentColor = Color(0xFF38BDF8)
    ),
    WelcomeSlide(
        badge = "216 MODÈLES INTÉGRÉS",
        title = "Catalogue visuel\n& suivi pièce par pièce",
        subtitle = "Galerie de 216 vêtements intégrés, photos avant/après,\nétiquettes thermiques et alertes atelier.",
        accentColor = Color(0xFF2DD4BF)
    ),
    WelcomeSlide(
        badge = "FCFA & MOBILE MONEY",
        title = "Encaissements rapides\nau comptoir",
        subtitle = "Espèces, Wave, Orange Money, MTN Money\net clôture journalière de caisse sécurisée.",
        accentColor = Color(0xFFFBBF24)
    ),
    WelcomeSlide(
        badge = "CLOUD & HORS-LIGNE",
        title = "Pilotage multi-agences\nsynchronisé en direct",
        subtitle = "Travaillez sans coupure même hors réseau,\navec rôles stricts et tableaux de bord dédiés.",
        accentColor = Color(0xFF818CF8)
    )
)

private const val ONBOARDING_SLIDE_DURATION_MS = 4200

@Composable
internal fun WelcomeAuthScreen(
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit
) {
    val reduced = LocalReducedMotion.current
    val pagerState = rememberPagerState(initialPage = 0) { WelcomeSlides.size }
    val scope = rememberCoroutineScope()
    var isAutoPlayPaused by remember { mutableStateOf(false) }
    var showOverviewDialog by remember { mutableStateOf(false) }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val storyProgress = remember { Animatable(if (reduced) 1f else 0f) }

    // Automatic Yango/Stories-style slide progression
    LaunchedEffect(pagerState.currentPage, isAutoPlayPaused, isDragged, reduced) {
        if (reduced) {
            storyProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (isAutoPlayPaused || isDragged) {
            return@LaunchedEffect
        }
        storyProgress.snapTo(0f)
        storyProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = ONBOARDING_SLIDE_DURATION_MS,
                easing = LinearEasing
            )
        )
        val nextPage = (pagerState.currentPage + 1) % WelcomeSlides.size
        pagerState.animateScrollToPage(
            page = nextPage,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }

    val activeSlide = pagerState.currentPage.coerceIn(0, WelcomeSlides.lastIndex)
    val slide = WelcomeSlides[activeSlide]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF061636),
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
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.86f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("onboarding_pager")
                        ) { page ->
                            OnboardingHeroSlideScene(
                                page = page,
                                isActive = page == activeSlide,
                                reducedMotion = reduced
                            )
                        }
                        OnboardingStoryProgressRow(
                            pageCount = WelcomeSlides.size,
                            activePage = activeSlide,
                            activeProgress = storyProgress.value,
                            onSelectPage = { idx ->
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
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
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AutoPlayControlPill(
                            paused = isAutoPlayPaused,
                            onToggle = { isAutoPlayPaused = !isAutoPlayPaused }
                        )
                        Spacer(Modifier.width(8.dp))
                        LanguageBadge()
                    }
                    Spacer(Modifier.height(16.dp))
                    WelcomeActionContent(
                        slide = slide,
                        activeSlide = activeSlide,
                        onSelectSlide = { idx ->
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        },
                        onOpenLogin = onOpenLogin,
                        onOpenRegister = onOpenRegister,
                        onOpenInfo = { showOverviewDialog = true }
                    )
                }
            }
        } else {
            val heroHeight = (maxHeight * 0.46f).coerceIn(265.dp, 420.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("onboarding_pager")
                    ) { page ->
                        OnboardingHeroSlideScene(
                            page = page,
                            isActive = page == activeSlide,
                            reducedMotion = reduced
                        )
                    }

                    // Top story progress bars + pause & language controls
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x8806132E), Color.Transparent)
                                )
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OnboardingStoryProgressRow(
                            pageCount = WelcomeSlides.size,
                            activePage = activeSlide,
                            activeProgress = storyProgress.value,
                            onSelectPage = { idx ->
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x9906132E),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_pressing_logo_1796124498388),
                                        contentDescription = "Pressing Pro",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "Pressing Pro",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AutoPlayControlPill(
                                    paused = isAutoPlayPaused,
                                    onToggle = { isAutoPlayPaused = !isAutoPlayPaused }
                                )
                                LanguageBadge()
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WelcomeActionContent(
                        slide = slide,
                        activeSlide = activeSlide,
                        onSelectSlide = { idx ->
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        },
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
                    "Centralisez vos clients, réceptions, galerie de 216 modèles de vêtements, " +
                        "étiquettes thermiques, suivi atelier, caisse FCFA, livraisons, stocks et comptabilité SYSCOHADA."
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
private fun OnboardingStoryProgressRow(
    pageCount: Int,
    activePage: Int,
    activeProgress: Float,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val fill = when {
                index < activePage -> 1f
                index == activePage -> activeProgress.coerceIn(0f, 1f)
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(22.dp)
                    .clickable(
                        role = Role.Tab,
                        onClickLabel = "Étape ${index + 1}"
                    ) { onSelectPage(index) }
                    .testTag("onboarding_story_bar_$index"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoPlayControlPill(
    paused: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = Color(0x9906132E),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        modifier = Modifier
            .defaultMinSize(minWidth = 36.dp, minHeight = 36.dp)
            .testTag("onboarding_autoplay_toggle")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription = if (paused) "Reprendre le défilement" else "Mettre en pause le défilement",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun OnboardingHeroSlideScene(
    page: Int,
    isActive: Boolean,
    reducedMotion: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "onboarding_slide_$page")
    val floatDelta by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "slide_float"
    )
    val kenBurnsScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns"
    )
    val bob = if (reducedMotion || !isActive) 0f else floatDelta

    when (page) {
        0 -> {
            // Slide 0: Ken-Burns hero photography + floating status badges
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.welcome_hero_1796290034900),
                    contentDescription = "Logo Pressing Pro et intérieur du pressing",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = if (reducedMotion || !isActive) 1f else kenBurnsScale
                            scaleX = s
                            scaleY = s
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x3306132E), Color.Transparent, Color(0xBB061636))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .offset(y = bob.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroFloatingBadge(icon = Icons.Filled.Verified, label = "Atelier 360°", accent = Color(0xFF38BDF8))
                    HeroFloatingBadge(icon = Icons.Filled.AutoAwesome, label = "IA & Photos", accent = Color(0xFF2DD4BF))
                }
            }
        }
        1 -> {
            // Slide 1: Live animated 216-model garment showcase cards
            val sampleAssets = remember {
                listOfNotNull(
                    GarmentGalleryRegistry.byId("trad_boubou_blanc_or"),
                    GarmentGalleryRegistry.byId("costumes_2pieces_marine"),
                    GarmentGalleryRegistry.byId("robes_soiree_emeraude")
                ).ifEmpty { GarmentGalleryRegistry.allAssets.take(3) }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0A2342), Color(0xFF0F4C81), Color(0xFF0D7D8C))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                YangoPulseRadarCanvas(
                    modifier = Modifier.size(260.dp),
                    ringColor = Color(0xFF5EEAD4),
                    orbitAccent = Color(0xFF38BDF8),
                    showOrbitDot = !reducedMotion
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 42.dp, start = 16.dp, end = 16.dp)
                ) {
                    sampleAssets.forEachIndexed { idx, asset ->
                        val cardShift = when (idx) {
                            1 -> (-12f - bob * 0.8f)
                            else -> (8f + bob * 0.8f)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .size(if (idx == 1) 96.dp else 78.dp)
                                .offset(y = cardShift.dp)
                        ) {
                            Box(modifier = Modifier.padding(6.dp)) {
                                GarmentVectorIllustration(
                                    asset = asset,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                ) {
                    HeroFloatingBadge(
                        icon = Icons.Filled.Collections,
                        label = "Galerie ${GarmentGalleryRegistry.allAssets.size} modèles + Photo",
                        accent = Color(0xFF2DD4BF)
                    )
                }
            }
        }
        2 -> {
            // Slide 2: Fast FCFA & Mobile Money animated payment chips
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF081B38), Color(0xFF103E78), Color(0xFF0D5B9E))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                YangoPulseRadarCanvas(
                    modifier = Modifier.size(250.dp),
                    ringColor = Color(0xFFFBBF24),
                    orbitAccent = Color(0xFF38BDF8),
                    showOrbitDot = !reducedMotion
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .padding(top = 48.dp, start = 20.dp, end = 20.dp)
                        .offset(y = (bob * 0.7f).dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ENCAISSEMENT INSTANTANÉ",
                                color = Color(0xFFFDE68A),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "12 500 FCFA",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroFloatingBadge(icon = Icons.Filled.Payments, label = "Wave", accent = Color(0xFF38BDF8))
                        HeroFloatingBadge(icon = Icons.Filled.Payments, label = "Orange", accent = Color(0xFFFB923C))
                        HeroFloatingBadge(icon = Icons.Filled.Payments, label = "Espèces", accent = Color(0xFF4ADE80))
                    }
                }
            }
        }
        else -> {
            // Slide 3: Multi-agency radar sync scene
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF09152E), Color(0xFF15346B), Color(0xFF1D4ED8))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                YangoPulseRadarCanvas(
                    modifier = Modifier.size(260.dp),
                    ringColor = Color(0xFF93C5FD),
                    orbitAccent = Color(0xFF2DD4BF),
                    showOrbitDot = !reducedMotion
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .padding(top = 44.dp)
                        .offset(y = (-bob * 0.7f).dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(66.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = "Synchronisation Cloud",
                                tint = AuthBrandTokens.Blue,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroFloatingBadge(icon = Icons.Filled.Store, label = "Multi-agences", accent = Color(0xFF93C5FD))
                        HeroFloatingBadge(icon = Icons.Filled.Verified, label = "Mode hors-ligne", accent = Color(0xFF2DD4BF))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroFloatingBadge(
    icon: ImageVector,
    label: String,
    accent: Color
) {
    Surface(
        shape = CircleShape,
        color = Color(0xCC06132E),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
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
    val reduced = LocalReducedMotion.current
    AnimatedContent(
        targetState = slide,
        transitionSpec = {
            if (reduced) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                    (fadeOut(tween(180)) +
                        slideOutHorizontally(tween(200)) { -it / 8 })
            }
        },
        label = "welcome_slide_copy"
    ) { current ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = current.accentColor.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, current.accentColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = current.badge,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = current.title,
                fontSize = 28.sp,
                lineHeight = 33.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = current.subtitle,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        WelcomeSlides.indices.forEach { index ->
            val selected = index == activeSlide
            val pillWidth by animateDpAsState(
                targetValue = if (selected) 26.dp else 9.dp,
                animationSpec = tween(durationMillis = if (reduced) 0 else 240, easing = FastOutSlowInEasing),
                label = "onboarding_dot_width_$index"
            )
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
                        .size(width = pillWidth, height = 9.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (selected) 1f else 0.36f))
                )
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    Button(
        onClick = onOpenLogin,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .pressBounce()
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
            .pressBounce()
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
    helperText: String? = null,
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
        supportingText = when {
            errorText != null -> {
                {
                    Text(
                        text = errorText,
                        modifier = if (errorTag != null) Modifier.testTag(errorTag) else Modifier
                    )
                }
            }
            !helperText.isNullOrBlank() -> {
                {
                    Text(
                        text = helperText,
                        color = AuthBrandTokens.Navy.copy(alpha = 0.68f),
                        fontSize = 12.sp
                    )
                }
            }
            else -> null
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
