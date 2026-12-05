package com.example.feature.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.LaundryCloudSyncState
import com.example.core.database.LaundryOrderEntity
import com.example.core.database.LaundryOrderStatus
import com.example.core.database.LaundryOrderSyncState
import com.example.core.database.LaundryOrdersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LaundryServiceIcon {
    WASHING,
    DRY_CLEANING,
    IRONING,
    STAIN_REMOVAL,
    EXPRESS,
    DELICATE,
    FOLDING,
    HOME_LINEN
}

data class LaundryServiceOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val priceXof: Long,
    val durationLabel: String,
    val icon: LaundryServiceIcon
)

object LaundryServicesCatalog {
    val defaultServices: List<LaundryServiceOption> = listOf(
        LaundryServiceOption(
            id = "washing",
            name = "Lavage",
            subtitle = "Lavage complet, lessive pro & adoucissant",
            priceXof = 1500L,
            durationLabel = "24h",
            icon = LaundryServiceIcon.WASHING
        ),
        LaundryServiceOption(
            id = "dry_cleaning",
            name = "Nettoyage à sec",
            subtitle = "Costumes, robes & textiles structurés",
            priceXof = 3000L,
            durationLabel = "48h",
            icon = LaundryServiceIcon.DRY_CLEANING
        ),
        LaundryServiceOption(
            id = "ironing",
            name = "Repassage",
            subtitle = "Finition vapeur sur cintre ou plié",
            priceXof = 1000L,
            durationLabel = "12h",
            icon = LaundryServiceIcon.IRONING
        ),
        LaundryServiceOption(
            id = "stain_removal",
            name = "Détachage",
            subtitle = "Traitement ciblé des taches tenaces",
            priceXof = 1200L,
            durationLabel = "24h",
            icon = LaundryServiceIcon.STAIN_REMOVAL
        ),
        LaundryServiceOption(
            id = "express",
            name = "Express 4h",
            subtitle = "Passage prioritaire atelier le jour même",
            priceXof = 2500L,
            durationLabel = "4h",
            icon = LaundryServiceIcon.EXPRESS
        ),
        LaundryServiceOption(
            id = "delicate",
            name = "Linge délicat",
            subtitle = "Soie, lin, dentelle & laine à froid",
            priceXof = 2200L,
            durationLabel = "48h",
            icon = LaundryServiceIcon.DELICATE
        ),
        LaundryServiceOption(
            id = "folding",
            name = "Pliage & Housse",
            subtitle = "Pliage soigné sous housse protectrice",
            priceXof = 800L,
            durationLabel = "12h",
            icon = LaundryServiceIcon.FOLDING
        ),
        LaundryServiceOption(
            id = "home_linen",
            name = "Linge de maison",
            subtitle = "Couettes, draps, rideaux & nappes",
            priceXof = 4000L,
            durationLabel = "48h",
            icon = LaundryServiceIcon.HOME_LINEN
        )
    )
}

data class OrdersUiState(
    val services: List<LaundryServiceOption> = LaundryServicesCatalog.defaultServices,
    val selectedServiceIds: Set<String> = emptySet(),
    val allOrders: List<LaundryOrderEntity> = emptyList(),
    val statusFilter: LaundryOrderStatus? = null,
    val feedbackMessage: String? = null,
    val isSignedIn: Boolean = false,
    val userDisplayName: String = "",
    val userEmail: String = "",
    val cloudSyncState: LaundryCloudSyncState = LaundryCloudSyncState.LocalOnly
) {
    val selectedServices: List<LaundryServiceOption>
        get() = services.filter { it.id in selectedServiceIds }

    val selectedTotalPriceXof: Long
        get() = selectedServices.sumOf { it.priceXof }

    val filteredOrders: List<LaundryOrderEntity>
        get() = if (statusFilter == null) {
            allOrders
        } else {
            allOrders.filter { LaundryOrderStatus.fromRaw(it.status) == statusFilter }
        }

    val activeOrdersCount: Int
        get() = allOrders.count {
            val st = LaundryOrderStatus.fromRaw(it.status)
            st == LaundryOrderStatus.PENDING || st == LaundryOrderStatus.IN_PROGRESS || st == LaundryOrderStatus.READY
        }

    val pendingSyncCount: Int
        get() = allOrders.count {
            LaundryOrderSyncState.fromRaw(it.syncState) != LaundryOrderSyncState.SYNCED
        }

    val totalRevenueXof: Long
        get() = allOrders
            .filter { LaundryOrderStatus.fromRaw(it.status) != LaundryOrderStatus.CANCELLED }
            .sumOf { it.priceXof }
}

class OrdersViewModel(
    private val repository: LaundryOrdersRepository,
    private val currentUserId: String = "",
    private val userDisplayName: String = "",
    private val userEmail: String = "",
    private val services: List<LaundryServiceOption> = LaundryServicesCatalog.defaultServices
) : ViewModel() {

    private val selectedServiceIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val statusFilterFlow = MutableStateFlow<LaundryOrderStatus?>(null)
    private val feedbackFlow = MutableStateFlow<String?>(null)
    private val cloudSyncStateFlow = MutableStateFlow<LaundryCloudSyncState>(
        if (currentUserId.isNotBlank()) LaundryCloudSyncState.Syncing else LaundryCloudSyncState.LocalOnly
    )

    init {
        if (currentUserId.isNotBlank()) {
            startCloudSync()
        }
    }

    private fun startCloudSync() {
        viewModelScope.launch {
            repository.pushPendingLocalOrders(currentUserId)
        }
        viewModelScope.launch {
            repository.observeAndSyncFromCloud(currentUserId).collect { state ->
                cloudSyncStateFlow.value = state
            }
        }
    }

    val uiState: StateFlow<OrdersUiState> = combine(
        repository.observeOrdersForUser(currentUserId),
        selectedServiceIdsFlow,
        statusFilterFlow,
        feedbackFlow,
        cloudSyncStateFlow
    ) { orders, selectedIds, filter, feedback, syncState ->
        OrdersUiState(
            services = services,
            selectedServiceIds = selectedIds,
            allOrders = orders,
            statusFilter = filter,
            feedbackMessage = feedback,
            isSignedIn = currentUserId.isNotBlank(),
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            cloudSyncState = syncState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OrdersUiState(
            services = services,
            isSignedIn = currentUserId.isNotBlank(),
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            cloudSyncState = if (currentUserId.isNotBlank()) {
                LaundryCloudSyncState.Syncing
            } else {
                LaundryCloudSyncState.LocalOnly
            }
        )
    )

    fun toggleServiceSelection(serviceId: String) {
        selectedServiceIdsFlow.update { current ->
            if (serviceId in current) current - serviceId else current + serviceId
        }
    }

    fun clearSelectedServices() {
        selectedServiceIdsFlow.value = emptySet()
    }

    fun setStatusFilter(status: LaundryOrderStatus?) {
        statusFilterFlow.value = status
    }

    fun syncNow() {
        if (currentUserId.isBlank()) {
            feedbackFlow.value = "Connectez-vous avec Google pour synchroniser dans le cloud."
            return
        }
        viewModelScope.launch {
            cloudSyncStateFlow.value = LaundryCloudSyncState.Syncing
            val result = repository.pushPendingLocalOrders(currentUserId)
            result.onSuccess { uploaded ->
                cloudSyncStateFlow.value = LaundryCloudSyncState.Synced(
                    syncedCount = uiState.value.allOrders.size,
                    lastSyncedAtMs = System.currentTimeMillis()
                )
                feedbackFlow.value = if (uploaded > 0) {
                    "$uploaded commande(s) synchronisée(s) dans le cloud."
                } else {
                    "Toutes les commandes sont déjà synchronisées."
                }
            }.onFailure { err ->
                cloudSyncStateFlow.value = LaundryCloudSyncState.Error(
                    err.localizedMessage ?: "Échec de la synchronisation cloud."
                )
                feedbackFlow.value = "Synchronisation reportée : vérifiez la connexion."
            }
        }
    }

    fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String = "",
        notes: String = "",
        customPriceXof: Long? = null
    ): Boolean {
        val trimmedName = customerName.trim()
        val chosenServices = services.filter { it.id in selectedServiceIdsFlow.value }
        if (chosenServices.isEmpty()) {
            feedbackFlow.value = "Sélectionnez au moins un service dans la grille."
            return false
        }
        if (trimmedName.isEmpty()) {
            feedbackFlow.value = "Veuillez renseigner le nom du client."
            return false
        }
        val finalPrice = (customPriceXof ?: chosenServices.sumOf { it.priceXof }).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.createOrder(
                customerName = trimmedName,
                customerPhone = customerPhone.trim(),
                customerAddress = customerAddress.trim(),
                serviceNames = chosenServices.map { it.name },
                serviceIds = chosenServices.map { it.id },
                priceXof = finalPrice,
                notes = notes.trim(),
                userId = currentUserId
            )
            selectedServiceIdsFlow.value = emptySet()
            feedbackFlow.value = if (currentUserId.isNotBlank()) {
                "Commande enregistrée et synchronisée pour $trimmedName."
            } else {
                "Commande enregistrée localement pour $trimmedName."
            }
        }
        return true
    }

    fun advanceOrderStatus(order: LaundryOrderEntity) {
        val next = LaundryOrderStatus.fromRaw(order.status).nextStatus() ?: return
        updateOrderStatus(order.id, next)
    }

    fun updateOrderStatus(orderId: Long, status: LaundryOrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status, userId = currentUserId)
            feedbackFlow.value = "Statut mis à jour : ${status.labelFr}."
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId, userId = currentUserId)
            feedbackFlow.value = "Commande #$orderId supprimée."
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}
