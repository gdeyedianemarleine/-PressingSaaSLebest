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
import com.example.core.database.LaundryOrderSyncState
import com.example.core.database.LaundryOrdersRepository
import com.example.core.database.PressingLocalDatabase
import com.example.core.model.formatXof
import com.example.core.network.CloudLaundryOrder
import com.example.core.network.LaundryOrderCloudGateway
import com.example.feature.services.LaundryServicesOrderScreen
import com.example.feature.services.OrdersViewModel
import com.example.ui.theme.PressingProTheme
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp")
    fun `signed-in Google user syncs created orders to cloud and receives cross-device updates`() {
        val fakeCloudFlow = MutableStateFlow<List<CloudLaundryOrder>>(emptyList())
        val updatedStatuses = mutableListOf<Pair<String, LaundryOrderStatus>>()
        val deletedCloudIds = mutableListOf<String>()

        val fakeGateway = object : LaundryOrderCloudGateway {
            override fun observeUserOrders(userId: String): Flow<List<CloudLaundryOrder>> = fakeCloudFlow

            override suspend fun createCloudOrder(
                userId: String,
                cloudId: String,
                entity: LaundryOrderEntity
            ): Result<Unit> {
                val created = CloudLaundryOrder(
                    id = cloudId,
                    userId = userId,
                    customerName = entity.customerName,
                    customerPhone = entity.customerPhone,
                    customerAddress = entity.customerAddress,
                    servicesSummary = entity.servicesSummary,
                    serviceIds = entity.serviceIdsCsv.split(",").filter { it.isNotBlank() },
                    status = entity.status,
                    priceXof = entity.priceXof,
                    notes = entity.notes,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                fakeCloudFlow.value = listOf(created) + fakeCloudFlow.value.filterNot { it.id == cloudId }
                return Result.success(Unit)
            }

            override suspend fun updateCloudOrderStatus(
                userId: String,
                cloudId: String,
                status: LaundryOrderStatus
            ): Result<Unit> {
                updatedStatuses += cloudId to status
                fakeCloudFlow.value = fakeCloudFlow.value.map { item ->
                    if (item.id == cloudId) item.copy(status = status.name, updatedAt = Timestamp.now()) else item
                }
                return Result.success(Unit)
            }

            override suspend fun deleteCloudOrder(userId: String, cloudId: String): Result<Unit> {
                deletedCloudIds += cloudId
                fakeCloudFlow.value = fakeCloudFlow.value.filterNot { it.id == cloudId }
                return Result.success(Unit)
            }
        }

        val cloudRepo = LaundryOrdersRepository(db.laundryOrderDao(), fakeGateway)
        val viewModel = OrdersViewModel(
            repository = cloudRepo,
            currentUserId = "google_user_alice",
            userDisplayName = "Alice Koné",
            userEmail = "alice@pressing.ci"
        )

        composeRule.setContent {
            PressingProTheme(darkTheme = false, reducedMotionOverride = true) {
                LaundryServicesOrderScreen(viewModel = viewModel)
            }
        }
        composeRule.waitForIdle()

        // Verify signed-in cloud sync status card and manual Sync button
        composeRule.onNodeWithTag("cloud_sync_status_card").assertIsDisplayed()
        composeRule.onNodeWithTag("sync_orders_now_button").assertIsDisplayed()

        // Simulate an order created on another device arriving via Firestore snapshot
        fakeCloudFlow.value = listOf(
            CloudLaundryOrder(
                id = "lo_from_second_device",
                userId = "google_user_alice",
                customerName = "Bamba Issa",
                customerPhone = "+225 05 99 88 77",
                servicesSummary = "Nettoyage à sec • Repassage",
                serviceIds = listOf("dry_cleaning", "ironing"),
                status = LaundryOrderStatus.READY.name,
                priceXof = 4000L,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.allOrders.any { it.cloudId == "lo_from_second_device" }
        }
        composeRule.waitForIdle()

        val syncedRemote = viewModel.uiState.value.allOrders.first { it.cloudId == "lo_from_second_device" }
        assertEquals("Bamba Issa", syncedRemote.customerName)
        assertEquals(LaundryOrderSyncState.SYNCED.name, syncedRemote.syncState)
        assertEquals(4000L, syncedRemote.priceXof)

        // Advance status and verify cloud gateway receives update
        viewModel.advanceOrderStatus(syncedRemote)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            updatedStatuses.any { it.first == "lo_from_second_device" && it.second == LaundryOrderStatus.DELIVERED }
        }

        // Delete synced order and verify deletion propagates to cloud
        viewModel.deleteOrder(syncedRemote.id)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            "lo_from_second_device" in deletedCloudIds
        }
        composeRule.waitForIdle()
        assertEquals(
            "Expected empty orders after delete; deletedCloudIds=$deletedCloudIds, remaining=${viewModel.uiState.value.allOrders}",
            emptyList<LaundryOrderEntity>(),
            viewModel.uiState.value.allOrders
        )
    }
}
