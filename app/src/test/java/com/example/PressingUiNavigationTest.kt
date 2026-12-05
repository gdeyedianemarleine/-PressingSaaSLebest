package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.LocalAppPreferences
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.model.AppPermission
import com.example.core.model.CatalogItem
import com.example.core.model.Customer
import com.example.core.model.FeatureModule
import com.example.core.model.Garment
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.Payment
import com.example.core.model.PaymentStatus
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.SaasSubscriptionPlan
import com.example.core.model.Tenant
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.ScreenId
import com.example.core.network.ExternalChannelLauncher
import com.example.core.printer.ThermalPrinterEngine
import com.example.core.security.RbacGuard
import com.example.feature.admin.AddCustomFeatureForm
import com.example.feature.admin.SuperAdminSaasDashboardScreen
import com.example.feature.auth.AuthInputValidator
import com.example.feature.auth.AuthScreen
import com.example.feature.auth.OnboardingScreen
import com.example.feature.auth.PasswordStrength
import com.example.feature.auth.PressingLaunchSplashScreen
import com.example.feature.auth.PressingYangoLoadingScreen
import com.example.feature.auth.RegistrationAccountType
import com.example.feature.auth.RegistrationDraft
import com.example.feature.catalog.CatalogServicesHubScreen
import com.example.feature.catalog.GarmentDraftSubmission
import com.example.feature.catalog.GarmentPriceEditorForm
import com.example.feature.dashboard.E003BottomTab
import com.example.feature.dashboard.E003DashboardScreen
import com.example.feature.dashboard.E003DashboardUiData
import com.example.feature.delivery.HandoverProofContent
import com.example.feature.orders.CounterOrderScreenContent
import com.example.feature.orders.CounterOrderSubmission
import com.example.feature.orders.PhotoCaptureStationContent
import com.example.feature.orders.UniversalScannerScreen
import com.example.feature.reports.SalesReportsScreen
import com.example.ui.AiUiState
import com.example.ui.CoreTenantBundle
import com.example.ui.FinanceBundle
import com.example.ui.OrdersWorkshopBundle
import com.example.ui.PressingAdaptiveChrome
import com.example.ui.PressingAppUiState
import com.example.ui.SaasAdminBundle
import com.example.ui.ScreenAuthorizationGate
import com.example.ui.theme.PressingProTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PressingUiNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `phone width renders NavigationBar and hides workshop tab for CLIENT role`() {
        val clientDests = PressingRoutes.primaryDestinationsFor(UserRole.CLIENT)
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                PressingAdaptiveChrome(
                    showTopBar = false,
                    title = "Accueil client",
                    canNavigateBack = false,
                    onNavigateBack = {},
                    onNavigateHome = {},
                    onOpenNotifications = {},
                    agencies = listOf("ag1" to "Cocody"),
                    activeAgencyName = "Cocody",
                    onSwitchAgency = {},
                    primaryDestinations = clientDests,
                    selectedNavKey = "dashboard",
                    onSelectDestination = {},
                    isOffline = false,
                    pendingSyncCount = 0,
                    failedSyncCount = 0,
                    onOpenSyncQueue = {},
                    snackbarHostState = remember { SnackbarHostState() }
                ) {
                    Text("Portail Client E033")
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bottom_navigation_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_dashboard").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_orders").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_more").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_workshop").assertDoesNotExist()
        composeRule.onNodeWithTag("side_navigation_rail").assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w900dp-h900dp")
    fun `tablet width renders NavigationRail and offline sync banner when pending`() {
        val ownerDests = PressingRoutes.primaryDestinationsFor(UserRole.OWNER)
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                PressingAdaptiveChrome(
                    showTopBar = true,
                    title = "E054 • Nouvelle commande",
                    canNavigateBack = true,
                    onNavigateBack = {},
                    onNavigateHome = {},
                    onOpenNotifications = {},
                    agencies = listOf("ag1" to "Cocody", "ag2" to "Plateau"),
                    activeAgencyName = "Cocody",
                    onSwitchAgency = {},
                    primaryDestinations = ownerDests,
                    selectedNavKey = "new_order",
                    onSelectDestination = {},
                    isOffline = true,
                    pendingSyncCount = 2,
                    failedSyncCount = 0,
                    onOpenSyncQueue = {},
                    snackbarHostState = remember { SnackbarHostState() }
                ) {
                    Text("Contenu tablette")
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("side_navigation_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("rail_dashboard").assertIsDisplayed()
        composeRule.onNodeWithTag("rail_workshop").assertIsDisplayed()
        composeRule.onNodeWithTag("offline_sync_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("topbar_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_navigation_bar").assertDoesNotExist()
    }

    @Test
    fun `authorization gate displays AccessDeniedScreen for unauthorized role`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                ScreenAuthorizationGate(
                    role = UserRole.CLIENT,
                    screenId = ScreenId.E112,
                    onBackHome = {}
                ) {
                    Text("Contenu comptable sensible")
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("access_denied_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Contenu comptable sensible").assertDoesNotExist()
    }

    @Test
    fun `authorization gate allows authorized role to view screen content`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                ScreenAuthorizationGate(
                    role = UserRole.ACCOUNTANT,
                    screenId = ScreenId.E112,
                    onBackHome = {}
                ) {
                    Text("Plan comptable SYSCOHADA")
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Plan comptable SYSCOHADA").assertIsDisplayed()
        composeRule.onNodeWithTag("access_denied_screen").assertDoesNotExist()
    }

    @Test
    fun `catalog thumbnail renders garment photo with accessible content description in dark theme`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = true, reducedMotionOverride = true) {
                GarmentCatalogThumbnail(articleName = "Boubou", category = "Traditionnel")
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Photo catalogue Boubou").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `auth screen starts on welcome and navigates to login and registration`() {
        var loginClicked = false
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AuthScreen(
                    isLoading = false,
                    errorMessage = null,
                    onGoogleSignIn = { loginClicked = true },
                    onGoogleRegister = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_welcome_auth").assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_login_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(loginClicked)

        composeRule.onNodeWithTag("switch_to_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("register_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("google_register_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `auth registration validates inputs and emits populated RegistrationDraft`() {
        var submittedDraft: RegistrationDraft? = null
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AuthScreen(
                    isLoading = false,
                    errorMessage = null,
                    onGoogleSignIn = {},
                    onGoogleRegister = { submittedDraft = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Empty name blocks submission
        composeRule.onNodeWithTag("google_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("register_error_text").performScrollTo().assertIsDisplayed()
        assertNull(submittedDraft)

        // Fill fields without accepting terms -> still blocked
        composeRule.onNodeWithTag("register_name_input").performScrollTo().performTextInput("Awa Koné")
        composeRule.onNodeWithTag("register_company_input").performScrollTo().performTextInput("Pressing Étoile Cocody")
        composeRule.onNodeWithTag("register_phone_input").performScrollTo().performTextInput("+225 07 01 02 03 04")
        composeRule.onNodeWithTag("google_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("register_error_text").performScrollTo().assertIsDisplayed()
        assertNull(submittedDraft)

        // Accept terms and submit -> succeeds with full RegistrationDraft
        composeRule.onNodeWithTag("register_terms_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("google_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertNotNull(submittedDraft)
        assertEquals("Awa Koné", submittedDraft?.fullName)
        assertEquals("Pressing Étoile Cocody", submittedDraft?.companyName)
        assertEquals("+225 07 01 02 03 04", submittedDraft?.phone)
        assertEquals(RegistrationAccountType.OWNER, submittedDraft?.accountType)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `onboarding screen prefills company name from registration draft`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                OnboardingScreen(
                    busy = false,
                    userDisplayName = "Awa Koné",
                    initialCompanyName = "Pressing Étoile Cocody",
                    initialPhone = "+225 07 01 02 03 04",
                    onSignOut = {},
                    onCreatePressing = { _, _, _, _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_company_input")
            .assertIsDisplayed()
            .assertTextContains("Pressing Étoile Cocody")
    }

    @Test
    fun `local app preferences persist TCP and Bluetooth thermal printer configuration`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LocalAppPreferences(context)
        prefs.savePrinterConfig(
            host = "192.168.1.88",
            port = 9100,
            paperWidthMm = 80,
            bluetoothMac = "AA:BB:CC:DD:EE:FF",
            bluetoothName = "Xprinter XP-P300"
        )
        val reloaded = LocalAppPreferences(context).state.value
        assertEquals("192.168.1.88", reloaded.printerHost)
        assertEquals(9100, reloaded.printerPort)
        assertEquals(80, reloaded.paperWidthMm)
        assertEquals("AA:BB:CC:DD:EE:FF", reloaded.bluetoothPrinterMac)
        assertEquals("Xprinter XP-P300", reloaded.bluetoothPrinterName)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `photo capture station renders CameraX viewfinder permission gate and disables save without photo`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                PhotoCaptureStationContent(
                    entityId = "ord_42",
                    localPhotoCount = 2,
                    onSavePhoto = { _, _, _, _, _ -> },
                    onOpenGallery = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("camera_x_viewfinder").assertIsDisplayed()
        composeRule.onNodeWithTag("camera_permission_button").assertIsDisplayed()
        composeRule.onNodeWithTag("save_local_photo_button").assertIsNotEnabled()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `universal scanner matches orders and garments from scanned or typed code`() {
        val sampleState = PressingAppUiState(
            workflow = OrdersWorkshopBundle(
                orders = listOf(
                    Order(id = "ord42", number = "PP-0042", customerName = "Bamba Issa", customerPhone = "0700112233")
                ),
                garments = listOf(
                    Garment(id = "gar42", orderId = "ord42", orderNumber = "PP-0042", code = "PP-0042-P01", articleName = "Costume")
                )
            )
        )
        composeRule.setContent {
            val navController = rememberNavController()
            val navigator = remember(navController) { AppNavigator(navController) { UserRole.OWNER } }
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                UniversalScannerScreen(
                    state = sampleState,
                    navigator = navigator,
                    onScanBitmap = null
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("camera_x_viewfinder").assertIsDisplayed()
        composeRule.onNodeWithTag("universal_scanner_input").performTextInput("PP-0042")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scanner_order_match_ord42").assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_garment_match_gar42").assertIsDisplayed()
    }

    @Test
    fun `auth input validator enforces email format, password complexity, and confirmation match`() {
        assertNotNull(AuthInputValidator.validateEmail("bad-email"))
        assertNull(AuthInputValidator.validateEmail("direction@pressing-etoile.ci"))

        assertNotNull(AuthInputValidator.validateRegistrationPassword("short1A"))
        assertNotNull(AuthInputValidator.validateRegistrationPassword("alllowercase1"))
        assertNotNull(AuthInputValidator.validateRegistrationPassword("NoDigitsHere"))
        assertNull(AuthInputValidator.validateRegistrationPassword("Pressing2026!"))
        assertEquals(PasswordStrength.STRONG, AuthInputValidator.passwordStrength("Pressing2026!"))

        assertNotNull(AuthInputValidator.validateConfirmPassword("Pressing2026!", "Different2026!"))
        assertNull(AuthInputValidator.validateConfirmPassword("Pressing2026!", "Pressing2026!"))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `E001 login validates email and password inputs and offers Google handoff when valid`() {
        var googleTriggered = false
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AuthScreen(
                    isLoading = false,
                    errorMessage = null,
                    onGoogleSignIn = { googleTriggered = true },
                    onGoogleRegister = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_login_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_e001_login").assertIsDisplayed()

        // Invalid email and short password show inline errors
        composeRule.onNodeWithTag("login_email_input").performScrollTo().performTextInput("invalid")
        composeRule.onNodeWithTag("login_password_input").performScrollTo().performTextInput("123")
        composeRule.onNodeWithTag("login_email_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_email_input").performScrollTo()
        composeRule.onNodeWithTag("login_email_error", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("login_password_input").performScrollTo()
        composeRule.onNodeWithTag("login_password_error", useUnmergedTree = true).assertIsDisplayed()

        // Fix inputs -> shows Firebase provider notice with working Google Sign-In button
        composeRule.onNodeWithTag("login_email_input").performScrollTo().performTextReplacement("direction@pressing.ci")
        composeRule.onNodeWithTag("login_password_input").performScrollTo().performTextReplacement("Pressing2026")
        composeRule.onNodeWithTag("login_email_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_provider_notice").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("notice_continue_google_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(googleTriggered)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `E002 registration validates email, password strength, and confirmation match`() {
        var registeredDraft: RegistrationDraft? = null
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AuthScreen(
                    isLoading = false,
                    errorMessage = null,
                    onGoogleSignIn = {},
                    onGoogleRegister = { registeredDraft = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_register_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_e002_registration").assertIsDisplayed()

        composeRule.onNodeWithTag("register_name_input").performScrollTo().performTextInput("Kouadio Marc")
        composeRule.onNodeWithTag("register_email_input").performScrollTo().performTextInput("marc@pressing.ci")
        composeRule.onNodeWithTag("register_password_input").performScrollTo().performTextInput("Pressing2026")
        composeRule.onNodeWithTag("register_confirm_password_input").performScrollTo().performTextInput("Mismatch2026")
        composeRule.onNodeWithTag("register_terms_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("register_email_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("register_password_strength").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("register_confirm_password_input").performScrollTo()
        composeRule.onNodeWithTag("register_confirm_password_error", useUnmergedTree = true).assertIsDisplayed()
        assertNull(registeredDraft)
    }

    @Test
    fun `external channel launcher normalizes Ivory Coast numbers and renders templates`() {
        assertEquals("2250701020304", ExternalChannelLauncher.normalizePhoneDigits("07 01 02 03 04"))
        assertEquals("2250701020304", ExternalChannelLauncher.normalizePhoneDigits("+225 07 01 02 03 04"))
        assertEquals("2250701020304", ExternalChannelLauncher.normalizePhoneDigits("002250701020304"))
        val rendered = ExternalChannelLauncher.renderMessageTemplate(
            template = "Bonjour {client}, commande {commande} ({total}), solde {solde}.",
            customerName = "Awa Koné",
            orderNumber = "PP-0105",
            totalFormatted = "5 000 FCFA",
            balanceFormatted = "2 000 FCFA"
        )
        assertEquals("Bonjour Awa Koné, commande PP-0105 (5 000 FCFA), solde 2 000 FCFA.", rendered)
    }

    @Test
    fun `thermal printer engine builds multi-garment batch TSPL payload`() {
        val g1 = Garment(id = "g1", orderId = "o1", orderNumber = "PP-0101", code = "PP-0101-P01", articleName = "Chemise")
        val g2 = Garment(id = "g2", orderId = "o1", orderNumber = "PP-0101", code = "PP-0101-P02", articleName = "Pantalon")
        val bytes = ThermalPrinterEngine.buildBatchTsplBytes("Pressing Étoile", listOf(g1, g2), mapOf("o1" to 0L))
        val text = bytes.toString(Charsets.ISO_8859_1)
        assertTrue(text.contains("PP-0101-P01"))
        assertTrue(text.contains("PP-0101-P02"))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `E097 handover proof renders signature pad and submits proof note`() {
        var submittedProof: String? = null
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                HandoverProofContent(
                    orderNumber = "PP-0088",
                    defaultRecipient = "Koffi Yao",
                    operatorName = "Agent Accueil",
                    canDeliver = true,
                    onSubmitProof = { submittedProof = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_e097_handover").assertIsDisplayed()
        composeRule.onNodeWithTag("signature_pad_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("handover_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertNotNull(submittedProof)
        assertTrue(submittedProof!!.contains("Koffi Yao"))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `E140 sales report renders live service donut chart from real orders`() {
        val state = PressingAppUiState(
            workflow = OrdersWorkshopBundle(
                orders = listOf(
                    Order(id = "o1", number = "PP-0099", customerName = "Traoré", totalXof = 4500L, paidXof = 4500L, balanceXof = 0L)
                ),
                orderLines = listOf(
                    OrderLine(id = "l1", orderId = "o1", articleName = "Costume", serviceType = "NETTOYAGE_SEC", lineTotalXof = 4500L)
                )
            ),
            finance = FinanceBundle(
                payments = listOf(
                    Payment(id = "p1", orderId = "o1", orderNumber = "PP-0099", amountXof = 4500L, method = "WAVE", status = PaymentStatus.CONFIRME.name)
                )
            )
        )
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                SalesReportsScreen(state = state)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_e140_sales_reports").assertIsDisplayed()
        composeRule.onNodeWithTag("sales_service_donut_chart").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `thermal printer engine formats cash closing Z-ticket and builds ESC POS payload`() {
        val closingText = ThermalPrinterEngine.formatCashClosingText(
            companyName = "Pressing Étoile",
            agencyName = "Agence Cocody",
            operatorName = "Awa Koné",
            openingXof = 25000L,
            cashInXof = 85000L,
            cashOutXof = 10000L,
            expectedXof = 100000L,
            countedXof = 99500L,
            varianceXof = -500L,
            note = "Monnaie manquante"
        )
        assertTrue(closingText.contains("TICKET Z - CLOTURE DE CAISSE"))
        assertTrue(closingText.contains("Awa Koné"))
        assertTrue(closingText.contains("Agence Cocody"))
        assertTrue(closingText.contains("Monnaie manquante"))
        assertTrue(closingText.contains("-500"))

        val escPos = ThermalPrinterEngine.buildCashClosingEscPosBytes(closingText)
        assertTrue(escPos.size > closingText.length)
        assertEquals(0x1B.toByte(), escPos[0])
        assertEquals(0x40.toByte(), escPos[1])
        assertEquals(0x1D.toByte(), escPos[escPos.size - 3])
        assertEquals(0x56.toByte(), escPos[escPos.size - 2])
        assertEquals(0x01.toByte(), escPos[escPos.size - 1])
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `E003 dashboard renders top bar bottom nav and primary functions grid`() {
        var selectedScreen: ScreenId? = null
        var selectedBottomTab: E003BottomTab? = null

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                E003DashboardScreen(
                    data = E003DashboardUiData(
                        companyName = "Pressing Étoile",
                        agencyName = "Cocody Angré",
                        roleLabel = "Gérant"
                    ),
                    onSelectFunction = { selectedScreen = it },
                    onSelectBottomTab = { selectedBottomTab = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("e003_dashboard_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("e003_top_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("e003_bottom_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("e003_primary_grid").assertIsDisplayed()

        composeRule.onNodeWithText("Nouvelle commande").assertIsDisplayed()
        composeRule.onNodeWithText("Gestion stock").assertIsDisplayed()

        composeRule.onNodeWithTag("e003_tile_new_order").performClick()
        assertEquals(ScreenId.E054, selectedScreen)

        composeRule.onNodeWithTag("e003_tile_stock").performClick()
        assertEquals(ScreenId.E125, selectedScreen)

        composeRule.onNodeWithTag("e003_nav_stock").performClick()
        assertEquals(E003BottomTab.STOCK, selectedBottomTab)
    }

    @Test
    fun `default super-admin lebest2london has full privileges and 5000 8000 FCFA default plans`() {
        assertTrue(RbacGuard.isDefaultSuperAdminEmail("lebest2london"))
        assertTrue(RbacGuard.isDefaultSuperAdminEmail("lebest2london@gmail.com"))
        assertTrue(RbacGuard.isDefaultSuperAdminEmail("LeBest2London@pressingpro.app"))
        assertFalse(RbacGuard.isDefaultSuperAdminEmail("other.user@gmail.com"))

        AppPermission.entries.forEach { perm ->
            assertTrue(RbacGuard.hasPermission(UserRole.SUPER_ADMIN, perm))
        }
        ScreenId.entries.forEach { screen ->
            assertTrue(PressingRoutes.isAuthorizedForScreen(UserRole.SUPER_ADMIN, screen))
        }

        val plans = SaasPlanDefaults.defaultPlans()
        assertEquals(2, plans.size)
        assertEquals(5000L, plans.first { it.id == SaasPlanDefaults.PLAN_5000_ID }.monthlyPriceXof)
        assertEquals(8000L, plans.first { it.id == SaasPlanDefaults.PLAN_8000_ID }.monthlyPriceXof)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `super-admin SaaS dashboard displays 5000 and 8000 FCFA plans, toggles features, switches to tenants tab, and opens garments`() {
        var toggledPlan: SaasSubscriptionPlan? = null
        var toggledFeatureKey: String? = null
        var toggledEnabled: Boolean? = null
        var removedCustomFeature: String? = null
        var openedScreen: ScreenId? = null

        val defaultPlans = SaasPlanDefaults.defaultPlans().map { p ->
            if (p.id == SaasPlanDefaults.PLAN_5000_ID) {
                p.copy(
                    customFeatures = listOf("Relance VIP"),
                    enabledFeatures = p.enabledFeatures + "Relance VIP"
                )
            } else p
        }

        val sampleState = PressingAppUiState(
            profile = UserProfile(
                uid = "sa1",
                email = "lebest2london@gmail.com",
                displayName = "Super Admin"
            ),
            currentRole = UserRole.SUPER_ADMIN,
            isPlatformSuperAdmin = true,
            saasAdmin = SaasAdminBundle(
                plans = defaultPlans,
                allTenants = listOf(
                    Tenant(
                        id = "t1",
                        name = "Pressing Plateau",
                        subscriptionPlan = SaasPlanDefaults.PLAN_8000_CODE,
                        status = "ACTIVE",
                        enabledModules = FeatureModule.entries.map { it.code }
                    )
                )
            )
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                SuperAdminSaasDashboardScreen(
                    state = sampleState,
                    onTogglePlanFeature = { plan, key, enabled ->
                        toggledPlan = plan
                        toggledFeatureKey = key
                        toggledEnabled = enabled
                    },
                    onAddCustomFeature = { _, _, _ -> },
                    onRemoveCustomFeature = { _, label -> removedCustomFeature = label },
                    onSavePlan = {},
                    onApplyPlanToTenants = {},
                    onUpdateTenantSubscription = { _, _, _, _ -> },
                    onSwitchTenant = {},
                    onOpenScreen = { openedScreen = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dash_e035").assertIsDisplayed()
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_plan_card_plan_5000"))
        composeRule.onNodeWithTag("superadmin_plan_card_plan_5000").assertIsDisplayed()
        composeRule.onNodeWithTag("superadmin_plan_card_plan_8000").assertIsDisplayed()

        // Delete custom feature on 5 000 FCFA plan
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("plan_feature_delete_custom_relance_vip"))
        composeRule.onNodeWithTag("plan_feature_delete_custom_relance_vip").performClick()
        composeRule.waitForIdle()
        assertEquals("Relance VIP", removedCustomFeature)

        // Toggle M11 accounting feature on 5 000 FCFA plan
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("plan_feature_switch_m11"))
        composeRule.onNodeWithTag("plan_feature_switch_m11").performClick()
        composeRule.waitForIdle()
        assertEquals(SaasPlanDefaults.PLAN_5000_ID, toggledPlan?.id)
        assertEquals(FeatureModule.M11.code, toggledFeatureKey)
        assertEquals(true, toggledEnabled)

        // Switch to Pressings SaaS tab and confirm tenant card is displayed
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_tab_tenants"))
        composeRule.onNodeWithTag("superadmin_tab_tenants").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_tenant_t1"))
        composeRule.onNodeWithTag("superadmin_tenant_t1").assertIsDisplayed()

        // Tap Vêtements & Prix CTA -> opens catalog screen E046
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_garments_cta"))
        composeRule.onNodeWithTag("superadmin_garments_cta").performClick()
        composeRule.waitForIdle()
        assertEquals(ScreenId.E046, openedScreen)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `super-admin add custom feature form validates and emits new feature`() {
        var addedLabel: String? = null
        var addedImmediately: Boolean? = null

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AddCustomFeatureForm(
                    planName = "Pro Complet",
                    onAdd = { label, enabled ->
                        addedLabel = label
                        addedImmediately = enabled
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("custom_feature_save_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("custom_feature_name_input").performTextInput("Programme Fidélité VIP")
        composeRule.onNodeWithTag("custom_feature_save_button").performClick()
        composeRule.waitForIdle()

        assertEquals("Programme Fidélité VIP", addedLabel)
        assertEquals(true, addedImmediately)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `catalog screen lists garments with add and edit actions`() {
        val chemise = CatalogItem(
            id = "cat_chemise",
            name = "Chemise",
            category = "Hauts",
            pricingMode = "PIECE",
            washPriceXof = 500L,
            ironPriceXof = 300L,
            dryCleanPriceXof = 800L,
            active = true
        )
        val state = PressingAppUiState(
            currentRole = UserRole.OWNER,
            core = CoreTenantBundle(catalogItems = listOf(chemise))
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                CatalogServicesHubScreen(
                    state = state,
                    onOpenCategories = {},
                    onOpenGrid = {},
                    onOpenSupplements = {},
                    onOpenQuotes = {},
                    onOpenDetail = {},
                    onSaveGarment = { _, _, _, _, _, _, _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("catalog_add_garment_fab").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_catalog_hub").performScrollToNode(hasTestTag("catalog_edit_garment_cat_chemise"))
        composeRule.onNodeWithTag("catalog_edit_garment_cat_chemise").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `garment price editor form updates garment name and FCFA price`() {
        val chemise = CatalogItem(
            id = "cat_chemise",
            name = "Chemise",
            category = "Hauts",
            pricingMode = "PIECE",
            washPriceXof = 500L,
            ironPriceXof = 300L,
            dryCleanPriceXof = 800L,
            active = true
        )
        var savedName: String? = null
        var savedWashPrice: Long? = null

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                GarmentPriceEditorForm(
                    existing = chemise,
                    onSave = { name, _, _, wash, _, _, _, _, _, _ ->
                        savedName = name
                        savedWashPrice = wash
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("garment_name_input").performScrollTo().performTextReplacement("Chemise Soie")
        composeRule.onNodeWithTag("garment_wash_price_input").performScrollTo().performTextReplacement("1200")
        composeRule.onNodeWithTag("garment_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals("Chemise Soie", savedName)
        assertEquals(1200L, savedWashPrice)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `screen authorization gate blocks suspended role and cross-role dashboards under super-admin policy`() {
        var returnedToHome = false
        val suspendedPolicy = RbacGuard.defaultPolicyFor(UserRole.RECEPTIONIST).copy(enabled = false)
        val policies = mapOf(UserRole.RECEPTIONIST to suspendedPolicy)

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                ScreenAuthorizationGate(
                    role = UserRole.RECEPTIONIST,
                    screenId = ScreenId.E055,
                    rolePolicies = policies,
                    onBackHome = { returnedToHome = true }
                ) {
                    Text("Zone protégée", modifier = Modifier.testTag("protected_content_tag"))
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("access_denied_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("protected_content_tag").assertDoesNotExist()
        composeRule.onNodeWithTag("access_denied_home_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(returnedToHome)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `super-admin roles and rights tab edits granular role policy and triggers dashboard preview`() {
        var savedPolicy: RoleAccessPolicy? = null
        var previewedRole: UserRole? = null

        val sampleState = PressingAppUiState(
            profile = UserProfile(
                uid = "sa1",
                email = "lebest2london@gmail.com",
                displayName = "Super Admin"
            ),
            currentRole = UserRole.SUPER_ADMIN,
            isPlatformSuperAdmin = true,
            saasAdmin = SaasAdminBundle(
                plans = SaasPlanDefaults.defaultPlans(),
                rolePolicies = RbacGuard.defaultPolicies()
            )
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                SuperAdminSaasDashboardScreen(
                    state = sampleState,
                    onTogglePlanFeature = { _, _, _ -> },
                    onAddCustomFeature = { _, _, _ -> },
                    onRemoveCustomFeature = { _, _ -> },
                    onSavePlan = {},
                    onApplyPlanToTenants = {},
                    onUpdateTenantSubscription = { _, _, _, _ -> },
                    onSwitchTenant = {},
                    onOpenScreen = {},
                    onSaveRolePolicy = { savedPolicy = it },
                    onResetRolePolicy = {},
                    onPreviewRoleDashboard = { previewedRole = it }
                )
            }
        }
        composeRule.waitForIdle()

        // Switch to Rôles & Droits tab
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_tab_roles_rbac"))
        composeRule.onNodeWithTag("superadmin_tab_roles_rbac").performClick()
        composeRule.waitForIdle()

        // Select Receptionist role chip
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("rbac_role_selector_strip"))
        composeRule.onNodeWithTag("rbac_role_chip_receptionist").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Toggle role active switch -> emits updated policy with enabled = false
        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("rbac_policy_summary_card"))
        composeRule.onNodeWithTag("role_policy_enabled_switch").performClick()
        composeRule.waitForIdle()

        assertNotNull(savedPolicy)
        assertEquals(UserRole.RECEPTIONIST.name, savedPolicy?.roleId)
        assertEquals(false, savedPolicy?.enabled)

        // Tap preview dashboard CTA -> emits preview callback for RECEPTIONIST
        composeRule.onNodeWithTag("role_policy_preview_dash").performClick()
        composeRule.waitForIdle()
        assertEquals(UserRole.RECEPTIONIST, previewedRole)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `garment editor opens 216-image gallery, filters by category and search, and saves selected imageKey`() {
        var submitted: GarmentDraftSubmission? = null

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                GarmentPriceEditorForm(
                    existing = null,
                    onSave = { _, _, _, _, _, _, _, _, _, _ -> },
                    onSaveWithVisual = { submitted = it }
                )
            }
        }
        composeRule.waitForIdle()

        // Open the built-in 216-image garment gallery modal
        composeRule.onNodeWithTag("garment_open_gallery_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("garment_gallery_dialog").assertIsDisplayed()

        // Filter by Traditional category and search for "boubou"
        composeRule.onNodeWithTag("gallery_cat_trad").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gallery_search_input").performTextInput("boubou")
        composeRule.waitForIdle()

        // Select the Boubou Blanc Brodé Or model from the grid
        composeRule.onNodeWithTag("gallery_grid").performScrollToNode(hasTestTag("gallery_item_trad_boubou_blanc_or"))
        composeRule.onNodeWithTag("gallery_item_trad_boubou_blanc_or").performClick()
        composeRule.waitForIdle()

        // Gallery closes, garment name auto-fills, and saving emits the selected imageKey
        composeRule.onNodeWithTag("garment_gallery_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("garment_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertNotNull(submitted)
        assertEquals("trad_boubou_blanc_or", submitted?.imageKey)
        assertTrue(submitted?.name?.contains("Boubou", ignoreCase = true) == true)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `catalog screen hides add and edit garment controls when MANAGE_CATALOG is revoked by Super-Admin policy`() {
        val chemise = CatalogItem(
            id = "cat_chemise",
            name = "Chemise",
            category = "Hauts",
            pricingMode = "PIECE",
            washPriceXof = 500L,
            ironPriceXof = 300L,
            dryCleanPriceXof = 800L,
            imageKey = "tops_chemise_blanche",
            active = true
        )
        val restrictedPolicy = RbacGuard.defaultPolicyFor(UserRole.AGENCY_MANAGER).copy(
            permissions = RbacGuard.defaultPolicyFor(UserRole.AGENCY_MANAGER)
                .permissions
                .filterNot { it == AppPermission.MANAGE_CATALOG.name }
        )
        val state = PressingAppUiState(
            currentRole = UserRole.AGENCY_MANAGER,
            core = CoreTenantBundle(catalogItems = listOf(chemise)),
            saasAdmin = SaasAdminBundle(
                rolePolicies = mapOf(UserRole.AGENCY_MANAGER to restrictedPolicy)
            )
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                CatalogServicesHubScreen(
                    state = state,
                    onOpenCategories = {},
                    onOpenGrid = {},
                    onOpenSupplements = {},
                    onOpenQuotes = {},
                    onOpenDetail = {},
                    onSaveGarment = { _, _, _, _, _, _, _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("catalog_add_garment_fab").assertDoesNotExist()
        composeRule.onNodeWithTag("catalog_edit_garment_cat_chemise").assertDoesNotExist()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `launch splash screen renders logo and progress bar and triggers completion callback`() {
        var finished = false
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                PressingLaunchSplashScreen(
                    onFinished = { finished = true },
                    minDurationMs = 50L
                )
            }
        }
        composeRule.onNodeWithTag("launch_splash_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_splash_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_splash_progress").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()
        assertTrue(finished)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `yango loading screen renders radar status pill and kinetic progress bar`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                PressingYangoLoadingScreen(
                    title = "Pressing Pro",
                    statusSteps = listOf("Synchronisation de vos commandes…")
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("yango_loading_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("yango_loading_status").assertIsDisplayed()
        composeRule.onNodeWithTag("yango_loading_bar").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `animated onboarding carousel displays story bars, pause control, and navigates across slides`() {
        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                AuthScreen(
                    isLoading = false,
                    errorMessage = null,
                    onGoogleSignIn = {},
                    onGoogleRegister = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_story_bar_0").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_story_bar_1").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_story_bar_2").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_story_bar_3").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_autoplay_toggle").assertIsDisplayed().performClick()

        // Tap slide 2 story bar -> transitions to 216-model visual catalog slide
        composeRule.onNodeWithTag("onboarding_story_bar_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("216 MODÈLES INTÉGRÉS").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `super-admin dashboard exposes Comptoir CTA opening E054 and primary nav includes Comptoir`() {
        val superAdminNav = PressingRoutes.primaryDestinationsFor(UserRole.SUPER_ADMIN)
        val counterNav = superAdminNav.firstOrNull { it.key == "new_order" }
        assertNotNull(counterNav)
        assertEquals("Comptoir", counterNav?.label)

        var openedScreen: ScreenId? = null
        val sampleState = PressingAppUiState(
            profile = UserProfile(
                uid = "sa1",
                email = "lebest2london@gmail.com",
                displayName = "Super Admin"
            ),
            currentRole = UserRole.SUPER_ADMIN,
            isPlatformSuperAdmin = true,
            saasAdmin = SaasAdminBundle(plans = SaasPlanDefaults.defaultPlans())
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                SuperAdminSaasDashboardScreen(
                    state = sampleState,
                    onTogglePlanFeature = { _, _, _ -> },
                    onAddCustomFeature = { _, _, _ -> },
                    onRemoveCustomFeature = { _, _ -> },
                    onSavePlan = {},
                    onApplyPlanToTenants = {},
                    onUpdateTenantSubscription = { _, _, _, _ -> },
                    onSwitchTenant = {},
                    onOpenScreen = { openedScreen = it }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dash_e035").performScrollToNode(hasTestTag("superadmin_counter_cta"))
        composeRule.onNodeWithTag("superadmin_counter_cta").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(ScreenId.E054, openedScreen)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `super-admin Counter screen adds items, updates quantities, toggles express, applies discount, and calculates real-time total`() {
        val tenant1 = Tenant(id = "t1", name = "Pressing Plateau", taxRatePercent = 0.0)
        val tenant2 = Tenant(id = "t2", name = "Pressing Cocody", taxRatePercent = 0.0)
        val customer = Customer(id = "cust_1", name = "Awa Koné", phonePrimary = "+225 07 01 02 03 04")
        val chemise = CatalogItem(
            id = "cat_chemise",
            name = "Chemise",
            category = "Hauts",
            washPriceXof = 500L,
            ironPriceXof = 300L,
            dryCleanPriceXof = 800L,
            expressExtraXof = 200L,
            imageKey = "tops_chemise_blanche",
            active = true
        )
        val costume = CatalogItem(
            id = "cat_costume",
            name = "Costume",
            category = "Costumes",
            washPriceXof = 2500L,
            ironPriceXof = 1000L,
            dryCleanPriceXof = 3500L,
            expressExtraXof = 500L,
            imageKey = "suits_costume_bleu_marine",
            active = true
        )

        val state = PressingAppUiState(
            profile = UserProfile(uid = "sa1", email = "lebest2london@gmail.com", displayName = "Super Admin"),
            currentRole = UserRole.SUPER_ADMIN,
            isPlatformSuperAdmin = true,
            core = CoreTenantBundle(
                tenant = tenant1,
                customers = listOf(customer),
                catalogItems = listOf(chemise, costume)
            ),
            saasAdmin = SaasAdminBundle(
                allTenants = listOf(tenant1, tenant2)
            )
        )

        var switchedTenantId: String? = null
        var submitted: CounterOrderSubmission? = null

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                CounterOrderScreenContent(
                    state = state,
                    busy = false,
                    aiState = AiUiState.Idle,
                    onBack = {},
                    onSwitchTenant = { switchedTenantId = it },
                    onQuickCreateCustomer = { _, _ -> },
                    onSaveCatalogGarment = { _, _, _ -> },
                    onAnalyzePhotoWithAi = { _, _ -> },
                    onResetAiState = {},
                    onSaveDraftOffline = { _, _, _, _, _, _, _ -> },
                    onSubmitOrder = { submitted = it }
                )
            }
        }
        composeRule.waitForIdle()

        // Counter screen & live total header start at 0 FCFA
        composeRule.onNodeWithTag("counter_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("counter_live_total_card").assertIsDisplayed()
        composeRule.onNodeWithTag("counter_live_total_value", useUnmergedTree = true)
            .assertTextContains(0L.formatXof())

        // Super-Admin tenant switcher emits target tenant ID
        composeRule.onNodeWithTag("counter_tenant_selector").assertIsDisplayed()
        composeRule.onNodeWithTag("counter_tenant_chip_t2").performClick()
        composeRule.waitForIdle()
        assertEquals("t2", switchedTenantId)

        // 1-tap add Chemise (500 FCFA) -> live total = 500 FCFA
        composeRule.onNodeWithTag("counter_list").performScrollToNode(hasTestTag("counter_quick_add_cat_chemise"))
        composeRule.onNodeWithTag("counter_quick_add_cat_chemise").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("validate_order_button")
            .assertTextContains(500L.formatXof(), substring = true)

        // 1-tap add Costume (2500 FCFA) -> live total = 3 000 FCFA
        composeRule.onNodeWithTag("counter_quick_add_cat_costume").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("validate_order_button")
            .assertTextContains(3000L.formatXof(), substring = true)

        // Increment Chemise quantity from 1 -> 2 -> live total = 3 500 FCFA
        composeRule.onNodeWithTag("counter_list").performScrollToNode(hasTestTag("counter_cart_line_0"))
        composeRule.onNodeWithTag("counter_line_inc_0").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("counter_line_qty_0").assertTextContains("2")
        composeRule.onNodeWithTag("validate_order_button")
            .assertTextContains(3500L.formatXof(), substring = true)

        // Toggle Express ON -> +2*200 + 1*500 = +900 FCFA -> live total = 4 400 FCFA
        composeRule.onNodeWithTag("counter_list").performScrollToNode(hasTestTag("counter_express_switch"))
        composeRule.onNodeWithTag("counter_express_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("validate_order_button")
            .assertTextContains(4400L.formatXof(), substring = true)

        // Apply 400 FCFA discount and 1 500 FCFA deposit -> net total = 4 000 FCFA, balance = 2 500 FCFA
        composeRule.onNodeWithTag("counter_discount_input").performTextReplacement("400")
        composeRule.onNodeWithTag("new_order_paid_input").performTextReplacement("1500")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("counter_summary_total_value")
            .assertTextContains(4000L.formatXof())

        // Scroll back to pinned top card and verify real-time total & balance
        composeRule.onNodeWithTag("counter_list").performScrollToNode(hasTestTag("counter_live_total_card"))
        composeRule.onNodeWithTag("counter_live_total_value", useUnmergedTree = true)
            .assertTextContains(4000L.formatXof())
        composeRule.onNodeWithTag("counter_live_balance_value", useUnmergedTree = true)
            .assertTextContains(2500L.formatXof())

        // Validate order -> emits complete CounterOrderSubmission
        composeRule.onNodeWithTag("validate_order_button").performClick()
        composeRule.waitForIdle()
        assertNotNull(submitted)
        assertEquals("cust_1", submitted?.customer?.id)
        assertEquals(2, submitted?.lines?.size)
        assertEquals(2L, submitted?.lines?.get(0)?.quantity)
        assertEquals(400L, submitted?.lines?.get(0)?.supplementsXof)
        assertEquals(500L, submitted?.lines?.get(1)?.supplementsXof)
        assertEquals(true, submitted?.express)
        assertEquals(400L, submitted?.discountXof)
        assertEquals(1500L, submitted?.paidXof)
    }
}
