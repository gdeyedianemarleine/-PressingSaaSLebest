package com.example.feature.orders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.core.camera.CameraXCaptureViewfinder
import com.example.core.design.EmptyStateView
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.design.PhotoAttachBar
import com.example.core.design.PressingTextField
import com.example.core.design.QrBarcodeDialog
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.ServiceType
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.markLocalPhotoSynced
import com.example.ui.saveCustomer
import com.example.ui.saveLocalPhoto
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.IconButton
import com.example.core.model.CatalogItem
import com.example.feature.catalog.GarmentPriceEditorDialog
import com.example.ui.saveCatalogItem
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

@Composable
fun Group06OrdersRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E052 -> OrdersListHubScreen(entityId, state, viewModel, navigator)
        ScreenId.E053 -> OrderCustomerPickerScreen(state, viewModel, navigator)
        ScreenId.E054 -> NewOrderScreen(
            state = state,
            viewModel = viewModel,
            initialCustomerId = entityId,
            onBack = { navigator.back() },
            onOrderCreated = { id -> navigator.openScreen(ScreenId.E064, id) }
        )
        ScreenId.E055 -> OrderArticleSelectionScreen(state, viewModel, navigator)
        ScreenId.E056 -> OrderArticleConfigScreen(entityId, state, navigator)
        ScreenId.E057 -> LaundryWeighingScreen(navigator)
        ScreenId.E058 -> PhotoCaptureStationScreen(entityId, state, viewModel, navigator)
        ScreenId.E059 -> GarmentGalleryScreen(entityId, state, viewModel, navigator)
        ScreenId.E060 -> InitialInspectionScreen(entityId, state, navigator)
        ScreenId.E061 -> PieceIdentificationScreen(entityId, state, navigator)
        ScreenId.E062 -> OrderSummaryScreen(entityId, state, navigator)
        ScreenId.E063 -> OrderDepositPaymentScreen(entityId, state, viewModel, navigator)
        ScreenId.E064 -> OrderConfirmationScreen(entityId, state, navigator)
        ScreenId.E065 -> OrderDetailScreen(entityId, state, navigator)
        ScreenId.E066 -> OrderControlledEditScreen(entityId, state, viewModel, navigator)
        ScreenId.E067 -> OrderCancellationScreen(entityId, state, viewModel, navigator)
        ScreenId.E068 -> SavedDraftsScreen(state, viewModel, navigator)
        ScreenId.E069 -> UrgentOverdueOrdersScreen(state, viewModel, navigator)
        ScreenId.E070 -> UniversalScannerScreen(
            state = state,
            navigator = navigator,
            onScanBitmap = { bmp, onFound, onErr -> viewModel.scanLabelImageWithAi(bmp, onFound, onErr) }
        )
        ScreenId.E071 -> GarmentDetailScreen(entityId, state, viewModel, navigator)
        else -> OrdersScreen(state, viewModel, entityId) { navigator.openScreen(ScreenId.E054) }
    }
}

@Composable
private fun OrdersListHubScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E053) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Choix client")
            }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E068) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Brouillons (${state.workflow.drafts.size})")
            }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E069) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Urgents (${state.kpis.overdueCount})")
            }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E070) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Icon(Icons.Filled.QrCode2, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Scanner")
            }
            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E057) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Icon(Icons.Filled.Scale, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Pesée kg")
            }
        }
        OrdersScreen(
            state = state,
            viewModel = viewModel,
            initialSelectedOrderId = entityId,
            onNavigateNewOrder = { navigator.openScreen(ScreenId.E054) }
        )
    }
}

@Composable
private fun OrderCustomerPickerScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var query by remember { mutableStateOf("") }
    var quickName by remember { mutableStateOf("") }
    var quickPhone by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }

    val customers = state.core.customers.filter {
        !it.archived && (query.isBlank() || it.name.contains(query, true) || it.phonePrimary.contains(query, true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Choix du client",
                subtitle = "Sélectionnez ou créez un client avant la saisie",
                actionText = if (showCreate) "Fermer" else "+ Créer",
                onAction = { showCreate = !showCreate }
            )
            PressingTextField(
                value = query,
                onValueChange = { query = it },
                label = "Rechercher par nom ou téléphone",
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
            )
        }
        if (showCreate) {
            item {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = quickName, onValueChange = { quickName = it }, label = "Nom complet *")
                        PressingTextField(
                            value = quickPhone,
                            onValueChange = { quickPhone = it },
                            label = "Téléphone *",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                        Button(
                            enabled = quickName.trim().length >= 2 && quickPhone.trim().length >= 6 && state.can(AppPermission.MANAGE_CUSTOMERS),
                            onClick = {
                                viewModel.saveCustomer(null, quickName, quickPhone, "", "", "", "", "PARTICULIER", "", true, true)
                                showCreate = false
                                quickName = ""
                                quickPhone = ""
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Créer le client") }
                    }
                }
            }
        }
        items(customers, key = { it.id }) { cust ->
            ElevatedCard(
                onClick = { navigator.openScreen(ScreenId.E054, cust.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(cust.name, fontWeight = FontWeight.Bold)
                        Text("${cust.phonePrimary} • ${cust.customerType}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip("Sélectionner", RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun OrderArticleSelectionScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showCreateGarment by remember { mutableStateOf(false) }
    var editingGarment by remember { mutableStateOf<CatalogItem?>(null) }
    val canManageCatalog = state.can(AppPermission.MANAGE_CATALOG)
    val categories = state.core.catalogItems.map { it.category }.distinct().sorted()
    val items = state.core.catalogItems.filter {
        (selectedCategory == null || it.category == selectedCategory) &&
            (query.isBlank() || it.name.contains(query, true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Sélection d'articles",
                subtitle = "Catalogue actif • ${items.size} référence(s)",
                actionText = if (canManageCatalog) "+ Vêtement" else null,
                onAction = if (canManageCatalog) {
                    { showCreateGarment = true }
                } else {
                    null
                }
            )
            PressingTextField(
                value = query,
                onValueChange = { query = it },
                label = "Rechercher un article",
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Toutes") })
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }
        }
        items(items, key = { it.id }) { item ->
            ElevatedCard(
                onClick = { navigator.openScreen(ScreenId.E056, item.id) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GarmentCatalogThumbnail(
                        articleName = item.name,
                        category = item.category,
                        imageKey = item.imageKey,
                        customPhotoUri = item.customPhotoUri,
                        size = 54.dp
                    )
                    Column(Modifier.weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.Bold)
                        Text("${item.category} • Lavage ${item.washPriceXof.formatXof()} • Sec ${item.dryCleanPriceXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (canManageCatalog) {
                        IconButton(
                            onClick = { editingGarment = item },
                            modifier = Modifier.testTag("article_picker_edit_garment_${item.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Modifier ${item.name}")
                        }
                    }
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = "Configurer ${item.name}", tint = RoyalBlue)
                }
            }
        }
    }

    if (canManageCatalog && (showCreateGarment || editingGarment != null)) {
        GarmentPriceEditorDialog(
            existing = editingGarment,
            onDismiss = {
                showCreateGarment = false
                editingGarment = null
            },
            onSaveWithVisual = { draft ->
                viewModel.saveCatalogItem(
                    existing = editingGarment,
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
                    customPhotoUri = draft.customPhotoUri
                )
                showCreateGarment = false
                editingGarment = null
            }
        )
    }
}

@Composable
private fun OrderArticleConfigScreen(
    entityId: String?,
    state: PressingAppUiState,
    navigator: AppNavigator
) {
    val item = state.core.catalogItems.firstOrNull { it.id == entityId } ?: state.core.catalogItems.firstOrNull()
    var service by remember { mutableStateOf(ServiceType.LAVAGE_REPASSAGE) }
    var qty by remember { mutableStateOf("1") }
    var color by remember { mutableStateOf("") }
    var material by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var defects by remember { mutableStateOf("") }
    var accessories by remember { mutableStateOf("") }

    val unitPrice = item?.priceForService(service, false) ?: 500L
    val q = (qty.toLongOrNull() ?: 1L).coerceAtLeast(1L)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Configuration d'article", item?.name ?: "Article personnalisé")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ServiceType.entries.forEach { st ->
                    FilterChip(selected = service == st, onClick = { service = st }, label = { Text(st.labelFr) })
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GarmentCatalogThumbnail(
                                articleName = item.name,
                                category = item.category,
                                imageKey = item.imageKey,
                                customPhotoUri = item.customPhotoUri,
                                size = 60.dp
                            )
                            Column {
                                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${item.category} • ${item.pricingMode}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    PressingTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = "Quantité", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PressingTextField(value = color, onValueChange = { color = it }, label = "Couleur")
                    PressingTextField(value = material, onValueChange = { material = it }, label = "Matière")
                    PressingTextField(value = brand, onValueChange = { brand = it }, label = "Marque (facultatif)")
                    PressingTextField(value = defects, onValueChange = { defects = it }, label = "Taches / défauts initiaux")
                    PressingTextField(value = accessories, onValueChange = { accessories = it }, label = "Accessoires (ceinture, boutons...)")
                    HorizontalDivider()
                    Text("Estimation ligne : ${(unitPrice * q).formatXof()}", fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { navigator.openScreen(ScreenId.E058) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Photo avant")
                        }
                        Button(onClick = { navigator.openScreen(ScreenId.E054) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Ouvrir brouillon")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaundryWeighingScreen(navigator: AppNavigator) {
    var grossText by remember { mutableStateOf("") }
    var tareText by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("") }

    val gross = grossText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val tare = tareText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val rate = rateText.toLongOrNull() ?: 0L
    val result = PressingCalculations.calculateWeighingAmount(gross, tare, rate)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Pesée au kilo", "Calcul net FCFA après déduction de la tare")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PressingTextField(
                        value = grossText,
                        onValueChange = { grossText = it },
                        label = "Poids brut (kg)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.testTag("weighing_gross_input")
                    )
                    PressingTextField(
                        value = tareText,
                        onValueChange = { tareText = it },
                        label = "Tare bac/panier (kg)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    PressingTextField(
                        value = rateText,
                        onValueChange = { rateText = it.filter(Char::isDigit) },
                        label = "Tarif par kg (FCFA)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Poids net retenu")
                        Text("${result.netKg} kg", fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Montant pesée")
                        Text(result.amountXof.formatXof(), fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                    }
                    Button(
                        onClick = { navigator.openScreen(ScreenId.E054) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Confirmer dans une commande")
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCaptureStationScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    PhotoCaptureStationContent(
        entityId = entityId,
        localPhotoCount = state.workflow.localPhotos.size,
        onSavePhoto = { orderId, garmentCode, uri, phase, note ->
            viewModel.saveLocalPhoto(
                orderId = orderId,
                garmentCode = garmentCode,
                localUri = uri,
                phase = phase,
                annotationNote = note
            )
        },
        onOpenGallery = { navigator.openScreen(ScreenId.E059, entityId) }
    )
}

@Composable
fun PhotoCaptureStationContent(
    entityId: String?,
    localPhotoCount: Int,
    onSavePhoto: (orderId: String, garmentCode: String, uri: String, phase: String, note: String) -> Unit,
    onOpenGallery: () -> Unit
) {
    var flashOn by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("BEFORE") }
    var angle by remember { mutableStateOf("Face avant") }
    var note by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }
    var savedBanner by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Capture photo pièce", "Contrôle photo avant et après traitement")
            CameraXCaptureViewfinder(
                flashOn = flashOn,
                onToggleFlash = { flashOn = it },
                onPhotoCaptured = { uri, _ ->
                    photoUri = uri
                    savedBanner = null
                },
                actionLabel = "Prendre la photo",
                captureButtonTag = "e058_capture_button"
            )
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.FlashlightOn, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Torche LED")
                        }
                        Switch(checked = flashOn, onCheckedChange = { flashOn = it })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = phase == "BEFORE",
                            onClick = { phase = "BEFORE" },
                            label = { Text("Avant traitement") }
                        )
                        FilterChip(
                            selected = phase == "AFTER",
                            onClick = { phase = "AFTER" },
                            label = { Text("Après traitement") }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Face avant", "Dos", "Tache / Détail", "Étiquette").forEach { ang ->
                            FilterChip(selected = angle == ang, onClick = { angle = ang }, label = { Text(ang) })
                        }
                    }
                    PressingTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "Observation liée à la prise de vue"
                    )
                    PhotoAttachBar(
                        currentUri = photoUri,
                        onPhotoSelected = { uri, _ ->
                            photoUri = uri
                            savedBanner = null
                        }
                    )
                    if (photoUri.isNotBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Aperçu vêtement capturé",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    if (!savedBanner.isNullOrBlank()) {
                        Text(savedBanner!!, style = MaterialTheme.typography.bodySmall, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        enabled = photoUri.isNotBlank(),
                        onClick = {
                            val composedNote = listOf(angle, note.trim()).filter { it.isNotBlank() }.joinToString(" • ")
                            onSavePhoto(
                                entityId.orEmpty(),
                                entityId.orEmpty(),
                                photoUri,
                                phase,
                                composedNote
                            )
                            savedBanner = "Photo archivée localement ($phase • $angle)."
                            note = ""
                            photoUri = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("save_local_photo_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Enregistrer dans la galerie")
                    }
                    OutlinedButton(
                        onClick = onOpenGallery,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Voir galerie ($localPhotoCount locales)")
                    }
                }
            }
        }
    }
}

@Composable
private fun GarmentGalleryScreen(
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val photos = state.workflow.localPhotos.filter { entityId.isNullOrBlank() || it.orderId == entityId || it.garmentCode == entityId }
    val garmentsWithPhotos = state.workflow.garments.filter { it.beforePhotoUri.isNotBlank() || it.afterPhotoUri.isNotBlank() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Galerie vêtements",
                subtitle = "${photos.size} locale(s) • ${garmentsWithPhotos.size} pièce(s) liées",
                actionText = "+ Photo",
                onAction = { navigator.openScreen(ScreenId.E058, entityId) }
            )
        }
        if (photos.isEmpty() && garmentsWithPhotos.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.CameraAlt,
                    title = "Aucune photo enregistrée",
                    description = "Les photos de dépôt et de contrôle qualité apparaissent ici.",
                    actionLabel = "Prendre une photo",
                    onAction = { navigator.openScreen(ScreenId.E058, entityId) }
                )
            }
        } else {
            items(photos, key = { it.id }) { ph ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = ph.localUri,
                            contentDescription = "Photo ${ph.phase} ${ph.garmentCode}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(Modifier.weight(1f)) {
                            Text("${ph.phase} • ${ph.garmentCode.ifBlank { ph.orderId.ifBlank { "Pièce" } }}", fontWeight = FontWeight.Bold)
                            Text(ph.annotationNote.ifBlank { ph.localUri.takeLast(28) }, style = MaterialTheme.typography.bodySmall)
                        }
                        if (ph.uploadState != "SYNCED") {
                            OutlinedButton(onClick = { viewModel.markLocalPhotoSynced(ph.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Text("Marquer sync")
                            }
                        } else {
                            StatusChip("Synchronisée", SuccessGreen)
                        }
                    }
                }
            }
            items(garmentsWithPhotos, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val previewModel = g.afterPhotoUri.ifBlank { g.beforePhotoUri }
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Photo pièce ${g.code}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                            if (g.beforePhotoUri.isNotBlank()) Text("Avant capturé", style = MaterialTheme.typography.bodySmall, color = TurquoiseTealAccessible)
                            if (g.afterPhotoUri.isNotBlank()) Text("Après capturé", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InitialInspectionScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    val garments = state.workflow.garments.filter { order == null || it.orderId == order.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Inspection initiale", order?.let { "Commande ${it.number} • ${garments.size} pièce(s)" } ?: "Contrôle des réserves")
        }
        items(garments.take(40), key = { it.id }) { g ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E071, g.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                    Text("Taches : ${g.stainsNote.ifBlank { "Aucune signalée" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Déchirures : ${g.tearsNote.ifBlank { "Aucune" }} • Accessoires : ${g.accessories.ifBlank { "Standard" }}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun PieceIdentificationScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val garments = state.workflow.garments.filter { entityId.isNullOrBlank() || it.orderId == entityId }
    var qrGarment by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Identification des pièces", "${garments.size} code(s) uniques générés") }
        items(garments.take(50), key = { it.id }) { g ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${g.code} (${g.pieceRank}/${g.pieceTotal})", fontWeight = FontWeight.Bold)
                        Text("${g.articleName} • ${g.serviceType}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { qrGarment = "Pièce ${g.code}" to g.code }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("QR")
                        }
                        Button(onClick = { navigator.openScreen(ScreenId.E071, g.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Fiche")
                        }
                    }
                }
            }
        }
    }
    qrGarment?.let { (t, p) -> QrBarcodeDialog(t, p, onDismiss = { qrGarment = null }) }
}

@Composable
private fun OrderSummaryScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    val lines = if (order != null) state.workflow.orderLines.filter { it.orderId == order.id } else emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Récapitulatif commande", order?.number ?: "Aucune commande sélectionnée")
        }
        if (order == null) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Drafts,
                    title = "Aucune commande",
                    description = "Démarrez un dépôt pour afficher son récapitulatif figé.",
                    actionLabel = "Nouvelle commande",
                    onAction = { navigator.openScreen(ScreenId.E054) }
                )
            }
        } else {
            item {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Client : ${order.customerName} (${order.customerPhone})", fontWeight = FontWeight.Bold)
                        lines.forEach { ln ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${ln.quantity}x ${ln.articleName}")
                                Text(ln.lineTotalXof.formatXof())
                            }
                        }
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Sous-total"); Text(order.subtotalXof.formatXof()) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Remise"); Text(order.discountXof.formatXof()) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("TVA"); Text(order.taxXof.formatXof()) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Livraison"); Text(order.deliveryFeeXof.formatXof()) }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL NET", fontWeight = FontWeight.Bold)
                            Text(order.totalXof.formatXof(), fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E063, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Acompte")
                            }
                            Button(onClick = { navigator.openScreen(ScreenId.E065, order.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Détail complet")
                            }
                        }
                    }
                }
            }
        }
    }
}
