package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.LaundryOrderEntity
import com.example.core.database.LaundryOrderStatus
import com.example.core.database.LaundryOrdersRepository
import com.example.core.database.PressingLocalDatabase
import com.example.core.model.formatXof
import com.example.feature.services.LaundryServicesOrderScreen
import com.example.feature.services.OrdersViewModel
import com.example.ui.theme.PressingProTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaundryServicesOrdersRoomTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: PressingLocalDatabase
    private lateinit var repository: LaundryOrdersRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directExecutor = java.util.concurrent.Executor { it.run() }
        db = Room.inMemoryDatabaseBuilder(context, PressingLocalDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(directExecutor)
            .setTransactionExecutor(directExecutor)
            .build()
        repository = LaundryOrdersRepository(db.laundryOrderDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `room LaundryOrderDao inserts observes updates status and deletes orders`() = runBlocking {
        val dao = db.laundryOrderDao()
        val insertedId = dao.insertOrder(
            LaundryOrderEntity(
                customerName = "Kouadio Marc",
                customerPhone = "+225 07 11 22 33 44",
                customerAddress = "Cocody Riviera",
                servicesSummary = "Lavage • Repassage",
                serviceIdsCsv = "washing,ironing",
                status = LaundryOrderStatus.PENDING.name,
                priceXof = 2500L,
                notes = "Sur cintre"
            )
        )
        assertTrue(insertedId > 0L)

        val all = dao.observeAllOrders().first()
        assertEquals(1, all.size)
        assertEquals("Kouadio Marc", all.first().customerName)
        assertEquals(2500L, all.first().priceXof)
        assertEquals(LaundryOrderStatus.PENDING.name, all.first().status)

        dao.updateOrderStatus(insertedId, LaundryOrderStatus.IN_PROGRESS.name, System.currentTimeMillis())
        val inProgress = dao.observeOrdersByStatus(LaundryOrderStatus.IN_PROGRESS.name).first()
        assertEquals(1, inProgress.size)
        assertEquals(insertedId, inProgress.first().id)

        dao.deleteOrderById(insertedId)
        assertTrue(dao.observeAllOrders().first().isEmpty())
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `lazy grid toggles washing dry cleaning ironing selection state and saves Room order`() {
        val viewModel = OrdersViewModel(repository)

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                LaundryServicesOrderScreen(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        // Verify LazyVerticalGrid and initial unselected tiles
        composeRule.onNodeWithTag("laundry_services_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("service_tile_washing")
            .assertIsDisplayed()
            .assertIsNotSelected()
        composeRule.onNodeWithTag("service_tile_dry_cleaning")
            .assertIsDisplayed()
            .assertIsNotSelected()
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("service_tile_ironing"))
        composeRule.onNodeWithTag("service_tile_ironing")
            .assertIsDisplayed()
            .assertIsNotSelected()

        // Select Washing (1500) + Dry Cleaning (3000) + Ironing (1000) = 5500 FCFA
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("service_tile_washing"))
        composeRule.onNodeWithTag("service_tile_washing").performClick()
        composeRule.onNodeWithTag("service_tile_dry_cleaning").performClick()
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("service_tile_ironing"))
        composeRule.onNodeWithTag("service_tile_ironing").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("service_tile_ironing").assertIsSelected()
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("selected_services_badge"))
        composeRule.onNodeWithTag("selected_services_badge").assertTextContains("3 sélectionné(s)")
        composeRule.onNodeWithTag("selected_services_total").assertTextContains(5500L.formatXof())

        // Fill customer details and create Room-backed order
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("order_composer_card"))
        composeRule.onNodeWithTag("order_customer_name_input").performTextInput("Awa Koné")
        composeRule.onNodeWithTag("order_customer_phone_input").performTextInput("07 01 02 03 04")
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("create_order_button"))
        composeRule.onNodeWithTag("create_order_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("order_form_error").assertDoesNotExist()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allOrders.size == 1
        }
        composeRule.waitForIdle()

        val savedOrder = viewModel.uiState.value.allOrders.first()
        assertEquals("Awa Koné", savedOrder.customerName)
        assertEquals("07 01 02 03 04", savedOrder.customerPhone)
        assertEquals(5500L, savedOrder.priceXof)
        assertEquals(LaundryOrderStatus.PENDING.name, savedOrder.status)
        assertTrue(savedOrder.servicesSummary.contains("Lavage"))
        assertTrue(savedOrder.servicesSummary.contains("Nettoyage à sec"))
        assertTrue(savedOrder.servicesSummary.contains("Repassage"))
        assertFalse(viewModel.uiState.value.selectedServiceIds.isNotEmpty())

        // Verify tracked order appears in UI and advances status cleanly
        composeRule.onNodeWithTag("laundry_services_grid")
            .performScrollToNode(hasTestTag("tracked_order_card_${savedOrder.id}"))
        composeRule.onNodeWithTag("tracked_order_card_${savedOrder.id}").assertIsDisplayed()
        composeRule.onNodeWithText("Awa Koné • 07 01 02 03 04").assertIsDisplayed()

        composeRule.onNodeWithTag("order_advance_${savedOrder.id}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allOrders.firstOrNull()?.status == LaundryOrderStatus.IN_PROGRESS.name
        }
        assertEquals(
            LaundryOrderStatus.IN_PROGRESS.name,
            viewModel.uiState.value.allOrders.first().status
        )
    }
}
