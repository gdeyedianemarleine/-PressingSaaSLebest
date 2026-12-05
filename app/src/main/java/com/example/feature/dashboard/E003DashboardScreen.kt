package com.example.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.design.pressBounce
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.PressingRoute
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

enum class E003BottomTab(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val targetScreen: ScreenId?
) {
    HOME("home", "Accueil", Icons.Filled.Dashboard, null),
    ORDERS("orders", "Commandes", Icons.AutoMirrored.Filled.ReceiptLong, ScreenId.E052),
    WORKSHOP("workshop", "Atelier", Icons.Filled.LocalLaundryService, ScreenId.E081),
    STOCK("stock", "Stocks", Icons.Filled.Inventory2, ScreenId.E125),
    MORE("more", "Plus", Icons.Filled.GridView, null)
}

data class E003DashboardTile(
    val key: String,
    val title: String,
    val subtitle: String,
    val badge: String?,
    val icon: ImageVector,
    val accentColor: Color,
    val targetScreen: ScreenId
)

data class E003DashboardUiData(
    val companyName: String = "Pressing Pro",
    val agencyName: String = "",
    val roleLabel: String = "",
    val todayRevenueLabel: String = 0L.formatXof(),
    val todayOrdersCount: Int = 0,
    val activeWorkshopCount: Int = 0,
    val readyOrdersCount: Int = 0,
    val lowStockCount: Int = 0
)

@Composable
fun E003DashboardRouteScreen(
    state: PressingAppUiState,
    navigator: AppNavigator,
    canNavigateBack: Boolean = true
) {
    val lowStockCount = state.ops.stockItems.count { it.quantity <= it.minThreshold }
    val data = E003DashboardUiData(
        companyName = state.core.tenant?.name?.takeIf { it.isNotBlank() } ?: "Pressing Pro",
        agencyName = state.activeAgency?.name?.takeIf { it.isNotBlank() } ?: "",
        roleLabel = state.currentRole.labelFr,
        todayRevenueLabel = state.kpis.todayRevenueXof.formatXof(),
        todayOrdersCount = state.kpis.todayOrdersCount,
        activeWorkshopCount = state.kpis.inTreatmentCount,
        readyOrdersCount = state.kpis.readyCount,
        lowStockCount = lowStockCount
    )

    E003DashboardScreen(
        data = data,
        canNavigateBack = canNavigateBack,
        onNavigateBack = { navigator.back() },
        onOpenNotifications = { navigator.openScreen(ScreenId.E145) },
        onOpenProfile = { navigator.openScreen(ScreenId.E010) },
        onSelectFunction = { targetScreen -> navigator.openScreen(targetScreen) },
        onSelectBottomTab = { tab ->
            when (tab) {
                E003BottomTab.HOME -> Unit
                E003BottomTab.MORE -> navigator.open(PressingRoute.MoreHub)
                else -> tab.targetScreen?.let { navigator.openScreen(it) }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun E003DashboardScreen(
    data: E003DashboardUiData = E003DashboardUiData(),
    canNavigateBack: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onSelectFunction: (ScreenId) -> Unit = {},
    onSelectBottomTab: (E003BottomTab) -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(E003BottomTab.HOME) }

    val primaryFunctions = listOf(
        E003DashboardTile(
            key = "new_order",
            title = "Nouvelle commande",
            subtitle = "Dépôt, étiquetage & acompte",
            badge = null,
            icon = Icons.Filled.AddShoppingCart,
            accentColor = RoyalBlue,
            targetScreen = ScreenId.E054
        ),
        E003DashboardTile(
            key = "stock",
            title = "Gestion stock",
            subtitle = "Consommables & seuils",
            badge = if (data.lowStockCount > 0) "${data.lowStockCount} alerte(s)" else null,
            icon = Icons.Filled.Inventory2,
            accentColor = TurquoiseTealAccessible,
            targetScreen = ScreenId.E125
        ),
        E003DashboardTile(
            key = "orders",
            title = "Commandes",
            subtitle = "Suivi, délais & retraits",
            badge = if (data.todayOrdersCount > 0) "${data.todayOrdersCount} jour" else null,
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            accentColor = MidnightNavy,
            targetScreen = ScreenId.E052
        ),
        E003DashboardTile(
            key = "workshop",
            title = "Atelier",
            subtitle = "Tri, lavage, repassage, QC",
            badge = if (data.activeWorkshopCount > 0) "${data.activeWorkshopCount} actives" else null,
            icon = Icons.Filled.LocalLaundryService,
            accentColor = RoyalBlue,
            targetScreen = ScreenId.E081
        ),
        E003DashboardTile(
            key = "customers",
            title = "Clients & CRM",
            subtitle = "Fiches, fidélité & soldes",
            badge = null,
            icon = Icons.Filled.People,
            accentColor = TurquoiseTealAccessible,
            targetScreen = ScreenId.E036
        ),
        E003DashboardTile(
            key = "cash",
            title = "Caisse FCFA",
            subtitle = "Encaissements & clôture Z",
            badge = null,
            icon = Icons.Filled.Payments,
            accentColor = SuccessGreen,
            targetScreen = ScreenId.E103
        ),
        E003DashboardTile(
            key = "scanner",
            title = "Scanner QR",
            subtitle = "Recherche pièce / commande",
            badge = null,
            icon = Icons.Filled.QrCodeScanner,
            accentColor = WarningAmber,
            targetScreen = ScreenId.E070
        ),
        E003DashboardTile(
            key = "printers",
            title = "Imprimantes",
            subtitle = "Tickets 58/80mm & étiquettes",
            badge = null,
            icon = Icons.Filled.Print,
            accentColor = MidnightNavy,
            targetScreen = ScreenId.E072
        )
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("e003_dashboard_screen"),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Column(modifier = Modifier.testTag("e003_top_bar")) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            if (canNavigateBack) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier.testTag("e003_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                                }
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = data.companyName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = data.agencyName.ifBlank { "Tableau de bord" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("e003_notifications_button")
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                            }
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("e003_profile_button")
                            ) {
                                Icon(Icons.Filled.AccountCircle, contentDescription = "Profil utilisateur")
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.testTag("e003_bottom_nav")) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            E003BottomTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = {
                                        selectedTab = tab
                                        onSelectBottomTab(tab)
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("e003_nav_${tab.key}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.testTag("e003_side_rail")
                    ) {
                        E003BottomTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = {
                                    selectedTab = tab
                                    onSelectBottomTab(tab)
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("e003_rail_${tab.key}")
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            E003HeroSummaryCard(data = data)
                        }

                        item {
                            SectionHeader(
                                title = "Fonctions principales",
                                subtitle = "Accès rapide aux opérations du pressing"
                            )
                        }

                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("e003_primary_grid"),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                primaryFunctions.chunked(columns).forEach { rowTiles ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowTiles.forEach { tile ->
                                            E003FunctionTileCard(
                                                tile = tile,
                                                onClick = { onSelectFunction(tile.targetScreen) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(columns - rowTiles.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun E003HeroSummaryCard(data: E003DashboardUiData) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("e003_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(MidnightNavy, RoyalBlue)))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tableau de bord",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (data.agencyName.isNotBlank()) "${data.companyName} • ${data.agencyName}" else data.companyName,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (data.roleLabel.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = TurquoiseTeal,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = data.roleLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chiffre d'affaires du jour",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = data.todayRevenueLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${data.readyOrdersCount} prête(s)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun E003FunctionTileCard(
    tile: E003DashboardTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 128.dp)
            .pressBounce()
            .testTag("e003_tile_${tile.key}")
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
                Surface(
                    color = tile.accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = tile.accentColor,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(22.dp)
                    )
                }
                if (!tile.badge.isNullOrBlank()) {
                    Spacer(Modifier.width(6.dp))
                    StatusChip(label = tile.badge, color = tile.accentColor)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
