package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.core.database.LaundryOrdersRepository
import com.example.core.database.PressingLocalDatabase
import com.example.core.design.OfflineSyncBanner
import com.example.core.design.PinLockOverlay
import com.example.core.design.isNetworkOffline
import com.example.core.design.yangoForwardEnter
import com.example.core.design.yangoForwardExit
import com.example.core.design.yangoPopEnter
import com.example.core.design.yangoPopExit
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.UserRole
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.PressingRoute
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.PrimaryNavDestination
import com.example.core.navigation.ScreenGroup
import com.example.core.navigation.ScreenId
import com.example.core.network.FirestoreLaundryOrderCloudGateway
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.example.feature.accounting.Group11AccountingRouter
import com.example.feature.admin.Group17AdminRouter
import com.example.feature.admin.MoreHubScreen
import com.example.feature.ai.Group16AiRouter
import com.example.feature.auth.AccessDeniedScreen
import com.example.feature.auth.Group01AuthSecurityRouter
import com.example.feature.auth.OnboardingScreen
import com.example.feature.auth.PressingYangoLoadingScreen
import com.example.feature.auth.RegistrationDraft
import com.example.feature.cash.Group10CashRouter
import com.example.feature.catalog.Group05CatalogRouter
import com.example.feature.company.Group02CompanyAgenciesRouter
import com.example.feature.customers.Group04CustomersRouter
import com.example.feature.dashboard.Group03DashboardRouter
import com.example.feature.delivery.Group09DeliveryRouter
import com.example.feature.inventory.Group12InventoryRouter
import com.example.feature.orders.Group06OrdersRouter
import com.example.feature.portal.Group15PortalRouter
import com.example.feature.printers.Group07PrintersRouter
import com.example.feature.reports.Group14ReportsRouter
import com.example.feature.services.LaundryServicesOrderScreen
import com.example.feature.services.OrdersViewModel
import com.example.feature.staff.Group13StaffRouter
import com.example.feature.workshop.Group08WorkshopRouter
import com.example.ui.theme.PressingProTheme
import com.example.ui.theme.pressingAnimDurationMs
import kotlinx.coroutines.launch

@Composable
fun PressingAppRoot(
    viewModel: PressingViewModel,
    userDisplayName: String,
    initialRegistrationDraft: RegistrationDraft? = null,
    ordersViewModel: OrdersViewModel? = null,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val pinUnlocked by viewModel.localPinUnlocked.collectAsStateWithLifecycle()
    val localSettings by viewModel.localSettings.collectAsStateWithLifecycle()

    val darkTheme = when (state.profile?.darkModePref) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    PressingProTheme(
        darkTheme = darkTheme,
        reducedMotionOverride = localSettings.reducedMotionOverride
    ) {
        val shellStage = when {
            state.isLoadingProfile -> "LOADING"
            state.activeTenantId.isBlank() && !state.isPlatformSuperAdmin -> "ONBOARDING"
            state.profile?.biometricLockEnabled == true && !pinUnlocked -> "PIN_LOCK"
            else -> "READY"
        }
        val stageAnimMs = pressingAnimDurationMs(240)
        AnimatedContent(
            targetState = shellStage,
            transitionSpec = {
                if (stageAnimMs <= 0) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (fadeIn(tween(stageAnimMs, easing = FastOutSlowInEasing)) +
                        scaleIn(tween(stageAnimMs, easing = FastOutSlowInEasing), initialScale = 0.98f)) togetherWith
                        fadeOut(tween((stageAnimMs * 0.75f).toInt()))
                }
            },
            label = "pressing_app_root_stage"
        ) { stage ->
            when (stage) {
                "LOADING" -> {
                    PressingYangoLoadingScreen(
                        title = "Pressing Pro",
                        statusSteps = listOf(
                            "Chargement de votre espace pressing…",
                            "Synchronisation de vos commandes…",
                            "Vérification des rôles et agences…",
                            "Préparation du tableau de bord…"
                        )
                    )
                }

                "ONBOARDING" -> {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                                OnboardingScreen(
                                    busy = busy,
                                    userDisplayName = state.profile?.displayName?.takeIf { it.isNotBlank() } ?: userDisplayName,
                                    initialCompanyName = initialRegistrationDraft?.companyName.orEmpty(),
                                    initialPhone = initialRegistrationDraft?.phone.orEmpty(),
                                    onSignOut = onSignOut,
                                    onCreatePressing = { c, a, addr, ph, tax, pref, delay, conf ->
                                        viewModel.createTenantOnboarding(c, a, addr, ph, tax, pref, delay, conf)
                                    }
                                )
                            }
                        }
                    }
                }

                "PIN_LOCK" -> {
                    PinLockOverlay(onUnlocked = { viewModel.setPinUnlocked(true) })
                }

                else -> {
                    PressingAuthenticatedShell(
                        state = state,
                        viewModel = viewModel,
                        ordersViewModel = ordersViewModel,
                        darkTheme = darkTheme,
                        snackbarHostState = snackbarHostState,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun PressingAuthenticatedShell(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    ordersViewModel: OrdersViewModel?,
    darkTheme: Boolean,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val snackbarScope = rememberCoroutineScope()
    val resolvedOrdersViewModel: OrdersViewModel = ordersViewModel ?: viewModel(
        key = "orders_${state.profile?.uid.orEmpty()}",
        factory = viewModelFactory {
            initializer {
                val localDb = PressingLocalDatabase.getInstance(context.applicationContext)
                val dbId = context.getString(R.string.firestore_database_id)
                val cloudGateway = FirestoreLaundryOrderCloudGateway(Firebase.firestore(dbId))
                OrdersViewModel(
                    repository = LaundryOrdersRepository(localDb.laundryOrderDao(), cloudGateway),
                    currentUserId = state.profile?.uid.orEmpty(),
                    userDisplayName = state.profile?.displayName.orEmpty(),
                    userEmail = state.profile?.email.orEmpty()
                )
            }
        }
    )
    val navController = rememberNavController()
    val currentRoleState = rememberUpdatedState(state.currentRole)
    val navigator = remember(navController) {
        AppNavigator(navController) { currentRoleState.value }
    }

    val dashboardScreen = PressingRoutes.dashboardScreenForRole(state.currentRole)
    val startDestination = remember(state.activeTenantId, state.currentRole) {
        PressingRoute.Screen(dashboardScreen).navRoute
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val routePattern = backStackEntry?.destination?.route
    val currentScreenId: ScreenId? = when (routePattern) {
        PressingRoute.MoreHub.navRoute,
        PressingRoute.LaundryServices.navRoute -> null
        else -> ScreenId.fromCode(backStackEntry?.arguments?.getString("screenId")) ?: dashboardScreen
    }

    val primaryDests = remember(state.currentRole, state.saasAdmin.rolePolicies, state.effectiveTenantModules) {
        PressingRoutes.primaryDestinationsFor(
            role = state.currentRole,
            rolePolicies = state.saasAdmin.rolePolicies,
            enabledTenantModules = state.effectiveTenantModules
        )
    }

    val selectedNavKey = when (routePattern) {
        PressingRoute.MoreHub.navRoute -> "more"
        PressingRoute.LaundryServices.navRoute -> null
        else -> when (currentScreenId) {
            dashboardScreen -> "dashboard"
            ScreenId.E052, ScreenId.E149 -> "orders"
            ScreenId.E054 -> "new_order"
            ScreenId.E081 -> "workshop"
            ScreenId.E103 -> "cash"
            ScreenId.E113 -> "accounting"
            ScreenId.E140 -> "reports"
            ScreenId.E163 -> "audit"
            ScreenId.E125 -> "inventory"
            ScreenId.E130 -> "purchases"
            ScreenId.E099 -> "deliveries"
            ScreenId.E088 -> "quality"
            ScreenId.E138 -> "machines"
            ScreenId.E082 -> "sorting"
            ScreenId.E087 -> "ironing"
            else -> null
        }
    }

    val isPrimaryScreen = when (routePattern) {
        PressingRoute.MoreHub.navRoute -> true
        PressingRoute.LaundryServices.navRoute -> false
        else -> selectedNavKey != null
    }

    val currentTitle = when (routePattern) {
        PressingRoute.MoreHub.navRoute -> "Menu"
        PressingRoute.LaundryServices.navRoute -> "Services & Commandes"
        else -> currentScreenId?.titleFr ?: "Pressing Pro"
    }

    val isOffline = context.isNetworkOffline()
    val pendingSyncCount = state.workflow.syncOps.count { it.state != "SYNCED" && it.state != "ERROR" } +
        state.workflow.localPhotos.count { it.uploadState != "SYNCED" && it.uploadState != "ERROR" } +
        state.workflow.drafts.size
    val failedSyncCount = state.workflow.syncOps.count { it.state == "ERROR" } +
        state.workflow.localPhotos.count { it.uploadState == "ERROR" }

    val isSelfContainedChrome = currentScreenId == ScreenId.E003
    val transitionMs = pressingAnimDurationMs(240)
    PressingAdaptiveChrome(
        showTopBar = !isPrimaryScreen && !isSelfContainedChrome,
        showBottomNav = !isSelfContainedChrome,
        title = currentTitle,
        canNavigateBack = navController.previousBackStackEntry != null,
        onNavigateBack = { navigator.back() },
        onNavigateHome = { navigator.home() },
        onOpenNotifications = { navigator.openScreen(ScreenId.E145) },
        agencies = state.accessibleAgencies.map { it.id to it.name },
        activeAgencyName = state.activeAgency?.name ?: "Agence",
        onSwitchAgency = { agencyId -> viewModel.switchActiveAgency(agencyId) },
        primaryDestinations = primaryDests,
        selectedNavKey = selectedNavKey,
        onSelectDestination = { dest -> navigator.open(dest.target, clearToRoot = true) },
        isOffline = isOffline,
        pendingSyncCount = pendingSyncCount,
        failedSyncCount = failedSyncCount,
        onOpenSyncQueue = { navigator.openScreen(ScreenId.E164) },
        snackbarHostState = snackbarHostState
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { yangoForwardEnter(transitionMs) },
            exitTransition = { yangoForwardExit(transitionMs) },
            popEnterTransition = { yangoPopEnter(transitionMs) },
            popExitTransition = { yangoPopExit(transitionMs) },
            modifier = Modifier.fillMaxSize()
        ) {
            composable(
                route = PressingRoute.SCREEN_PATTERN,
                arguments = listOf(
                    navArgument("screenId") { type = NavType.StringType },
                    navArgument("entityId") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = true
                    },
                    navArgument("secondaryId") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = true
                    }
                )
            ) { entry ->
                val screenIdArg = entry.arguments?.getString("screenId")
                val entityIdArg = entry.arguments?.getString("entityId")?.takeIf { it.isNotBlank() }
                val secondaryIdArg = entry.arguments?.getString("secondaryId")?.takeIf { it.isNotBlank() }
                val targetScreen = ScreenId.fromCode(screenIdArg) ?: dashboardScreen

                ScreenAuthorizationGate(
                    role = state.currentRole,
                    screenId = targetScreen,
                    rolePolicies = state.saasAdmin.rolePolicies,
                    enabledTenantModules = state.effectiveTenantModules,
                    onBackHome = { navigator.home() }
                ) {
                    ScreenGroupDispatcher(
                        screenId = targetScreen,
                        entityId = entityIdArg,
                        secondaryId = secondaryIdArg,
                        state = state,
                        viewModel = viewModel,
                        navigator = navigator,
                        onSignOut = onSignOut
                    )
                }
            }

            composable(PressingRoute.MoreHub.navRoute) {
                MoreHubScreen(
                    state = state,
                    isDarkTheme = darkTheme,
                    onToggleDarkTheme = { enabled ->
                        viewModel.setDarkModePref(if (enabled) "dark" else "light")
                    },
                    onLockNow = {
                        viewModel.setBiometricLockPref(true)
                        viewModel.setPinUnlocked(false)
                    },
                    navigator = navigator,
                    onSignOut = onSignOut
                )
            }

            composable(PressingRoute.LaundryServices.navRoute) {
                LaundryServicesOrderScreen(
                    viewModel = resolvedOrdersViewModel,
                    onFeedbackMessage = { message ->
                        snackbarScope.launch { snackbarHostState.showSnackbar(message) }
                    }
                )
            }
        }
    }
}

@Composable
fun ScreenAuthorizationGate(
    role: UserRole,
    screenId: ScreenId,
    rolePolicies: Map<UserRole, RoleAccessPolicy> = emptyMap(),
    enabledTenantModules: List<String> = emptyList(),
    onBackHome: () -> Unit,
    content: @Composable () -> Unit
) {
    if (!PressingRoutes.isAuthorizedForScreen(role, screenId, rolePolicies, enabledTenantModules)) {
        AccessDeniedScreen(
            screenTitle = screenId.titleFr,
            requiredRoleHint = PressingRoutes.denialReasonForScreen(role, screenId, rolePolicies, enabledTenantModules),
            onBackHome = onBackHome
        )
    } else {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PressingAdaptiveChrome(
    showTopBar: Boolean,
    showBottomNav: Boolean = true,
    title: String,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onOpenNotifications: () -> Unit,
    agencies: List<Pair<String, String>>,
    activeAgencyName: String,
    onSwitchAgency: (String) -> Unit,
    primaryDestinations: List<PrimaryNavDestination>,
    selectedNavKey: String?,
    onSelectDestination: (PrimaryNavDestination) -> Unit,
    isOffline: Boolean,
    pendingSyncCount: Int,
    failedSyncCount: Int,
    onOpenSyncQueue: () -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit
) {
    var agencyMenuExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (showTopBar) {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            title = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            navigationIcon = {
                                if (canNavigateBack) {
                                    IconButton(
                                        onClick = onNavigateBack,
                                        modifier = Modifier.testTag("topbar_back_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                                    }
                                }
                            },
                            actions = {
                                if (agencies.size > 1) {
                                    Box {
                                        TextButton(
                                            onClick = { agencyMenuExpanded = true },
                                            modifier = Modifier.widthIn(max = 124.dp)
                                        ) {
                                            Icon(Icons.Filled.Store, contentDescription = "Agence")
                                            Spacer(Modifier.width(4.dp))
                                            Text(activeAgencyName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        DropdownMenu(
                                            expanded = agencyMenuExpanded,
                                            onDismissRequest = { agencyMenuExpanded = false }
                                        ) {
                                            agencies.forEach { (id, name) ->
                                                DropdownMenuItem(
                                                    text = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                    onClick = {
                                                        agencyMenuExpanded = false
                                                        onSwitchAgency(id)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = onOpenNotifications) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                                }
                                IconButton(onClick = onNavigateHome) {
                                    Icon(Icons.Filled.Home, contentDescription = "Accueil")
                                }
                            }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            },
            bottomBar = {
                if (!useRail && showBottomNav) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.testTag("bottom_navigation_bar")
                        ) {
                            primaryDestinations.forEach { item ->
                                NavigationBarItem(
                                    selected = selectedNavKey == item.key,
                                    onClick = { onSelectDestination(item) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_${item.key}")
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
                if (useRail && showBottomNav) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.testTag("side_navigation_rail")
                    ) {
                        primaryDestinations.forEach { item ->
                            NavigationRailItem(
                                selected = selectedNavKey == item.key,
                                onClick = { onSelectDestination(item) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("rail_${item.key}")
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.widthIn(max = 920.dp)) {
                        OfflineSyncBanner(
                            isOffline = isOffline,
                            pendingCount = pendingSyncCount,
                            failedCount = failedSyncCount,
                            onOpenSyncQueue = onOpenSyncQueue
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenGroupDispatcher(
    screenId: ScreenId,
    entityId: String?,
    secondaryId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator,
    onSignOut: () -> Unit
) {
    when (screenId.group) {
        ScreenGroup.G01_AUTH -> Group01AuthSecurityRouter(screenId, state, viewModel, navigator, onSignOut)
        ScreenGroup.G02_COMPANY -> Group02CompanyAgenciesRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G03_DASHBOARDS -> Group03DashboardRouter(
            screenId = screenId,
            state = state,
            viewModel = viewModel,
            navigator = navigator,
            previewRoleArg = entityId
        ) { ord ->
            navigator.openScreen(ScreenId.E065, ord.id)
        }
        ScreenGroup.G04_CUSTOMERS -> Group04CustomersRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G05_CATALOG -> Group05CatalogRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G06_ORDERS -> Group06OrdersRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G07_PRINTING -> Group07PrintersRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G08_WORKSHOP -> Group08WorkshopRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G09_DELIVERY -> Group09DeliveryRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G10_CASH -> Group10CashRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G11_ACCOUNTING -> Group11AccountingRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G12_INVENTORY -> Group12InventoryRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G13_STAFF -> Group13StaffRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G14_REPORTS -> Group14ReportsRouter(screenId, state, navigator)
        ScreenGroup.G15_PORTAL -> Group15PortalRouter(screenId, entityId, state, viewModel, navigator)
        ScreenGroup.G16_AI -> Group16AiRouter(screenId, state, viewModel, navigator)
        ScreenGroup.G17_ADMIN -> Group17AdminRouter(screenId, state, viewModel, navigator)
    }
}
