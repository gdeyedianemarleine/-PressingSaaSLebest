package com.example.feature.services

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DryCleaning
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Iron
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.database.LaundryCloudSyncState
import com.example.core.database.LaundryOrderEntity
import com.example.core.database.LaundryOrderStatus
import com.example.core.database.LaundryOrderSyncState
import com.example.core.design.EmptyStateView
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.formatXof
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun LaundryServicesOrderScreen(
    viewModel: OrdersViewModel,
    onFeedbackMessage: (String) -> Unit = {},
    onSignInWithGoogle: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (!msg.isNullOrBlank()) {
            onFeedbackMessage(msg)
            viewModel.clearFeedback()
        }
    }

    LaundryServicesOrderContent(
        state = state,
        onToggleService = viewModel::toggleServiceSelection,
        onClearSelection = viewModel::clearSelectedServices,
        onSelectStatusFilter = viewModel::setStatusFilter,
        onCreateOrder = { name, phone, address, notes, customPrice ->
            viewModel.createOrder(
                customerName = name,
                customerPhone = phone,
                customerAddress = address,
                notes = notes,
                customPriceXof = customPrice
            )
        },
        onAdvanceOrderStatus = viewModel::advanceOrderStatus,
        onDeleteOrder = viewModel::deleteOrder,
        onSyncNow = viewModel::syncNow,
        onSignInWithGoogle = onSignInWithGoogle
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LaundryServicesOrderContent(
    state: OrdersUiState,
    onToggleService: (String) -> Unit,
    onClearSelection: () -> Unit,
    onSelectStatusFilter: (LaundryOrderStatus?) -> Unit,
    onCreateOrder: (
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        notes: String,
        customPriceXof: Long?
    ) -> Boolean,
    onAdvanceOrderStatus: (LaundryOrderEntity) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    onSyncNow: () -> Unit = {},
    onSignInWithGoogle: (() -> Unit)? = null
) {
    var customerName by rememberSaveable { mutableStateOf("") }
    var customerPhone by rememberSaveable { mutableStateOf("") }
    var customerAddress by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var customPriceInput by rememberSaveable { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val computedPriceXof = state.selectedTotalPriceXof
    val effectivePriceXof = customPriceInput.trim().toLongOrNull() ?: computedPriceXof

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("laundry_services_grid")
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ServicesHeroBanner(
                selectedCount = state.selectedServiceIds.size,
                selectedTotalXof = effectivePriceXof,
                activeOrdersCount = state.activeOrdersCount,
                totalRevenueXof = state.totalRevenueXof,
                isSignedIn = state.isSignedIn
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            CloudSyncStatusBanner(
                isSignedIn = state.isSignedIn,
                userDisplayName = state.userDisplayName,
                userEmail = state.userEmail,
                syncState = state.cloudSyncState,
                pendingCount = state.pendingSyncCount,
                onSyncNow = onSyncNow,
                onSignInWithGoogle = onSignInWithGoogle
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "Services de pressing",
                subtitle = "Sélectionnez lavage, nettoyage à sec, repassage et options",
                actionText = if (state.selectedServiceIds.isNotEmpty()) "Effacer" else null,
                onAction = if (state.selectedServiceIds.isNotEmpty()) onClearSelection else null
            )
        }

        items(
            items = state.services,
            key = { it.id }
        ) { service ->
            val isSelected = service.id in state.selectedServiceIds
            LaundryServiceGridCard(
                service = service,
                selected = isSelected,
                onClick = {
                    formError = null
                    onToggleService(service.id)
                }
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            OrderComposerCard(
                selectedServices = state.selectedServices,
                computedTotalXof = computedPriceXof,
                customerName = customerName,
                onCustomerNameChange = {
                    customerName = it
                    formError = null
                },
                customerPhone = customerPhone,
                onCustomerPhoneChange = { customerPhone = it },
                customerAddress = customerAddress,
                onCustomerAddressChange = { customerAddress = it },
                notes = notes,
                onNotesChange = { notes = it },
                customPriceInput = customPriceInput,
                onCustomPriceChange = { input ->
                    customPriceInput = input.filter { it.isDigit() }
                },
                formError = formError,
                onRemoveService = onToggleService,
                onSubmit = {
                    if (state.selectedServices.isEmpty()) {
                        formError = "Sélectionnez au moins un service ci-dessus."
                        return@OrderComposerCard
                    }
                    if (customerName.trim().isEmpty()) {
                        formError = "Le nom du client est requis."
                        return@OrderComposerCard
                    }
                    val created = onCreateOrder(
                        customerName,
                        customerPhone,
                        customerAddress,
                        notes,
                        customPriceInput.trim().toLongOrNull()
                    )
                    if (created) {
                        customerName = ""
                        customerPhone = ""
                        customerAddress = ""
                        notes = ""
                        customPriceInput = ""
                        formError = null
                    }
                }
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Commandes enregistrées (${state.filteredOrders.size})",
                    subtitle = if (state.isSignedIn) {
                        "Sauvegardées dans le cloud et synchronisées sur tous vos appareils"
                    } else {
                        "Suivi local des services, clients, statuts et prix"
                    }
                )
                OrderStatusFilterRow(
                    selectedFilter = state.statusFilter,
                    onSelectFilter = onSelectStatusFilter
                )
            }
        }

        if (state.filteredOrders.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStateView(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "Aucune commande dans cette vue",
                    description = "Touchez les services dans la grille ci-dessus puis renseignez le client pour démarrer le suivi."
                )
            }
        } else {
            items(
                items = state.filteredOrders,
                key = { "order_${it.id}" },
                span = { GridItemSpan(maxLineSpan) }
            ) { order ->
                TrackedLaundryOrderCard(
                    order = order,
                    onAdvanceStatus = { onAdvanceOrderStatus(order) },
                    onDelete = { onDeleteOrder(order.id) }
                )
            }
        }
    }
}

@Composable
private fun ServicesHeroBanner(
    selectedCount: Int,
    selectedTotalXof: Long,
    activeOrdersCount: Int,
    totalRevenueXof: Long,
    isSignedIn: Boolean
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(MidnightNavy, RoyalBlue)))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Services & Commandes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSignedIn) {
                                "Synchronisation cloud Google active multi-appareils"
                            } else {
                                "Sélection rapide & suivi local hors connexion"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = TurquoiseTeal,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "$selectedCount sélectionné(s)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("selected_services_badge")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroMetricPill(
                        label = "Panier actuel",
                        value = selectedTotalXof.formatXof(),
                        tag = "selected_services_total",
                        modifier = Modifier.weight(1f)
                    )
                    HeroMetricPill(
                        label = "En cours",
                        value = "$activeOrdersCount cmd",
                        tag = "active_orders_count",
                        modifier = Modifier.weight(0.8f)
                    )
                    HeroMetricPill(
                        label = "Volume suivi",
                        value = totalRevenueXof.formatXof(),
                        tag = "tracked_orders_revenue",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(tag)
            )
        }
    }
}

@Composable
private fun CloudSyncStatusBanner(
    isSignedIn: Boolean,
    userDisplayName: String,
    userEmail: String,
    syncState: LaundryCloudSyncState,
    pendingCount: Int,
    onSyncNow: () -> Unit,
    onSignInWithGoogle: (() -> Unit)?
) {
    val (statusIcon, statusTint, statusLabel) = when {
        !isSignedIn -> Triple(Icons.Filled.CloudOff, WarningAmber, "Mode local uniquement")
        syncState is LaundryCloudSyncState.Syncing -> Triple(Icons.Filled.CloudSync, RoyalBlue, "Synchronisation cloud...")
        syncState is LaundryCloudSyncState.Error -> Triple(Icons.Filled.CloudOff, ErrorRed, syncState.message)
        pendingCount > 0 -> Triple(Icons.Filled.CloudUpload, WarningAmber, "$pendingCount commande(s) en attente")
        else -> Triple(Icons.Filled.CloudDone, SuccessGreen, "Cloud synchronisé multi-appareils")
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, statusTint.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_sync_status_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = statusTint.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = statusLabel,
                        tint = statusTint,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("cloud_sync_status_label")
                    )
                    Text(
                        text = if (isSignedIn) {
                            userEmail.ifBlank { userDisplayName.ifBlank { "Compte Google connecté" } }
                        } else {
                            "Connectez-vous avec Google pour sauvegarder et synchroniser vos commandes."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))
            if (isSignedIn) {
                OutlinedButton(
                    onClick = onSyncNow,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sync_orders_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = "Synchroniser maintenant",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Sync", maxLines = 1)
                }
            } else if (onSignInWithGoogle != null) {
                Button(
                    onClick = onSignInWithGoogle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("services_google_sign_in_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = "Se connecter avec Google",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Google", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LaundryServiceGridCard(
    service: LaundryServiceOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) TurquoiseTeal else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        label = "service_border_color"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        label = "service_border_width"
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "service_container_color"
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 148.dp)
            .semantics { this.selected = selected }
            .testTag("service_tile_${service.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (selected) TurquoiseTeal.copy(alpha = 0.2f) else RoyalBlue.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = service.icon.toImageVector(),
                        contentDescription = service.name,
                        tint = if (selected) TurquoiseTeal else RoyalBlue,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(22.dp)
                    )
                }
                Icon(
                    imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (selected) "${service.name} sélectionné" else "Sélectionner ${service.name}",
                    tint = if (selected) TurquoiseTeal else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = service.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = service.priceXof.formatXof(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) TurquoiseTeal else MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = service.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderComposerCard(
    selectedServices: List<LaundryServiceOption>,
    computedTotalXof: Long,
    customerName: String,
    onCustomerNameChange: (String) -> Unit,
    customerPhone: String,
    onCustomerPhoneChange: (String) -> Unit,
    customerAddress: String,
    onCustomerAddressChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    customPriceInput: String,
    onCustomPriceChange: (String) -> Unit,
    formError: String?,
    onRemoveService: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_composer_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nouvelle commande client",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = (customPriceInput.trim().toLongOrNull() ?: computedTotalXof).formatXof(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TurquoiseTeal
                )
            }

            if (selectedServices.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedServices.forEach { svc ->
                        InputChip(
                            selected = true,
                            onClick = { onRemoveService(svc.id) },
                            label = { Text("${svc.name} (${svc.priceXof.formatXof()})") },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Retirer ${svc.name}",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = "Touchez un ou plusieurs services dans la grille pour composer la commande.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = onCustomerNameChange,
                label = { Text("Nom du client *") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_customer_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = onCustomerPhoneChange,
                    label = { Text("Téléphone") },
                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("order_customer_phone_input")
                )
                OutlinedTextField(
                    value = customPriceInput,
                    onValueChange = onCustomPriceChange,
                    label = { Text("Prix FCFA") },
                    placeholder = { Text(computedTotalXof.toString()) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("order_price_input")
                )
            }

            OutlinedTextField(
                value = customerAddress,
                onValueChange = onCustomerAddressChange,
                label = { Text("Quartier / Adresse (optionnel)") },
                leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_customer_address_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Consignes particulières (optionnel)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_notes_input")
            )

            if (!formError.isNullOrBlank()) {
                Text(
                    text = formError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("order_form_error")
                )
            }

            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_order_button")
            ) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Enregistrer la commande",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OrderStatusFilterRow(
    selectedFilter: LaundryOrderStatus?,
    onSelectFilter: (LaundryOrderStatus?) -> Unit
) {
    val filters = listOf<LaundryOrderStatus?>(
        null,
        LaundryOrderStatus.PENDING,
        LaundryOrderStatus.IN_PROGRESS,
        LaundryOrderStatus.READY,
        LaundryOrderStatus.DELIVERED
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filters, key = { it?.name ?: "ALL" }) { status ->
            val label = status?.labelFr ?: "Toutes"
            val tagKey = status?.name?.lowercase() ?: "all"
            FilterChip(
                selected = selectedFilter == status,
                onClick = { onSelectFilter(status) },
                label = { Text(label) },
                modifier = Modifier.testTag("order_filter_$tagKey")
            )
        }
    }
}

@Composable
private fun TrackedLaundryOrderCard(
    order: LaundryOrderEntity,
    onAdvanceStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val status = LaundryOrderStatus.fromRaw(order.status)
    val syncState = LaundryOrderSyncState.fromRaw(order.syncState)
    val statusColor = when (status) {
        LaundryOrderStatus.PENDING -> WarningAmber
        LaundryOrderStatus.IN_PROGRESS -> RoyalBlue
        LaundryOrderStatus.READY -> TurquoiseTeal
        LaundryOrderStatus.DELIVERED -> SuccessGreen
        LaundryOrderStatus.CANCELLED -> ErrorRed
    }
    val (syncIcon, syncColor) = when (syncState) {
        LaundryOrderSyncState.SYNCED -> Icons.Filled.CloudDone to SuccessGreen
        LaundryOrderSyncState.SYNCING -> Icons.Filled.CloudSync to RoyalBlue
        LaundryOrderSyncState.SYNC_ERROR -> Icons.Filled.CloudOff to ErrorRed
        LaundryOrderSyncState.LOCAL_ONLY -> Icons.Filled.CloudUpload to WarningAmber
    }
    val nextAction = status.nextActionLabel()

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracked_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "CMD #${order.id}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    StatusChip(label = status.labelFr, color = statusColor)
                    StatusChip(
                        label = syncState.labelFr,
                        color = syncColor,
                        icon = syncIcon,
                        modifier = Modifier.testTag("order_sync_badge_${order.id}")
                    )
                }
                Text(
                    text = order.priceXof.formatXof(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = buildString {
                    append(order.customerName)
                    if (order.customerPhone.isNotBlank()) {
                        append(" • ")
                        append(order.customerPhone)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (order.customerAddress.isNotBlank()) {
                Text(
                    text = order.customerAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = order.servicesSummary,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            if (order.notes.isNotBlank()) {
                Text(
                    text = "Note : ${order.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (nextAction != null) {
                    Button(
                        onClick = onAdvanceStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = statusColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("order_advance_${order.id}")
                    ) {
                        Text(nextAction, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Commande clôturée",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("order_delete_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Supprimer commande #${order.id}",
                        tint = ErrorRed
                    )
                }
            }
        }
    }
}

private fun LaundryServiceIcon.toImageVector(): ImageVector = when (this) {
    LaundryServiceIcon.WASHING -> Icons.Filled.LocalLaundryService
    LaundryServiceIcon.DRY_CLEANING -> Icons.Filled.DryCleaning
    LaundryServiceIcon.IRONING -> Icons.Filled.Iron
    LaundryServiceIcon.STAIN_REMOVAL -> Icons.Filled.CleaningServices
    LaundryServiceIcon.EXPRESS -> Icons.Filled.Bolt
    LaundryServiceIcon.DELICATE -> Icons.Filled.Checkroom
    LaundryServiceIcon.FOLDING -> Icons.Filled.Inventory2
    LaundryServiceIcon.HOME_LINEN -> Icons.Filled.Bed
}
