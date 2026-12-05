package com.example.feature.orders

import android.graphics.Bitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.design.GarmentGalleryRegistry
import com.example.core.design.PhotoAttachBar
import com.example.core.design.SectionHeader
import com.example.core.design.StickyBottomActionBar
import com.example.core.design.UnsavedDraftBackHandler
import com.example.core.design.pressBounce
import com.example.core.model.AppPermission
import com.example.core.model.CatalogItem
import com.example.core.model.Customer
import com.example.core.model.PaymentMethod
import com.example.core.model.ServiceType
import com.example.core.model.formatXof
import com.example.core.network.OrderLineDraftInput
import com.example.feature.catalog.GarmentDraftSubmission
import com.example.feature.catalog.GarmentGalleryPickerDialog
import com.example.feature.catalog.GarmentPriceEditorDialog
import com.example.ui.AiUiState
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.saveCatalogItem
import com.example.ui.saveCustomer
import com.example.ui.saveOrderDraftOffline
import com.example.ui.submitNewOrder
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber
import java.util.UUID

data class CounterOrderSubmission(
    val customer: Customer,
    val lines: List<OrderLineDraftInput>,
    val express: Boolean,
    val discountXof: Long,
    val deliveryFeeXof: Long,
    val paidXof: Long,
    val paymentMethod: String,
    val paymentRef: String,
    val notes: String,
    val idempotencyKey: String
)

@Composable
fun NewOrderScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    initialCustomerId: String? = null,
    onBack: () -> Unit = {},
    onOrderCreated: (String) -> Unit
) {
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    CounterOrderScreenContent(
        state = state,
        busy = busy,
        aiState = aiState,
        initialCustomerId = initialCustomerId,
        onBack = onBack,
        onSwitchTenant = { tenantId -> viewModel.switchActiveTenant(tenantId) },
        onQuickCreateCustomer = { name, phone ->
            viewModel.saveCustomer(
                existingId = null,
                name = name,
                phonePrimary = phone,
                phoneSecondary = "",
                address = "",
                quarter = "",
                email = "",
                customerType = "PARTICULIER",
                preferences = "",
                consentSms = true,
                consentWhatsapp = true
            )
        },
        onSaveCatalogGarment = { existing, draft, onSaved ->
            viewModel.saveCatalogItem(
                existing = existing,
                name = draft.name,
                category = draft.category,
                pricingMode = draft.pricingMode,
                washPriceXof = draft.washPriceXof,
                ironPriceXof = draft.ironPriceXof,
                dryCleanPriceXof = draft.dryCleanPriceXof,
                expressExtraXof = draft.expressExtraXof,
                stainExtraXof = draft.stainExtraXof,
                proPriceXof = draft.proPriceXof,
                active = draft.active,
                imageKey = draft.imageKey,
                customPhotoUri = draft.customPhotoUri,
                onSaved = onSaved
            )
        },
        onAnalyzePhotoWithAi = { bmp, articleHint ->
            viewModel.analyzeGarmentPhotoWithAi(bmp, articleHint)
        },
        onResetAiState = { viewModel.resetAiState() },
        onSaveDraftOffline = { cust, lines, express, discountXof, deliveryFeeXof, paidXof, notes ->
            viewModel.saveOrderDraftOffline(
                customer = cust,
                lines = lines,
                express = express,
                discountXof = discountXof,
                deliveryFeeXof = deliveryFeeXof,
                paidXof = paidXof,
                notes = notes
            )
        },
        onSubmitOrder = { sub ->
            viewModel.submitNewOrder(
                customer = sub.customer,
                lines = sub.lines,
                express = sub.express,
                discountXof = sub.discountXof,
                deliveryFeeXof = sub.deliveryFeeXof,
                paidXof = sub.paidXof,
                paymentMethod = sub.paymentMethod,
                paymentRef = sub.paymentRef,
                notes = sub.notes,
                idempotencyKey = sub.idempotencyKey,
                onCreated = onOrderCreated
            )
        }
    )
}

@Composable
fun CounterOrderScreenContent(
    state: PressingAppUiState,
    busy: Boolean = false,
    aiState: AiUiState = AiUiState.Idle,
    initialCustomerId: String? = null,
    onBack: () -> Unit = {},
    onSwitchTenant: (String) -> Unit = {},
    onQuickCreateCustomer: (name: String, phone: String) -> Unit = { _, _ -> },
    onSaveCatalogGarment: (existing: CatalogItem?, draft: GarmentDraftSubmission, onSaved: (String) -> Unit) -> Unit = { _, _, _ -> },
    onAnalyzePhotoWithAi: (Bitmap, String) -> Unit = { _, _ -> },
    onResetAiState: () -> Unit = {},
    onSaveDraftOffline: (
        customer: Customer,
        lines: List<OrderLineDraftInput>,
        express: Boolean,
        discountXof: Long,
        deliveryFeeXof: Long,
        paidXof: Long,
        notes: String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onSubmitOrder: (CounterOrderSubmission) -> Unit = {}
) {
    var selectedCustomer by remember {
        mutableStateOf<Customer?>(
            state.core.customers.firstOrNull { it.id == initialCustomerId && !it.archived }
                ?: state.core.customers.firstOrNull { !it.archived }
        )
    }
    LaunchedEffect(initialCustomerId, state.core.customers) {
        if (!initialCustomerId.isNullOrBlank()) {
            state.core.customers.firstOrNull { it.id == initialCustomerId && !it.archived }?.let {
                selectedCustomer = it
            }
        } else if (selectedCustomer == null) {
            selectedCustomer = state.core.customers.firstOrNull { !it.archived }
        }
    }

    var showQuickCustomer by remember { mutableStateOf(false) }
    var quickCustName by remember { mutableStateOf("") }
    var quickCustPhone by remember { mutableStateOf("") }

    val lines = remember { mutableStateListOf<OrderLineDraftInput>() }
    var catalogSearch by remember { mutableStateOf("") }
    var selectedCatalogId by remember { mutableStateOf(state.core.catalogItems.firstOrNull()?.id.orEmpty()) }
    var customArticleName by remember { mutableStateOf("") }
    var customPriceText by remember { mutableStateOf("") }
    var customGalleryImageKey by remember { mutableStateOf("") }
    var showCreateGarmentDialog by remember { mutableStateOf(false) }
    var editingCatalogItem by remember { mutableStateOf<CatalogItem?>(null) }
    var showCounterGalleryPicker by remember { mutableStateOf(false) }

    var selectedService by remember { mutableStateOf(ServiceType.LAVAGE_REPASSAGE) }
    var quantityText by remember { mutableStateOf("1") }
    var supplementText by remember { mutableStateOf("0") }
    var colorText by remember { mutableStateOf("") }
    var materialText by remember { mutableStateOf("") }
    var stainsNote by remember { mutableStateOf("") }
    var tearsNote by remember { mutableStateOf("") }
    var accessoriesNote by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var express by remember { mutableStateOf(false) }
    var discountText by remember { mutableStateOf("0") }
    var deliveryFeeText by remember { mutableStateOf("0") }
    var paidText by remember { mutableStateOf("0") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.ESPECES) }
    var paymentRef by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val idempotencyKey = remember { "ord_idk_${UUID.randomUUID()}" }

    val isProCustomer = selectedCustomer?.customerType == "ENTREPRISE"
    val taxRate = state.core.tenant?.taxRatePercent ?: 0.0
    val rawDiscount = discountText.toLongOrNull() ?: 0L
    val deliveryFee = deliveryFeeText.toLongOrNull() ?: 0L
    val rawPaid = paidText.toLongOrNull() ?: 0L

    // Real-time order totals updated immediately on every line, quantity, express, discount, delivery, or deposit change
    val totals = PressingCalculations.calculateOrderTotals(
        lines = lines,
        discountXof = rawDiscount,
        taxRatePercent = taxRate,
        deliveryFeeXof = deliveryFee,
        paidXof = rawPaid
    )
    val maxDiscPct = state.maxDiscountPercent
    val maxAllowedDiscount = (totals.subtotalXof * maxDiscPct) / 100L
    val discountExceeded = rawDiscount > maxAllowedDiscount && totals.subtotalXof > 0L
    val canSubmit = selectedCustomer != null && lines.isNotEmpty() && !discountExceeded && !busy
    val canManageCatalog = state.can(AppPermission.MANAGE_CATALOG)

    val filteredCatalog = remember(state.core.catalogItems, catalogSearch) {
        val q = catalogSearch.trim()
        if (q.isBlank()) {
            state.core.catalogItems
        } else {
            state.core.catalogItems.filter {
                it.name.contains(q, ignoreCase = true) || it.category.contains(q, ignoreCase = true)
            }
        }
    }

    // Live preview for the item currently being configured before tapping "Ajouter"
    val activeCat = state.core.catalogItems.firstOrNull { it.id == selectedCatalogId }
    val draftQty = (quantityText.toLongOrNull() ?: 1L).coerceAtLeast(1L)
    val draftUnitPrice = if (customArticleName.isNotBlank()) {
        customPriceText.toLongOrNull() ?: (activeCat?.priceForService(selectedService, isProCustomer) ?: 500L)
    } else {
        activeCat?.priceForService(selectedService, isProCustomer) ?: 500L
    }
    val draftManualSup = (supplementText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val draftExpressExtra = if (express && customArticleName.isBlank()) (activeCat?.expressExtraXof ?: 0L) * draftQty else 0L
    val draftLinePreviewTotal = (draftUnitPrice * draftQty) + draftManualSup + draftExpressExtra

    fun quickAddCatalogItem(item: CatalogItem) {
        val unitPrice = item.priceForService(selectedService, isProCustomer)
        val expressPerUnit = if (express) item.expressExtraXof else 0L
        val existingIdx = lines.indexOfFirst {
            it.catalogItemId == item.id &&
                it.serviceType == selectedService.name &&
                it.color.isBlank() &&
                it.stainsNote.isBlank()
        }
        if (existingIdx >= 0) {
            val prev = lines[existingIdx]
            val nextQty = prev.quantity + 1L
            lines[existingIdx] = prev.copy(
                quantity = nextQty,
                supplementsXof = prev.supplementsXof + expressPerUnit
            )
        } else {
            lines.add(
                OrderLineDraftInput(
                    catalogItemId = item.id,
                    articleName = item.name,
                    serviceType = selectedService.name,
                    quantity = 1L,
                    unitPriceXof = unitPrice,
                    supplementsXof = expressPerUnit
                )
            )
        }
        selectedCatalogId = item.id
        customArticleName = ""
        customGalleryImageKey = ""
    }

    fun updateLineQuantity(index: Int, delta: Long) {
        if (index !in lines.indices) return
        val current = lines[index]
        val nextQty = current.quantity + delta
        if (nextQty <= 0L) {
            lines.removeAt(index)
            return
        }
        val linked = state.core.catalogItems.firstOrNull { it.id == current.catalogItemId }
        val expressDelta = if (express && linked != null) linked.expressExtraXof * delta else 0L
        lines[index] = current.copy(
            quantity = nextQty,
            supplementsXof = (current.supplementsXof + expressDelta).coerceAtLeast(0L)
        )
    }

    fun toggleExpress(enabled: Boolean) {
        if (express == enabled) return
        express = enabled
        lines.forEachIndexed { idx, line ->
            val linked = state.core.catalogItems.firstOrNull { it.id == line.catalogItemId }
            if (linked != null && linked.expressExtraXof > 0L) {
                val delta = linked.expressExtraXof * line.quantity
                val updatedSup = if (enabled) {
                    line.supplementsXof + delta
                } else {
                    (line.supplementsXof - delta).coerceAtLeast(0L)
                }
                lines[idx] = line.copy(supplementsXof = updatedSup)
            }
        }
    }

    UnsavedDraftBackHandler(
        hasUnsavedChanges = lines.isNotEmpty() || customArticleName.isNotBlank() || notes.isNotBlank(),
        onSaveDraft = selectedCustomer?.takeIf { lines.isNotEmpty() }?.let { cust ->
            {
                onSaveDraftOffline(cust, lines.toList(), express, rawDiscount, deliveryFee, rawPaid, notes)
                onBack()
            }
        },
        onDiscardAndBack = onBack
    )

    Scaffold(
        modifier = Modifier.testTag("counter_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StickyBottomActionBar {
                OutlinedButton(
                    enabled = selectedCustomer != null && lines.isNotEmpty(),
                    onClick = {
                        onSaveDraftOffline(
                            selectedCustomer!!,
                            lines.toList(),
                            express,
                            rawDiscount,
                            deliveryFee,
                            rawPaid,
                            notes
                        )
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.CloudOff, contentDescription = "Enregistrer en brouillon")
                    Spacer(Modifier.width(4.dp))
                    Text("Brouillon")
                }
                Button(
                    enabled = canSubmit,
                    onClick = {
                        onSubmitOrder(
                            CounterOrderSubmission(
                                customer = selectedCustomer!!,
                                lines = lines.toList(),
                                express = express,
                                discountXof = rawDiscount,
                                deliveryFeeXof = deliveryFee,
                                paidXof = rawPaid,
                                paymentMethod = paymentMethod.name,
                                paymentRef = paymentRef,
                                notes = notes,
                                idempotencyKey = idempotencyKey
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .pressBounce()
                        .testTag("validate_order_button")
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Valider (${totals.totalXof.formatXof()})")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .testTag("counter_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CounterLiveTotalHeaderCard(
                        pressingName = state.core.tenant?.name?.ifBlank { "Pressing Pro" } ?: "Pressing Pro",
                        roleLabel = state.currentRole.labelFr,
                        totals = totals,
                        lineCount = lines.size,
                        express = express
                    )
                }

                if (state.isPlatformSuperAdmin && state.saasAdmin.allTenants.isNotEmpty()) {
                    item {
                        SuperAdminCounterTenantSelector(
                            tenants = state.saasAdmin.allTenants,
                            activeTenantId = state.activeTenantId,
                            onSelectTenant = onSwitchTenant
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = "1. Client",
                        actionText = if (showQuickCustomer) "Annuler" else "+ Nouveau rapide",
                        onAction = { showQuickCustomer = !showQuickCustomer }
                    )
                    if (showQuickCustomer) {
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = quickCustName,
                                    onValueChange = { quickCustName = it },
                                    label = { Text("Nom complet *") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("counter_quick_customer_name")
                                )
                                OutlinedTextField(
                                    value = quickCustPhone,
                                    onValueChange = { quickCustPhone = it },
                                    label = { Text("Téléphone *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("counter_quick_customer_phone")
                                )
                                Button(
                                    enabled = quickCustName.trim().length >= 2 && quickCustPhone.trim().length >= 4,
                                    onClick = {
                                        onQuickCreateCustomer(quickCustName, quickCustPhone)
                                        showQuickCustomer = false
                                        quickCustName = ""
                                        quickCustPhone = ""
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("counter_quick_customer_save")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Enregistrer ce client")
                                }
                            }
                        }
                    } else {
                        val activeCustomers = state.core.customers.filter { !it.archived }
                        if (activeCustomers.isEmpty()) {
                            Text(
                                "Aucun client enregistré. Cliquez sur '+ Nouveau rapide' ci-dessus.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber
                            )
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                activeCustomers.forEach { cust ->
                                    FilterChip(
                                        selected = selectedCustomer?.id == cust.id,
                                        onClick = { selectedCustomer = cust },
                                        label = { Text("${cust.name} (${cust.phonePrimary})") },
                                        modifier = Modifier.testTag("counter_customer_chip_${cust.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(title = "2. Ajouter des articles & calcul instantané")
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Catalogue (${filteredCatalog.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { showCounterGalleryPicker = true },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .testTag("counter_browse_gallery_btn")
                                    ) {
                                        Icon(Icons.Filled.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Galerie (${GarmentGalleryRegistry.allAssets.size})",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (canManageCatalog) {
                                        OutlinedButton(
                                            onClick = { showCreateGarmentDialog = true },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 40.dp)
                                                .testTag("counter_add_garment_btn")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Vêtement", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }

                            if (state.core.catalogItems.size > 4) {
                                OutlinedTextField(
                                    value = catalogSearch,
                                    onValueChange = { catalogSearch = it },
                                    label = { Text("Filtrer le catalogue comptoir") },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("counter_catalog_search")
                                )
                            }

                            Text("Prestation active", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ServiceType.entries.forEach { srv ->
                                    FilterChip(
                                        selected = selectedService == srv,
                                        onClick = { selectedService = srv },
                                        label = { Text(srv.labelFr) },
                                        modifier = Modifier.testTag("counter_service_${srv.name.lowercase()}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredCatalog.forEach { item ->
                                    val isSelected = selectedCatalogId == item.id && customArticleName.isBlank()
                                    CounterQuickCatalogCard(
                                        item = item,
                                        service = selectedService,
                                        isProCustomer = isProCustomer,
                                        isSelected = isSelected,
                                        onSelect = {
                                            selectedCatalogId = item.id
                                            customArticleName = ""
                                            customGalleryImageKey = ""
                                        },
                                        onQuickAdd = { quickAddCatalogItem(item) }
                                    )
                                }
                            }

                            if (activeCat != null && customArticleName.isBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GarmentCatalogThumbnail(
                                            articleName = activeCat.name,
                                            category = activeCat.category,
                                            imageKey = activeCat.imageKey,
                                            customPhotoUri = activeCat.customPhotoUri,
                                            size = 50.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(activeCat.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${activeCat.category} • ${activeCat.priceForService(selectedService, isProCustomer).formatXof()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (canManageCatalog) {
                                            IconButton(
                                                onClick = { editingCatalogItem = activeCat },
                                                modifier = Modifier.testTag("counter_edit_garment_btn")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Modifier ${activeCat.name}")
                                            }
                                        }
                                    }
                                }
                            } else if (customArticleName.isNotBlank() && customGalleryImageKey.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GarmentCatalogThumbnail(
                                            articleName = customArticleName,
                                            category = "",
                                            imageKey = customGalleryImageKey,
                                            size = 48.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(customArticleName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Modèle galerie • ${draftUnitPrice.formatXof()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = customArticleName,
                                    onValueChange = {
                                        customArticleName = it
                                        if (it.isBlank()) customGalleryImageKey = ""
                                    },
                                    label = { Text("Ou article personnalisé") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("counter_custom_article_input")
                                )
                                OutlinedTextField(
                                    value = customPriceText,
                                    onValueChange = { customPriceText = it.filter(Char::isDigit) },
                                    label = { Text("PU (F)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .testTag("counter_custom_price_input")
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = quantityText,
                                    onValueChange = { quantityText = it.filter(Char::isDigit) },
                                    label = { Text("Quantité") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("new_order_qty_input")
                                )
                                OutlinedTextField(
                                    value = supplementText,
                                    onValueChange = { supplementText = it.filter(Char::isDigit) },
                                    label = { Text("Supplément (F)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("counter_supplement_input")
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = colorText,
                                    onValueChange = { colorText = it },
                                    label = { Text("Couleur") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = materialText,
                                    onValueChange = { materialText = it },
                                    label = { Text("Matière") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = stainsNote,
                                onValueChange = { stainsNote = it },
                                label = { Text("Taches / État initial / Défauts") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = tearsNote,
                                    onValueChange = { tearsNote = it },
                                    label = { Text("Déchirures / Boutons") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = accessoriesNote,
                                    onValueChange = { accessoriesNote = it },
                                    label = { Text("Accessoires (ceinture...)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            PhotoAttachBar(
                                currentUri = photoUri,
                                onPhotoSelected = { uri, bmp ->
                                    photoUri = uri
                                    photoBitmap = bmp
                                }
                            )

                            if (photoBitmap != null) {
                                OutlinedButton(
                                    onClick = {
                                        onAnalyzePhotoWithAi(
                                            photoBitmap!!,
                                            customArticleName.ifBlank { activeCat?.name.orEmpty() }
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Analyser la photo avec l'IA")
                                }
                            }

                            when (val ai = aiState) {
                                is AiUiState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Analyse en cours...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                is AiUiState.GarmentSuggested -> {
                                    Surface(
                                        color = TurquoiseTeal.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Suggestion automatique (à vérifier) :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text("${ai.suggestion.suggestedCategory} • ${ai.suggestion.suggestedColor} • ${ai.suggestion.suggestedMaterial}", style = MaterialTheme.typography.bodySmall)
                                            Text("Défauts : ${ai.suggestion.possibleDefects}", style = MaterialTheme.typography.bodySmall)
                                            Button(onClick = {
                                                colorText = ai.suggestion.suggestedColor
                                                materialText = ai.suggestion.suggestedMaterial
                                                stainsNote = ai.suggestion.possibleDefects
                                                state.core.catalogItems.firstOrNull {
                                                    it.name.equals(ai.suggestion.suggestedCategory, ignoreCase = true)
                                                }?.let { selectedCatalogId = it.id }
                                                onResetAiState()
                                            }) {
                                                Icon(Icons.Filled.Check, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Confirmer & appliquer")
                                            }
                                        }
                                    }
                                }
                                is AiUiState.Error -> {
                                    Text(ai.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                }
                                else -> Unit
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Aperçu ligne ($draftQty × ${draftUnitPrice.formatXof()})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(
                                        text = draftLinePreviewTotal.formatXof(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("counter_draft_line_preview")
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val articleName = customArticleName.trim().ifBlank { activeCat?.name ?: "Article" }
                                    lines.add(
                                        OrderLineDraftInput(
                                            catalogItemId = if (customArticleName.isBlank()) (activeCat?.id.orEmpty()) else "",
                                            articleName = articleName,
                                            serviceType = selectedService.name,
                                            quantity = draftQty,
                                            unitPriceXof = draftUnitPrice,
                                            supplementsXof = draftManualSup + draftExpressExtra,
                                            color = colorText,
                                            material = materialText,
                                            stainsNote = stainsNote,
                                            tearsNote = tearsNote,
                                            accessories = accessoriesNote,
                                            beforePhotoUri = photoUri
                                        )
                                    )
                                    customArticleName = ""
                                    customPriceText = ""
                                    customGalleryImageKey = ""
                                    quantityText = "1"
                                    supplementText = "0"
                                    colorText = ""
                                    materialText = ""
                                    stainsNote = ""
                                    tearsNote = ""
                                    accessoriesNote = ""
                                    photoUri = ""
                                    photoBitmap = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .pressBounce()
                                    .testTag("add_order_line_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Ajouter à la commande (${draftLinePreviewTotal.formatXof()})")
                            }
                        }
                    }
                }

                if (lines.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Panier comptoir (${lines.size} ligne(s) • ${totals.itemCount} pièce(s))",
                            subtitle = "Ajustez les quantités pour recalculer le total en direct"
                        )
                    }
                    itemsIndexed(lines) { index, ln ->
                        CounterCartLineCard(
                            index = index,
                            line = ln,
                            linkedCatalog = state.core.catalogItems.firstOrNull { it.id == ln.catalogItemId },
                            onDecrement = { updateLineQuantity(index, -1L) },
                            onIncrement = { updateLineQuantity(index, +1L) },
                            onRemove = { lines.removeAt(index) }
                        )
                    }
                }

                item {
                    SectionHeader(title = "3. Tarification FCFA & Règlement")
                    Card(shape = RoundedCornerShape(14.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Traitement Express (12h)")
                                Switch(
                                    checked = express,
                                    onCheckedChange = { toggleExpress(it) },
                                    modifier = Modifier.testTag("counter_express_switch")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = discountText,
                                    onValueChange = { discountText = it.filter(Char::isDigit) },
                                    label = { Text("Remise (max $maxDiscPct%)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("counter_discount_input")
                                )
                                OutlinedTextField(
                                    value = deliveryFeeText,
                                    onValueChange = { deliveryFeeText = it.filter(Char::isDigit) },
                                    label = { Text("Livraison (F)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("counter_delivery_fee_input")
                                )
                            }
                            if (discountExceeded) {
                                Text(
                                    "Votre rôle autorise une remise maximale de $maxDiscPct% (${maxAllowedDiscount.formatXof()}).",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedTextField(
                                value = paidText,
                                onValueChange = { paidText = it.filter(Char::isDigit) },
                                label = { Text("Acompte versé (FCFA)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_order_paid_input")
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PaymentMethod.entries.forEach { pm ->
                                    FilterChip(
                                        selected = paymentMethod == pm,
                                        onClick = { paymentMethod = pm },
                                        label = { Text(pm.labelFr) }
                                    )
                                }
                            }
                            if (paymentMethod != PaymentMethod.ESPECES && rawPaid > 0L) {
                                OutlinedTextField(
                                    value = paymentRef,
                                    onValueChange = { paymentRef = it },
                                    label = { Text("Référence ${paymentMethod.labelFr}") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Remarques réception") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider()
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sous-total")
                                Text(totals.subtotalXof.formatXof())
                            }
                            if (totals.taxXof > 0L) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("TVA ($taxRate%)")
                                    Text(totals.taxXof.formatXof())
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("TOTAL NET", fontWeight = FontWeight.Bold)
                                Text(
                                    totals.totalXof.formatXof(),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("counter_summary_total_value")
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Reste à payer")
                                Text(totals.balanceXof.formatXof(), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showCounterGalleryPicker) {
        GarmentGalleryPickerDialog(
            selectedImageKey = customGalleryImageKey.ifBlank { activeCat?.imageKey.orEmpty() },
            onSelectAsset = { asset ->
                val matchingCatalog = state.core.catalogItems.firstOrNull {
                    it.imageKey == asset.id || it.name.equals(asset.labelFr, ignoreCase = true)
                }
                if (matchingCatalog != null) {
                    selectedCatalogId = matchingCatalog.id
                    customArticleName = ""
                    customGalleryImageKey = ""
                } else {
                    customArticleName = asset.labelFr
                    customPriceText = asset.suggestedWashPriceXof.toString()
                    customGalleryImageKey = asset.id
                }
                showCounterGalleryPicker = false
            },
            onDismiss = { showCounterGalleryPicker = false }
        )
    }

    if (canManageCatalog && (showCreateGarmentDialog || editingCatalogItem != null)) {
        GarmentPriceEditorDialog(
            existing = editingCatalogItem,
            onDismiss = {
                showCreateGarmentDialog = false
                editingCatalogItem = null
            },
            onSaveWithVisual = { draft ->
                onSaveCatalogGarment(editingCatalogItem, draft) { savedId ->
                    selectedCatalogId = savedId
                    customArticleName = ""
                    customGalleryImageKey = ""
                }
                showCreateGarmentDialog = false
                editingCatalogItem = null
            }
        )
    }
}
