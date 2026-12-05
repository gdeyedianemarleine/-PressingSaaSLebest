package com.example.feature.catalog

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.design.GarmentGalleryRegistry
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.CatalogItem
import com.example.core.model.OrderStatus
import com.example.core.model.ServiceType
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.OrderLineDraftInput
import com.example.feature.more.CatalogScreen
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.convertQuoteToOrder
import com.example.ui.createQuoteOrder
import com.example.ui.saveCatalogItem
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber

data class GarmentDraftSubmission(
    val name: String,
    val category: String,
    val pricingMode: String,
    val washPriceXof: Long,
    val ironPriceXof: Long,
    val dryCleanPriceXof: Long,
    val expressExtraXof: Long,
    val stainExtraXof: Long,
    val proPriceXof: Long,
    val active: Boolean,
    val imageKey: String = "",
    val customPhotoUri: String = ""
)

private val SuggestedGarmentCategories = listOf(
    "Hauts",
    "Bas",
    "Costumes",
    "Robes",
    "Traditionnel",
    "Maison & Linge",
    "Sport",
    "Enfants",
    "Chaussures & Sacs",
    "Accessoires",
    "Tenues Pro",
    "Spécial"
)

@Composable
fun Group05CatalogRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E046 -> CatalogServicesHubScreen(
            state = state,
            onOpenCategories = { navigator.openScreen(ScreenId.E047) },
            onOpenGrid = { navigator.openScreen(ScreenId.E049) },
            onOpenSupplements = { navigator.openScreen(ScreenId.E050) },
            onOpenQuotes = { navigator.openScreen(ScreenId.E051) },
            onOpenDetail = { item -> navigator.openScreen(ScreenId.E048, item.id) },
            onCreatePressing = { navigator.openScreen(ScreenId.E015) },
            onSaveGarment = { existing, name, cat, mode, wash, iron, dry, express, stain, pro, active ->
                viewModel.saveCatalogItem(existing, name, cat, mode, wash, iron, dry, express, stain, pro, active)
            },
            onSaveGarmentVisual = { existing, draft ->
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
                    customPhotoUri = draft.customPhotoUri
                )
            }
        )
        ScreenId.E047 -> CatalogCategoriesScreen(state, navigator)
        ScreenId.E048 -> CatalogServiceDetailScreen(entityId, state, viewModel)
        ScreenId.E049 -> CatalogScreen(state, viewModel)
        ScreenId.E050 -> SupplementsAndDiscountsScreen(state)
        ScreenId.E051 -> QuotesScreen(state, viewModel)
        else -> CatalogScreen(state, viewModel)
    }
}

@Composable
fun CatalogServicesHubScreen(
    state: PressingAppUiState,
    onOpenCategories: () -> Unit,
    onOpenGrid: () -> Unit,
    onOpenSupplements: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenDetail: (CatalogItem) -> Unit,
    onCreatePressing: () -> Unit = {},
    onSaveGarment: (
        existing: CatalogItem?,
        name: String,
        category: String,
        pricingMode: String,
        washPriceXof: Long,
        ironPriceXof: Long,
        dryCleanPriceXof: Long,
        expressExtraXof: Long,
        stainExtraXof: Long,
        proPriceXof: Long,
        active: Boolean
    ) -> Unit,
    onSaveGarmentVisual: ((CatalogItem?, GarmentDraftSubmission) -> Unit)? = null
) {
    val hasActiveTenant = state.activeTenantId.isNotBlank() || state.core.tenant != null || state.core.catalogItems.isNotEmpty()
    val canManage = state.can(AppPermission.MANAGE_CATALOG) && hasActiveTenant
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CatalogItem?>(null) }

    val categories = remember(state.core.catalogItems) {
        state.core.catalogItems.map { it.category.ifBlank { "Vêtements" } }.distinct().sorted()
    }
    val filteredItems = remember(state.core.catalogItems, searchQuery, selectedCategory) {
        state.core.catalogItems
            .filter { item ->
                val matchesCat = selectedCategory == null || item.category.equals(selectedCategory, ignoreCase = true)
                val matchesQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery.trim(), ignoreCase = true) ||
                    item.category.contains(searchQuery.trim(), ignoreCase = true)
                matchesCat && matchesQuery
            }
            .sortedBy { it.name.lowercase() }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("catalog_add_garment_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Ajouter un vêtement")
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
                    .testTag("screen_catalog_hub"),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(
                        title = "Vêtements & Tarifs",
                        subtitle = "Tarifs en FCFA • ${state.core.catalogItems.size} article(s)"
                    )
                    if (!hasActiveTenant) {
                        EmptyStateView(
                            icon = Icons.Filled.Sell,
                            title = "Aucun espace pressing sélectionné",
                            description = "Créez ou ouvrez d'abord un pressing depuis la console Super-Admin pour gérer ses vêtements et tarifs FCFA.",
                            actionLabel = "Créer un pressing",
                            onAction = onCreatePressing
                        )
                    } else if (canManage) {
                        Button(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("catalog_add_garment_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ajouter un vêtement et ses prix", fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenCategories, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Catégories", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onOpenGrid, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Grille complète", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenSupplements, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Suppléments", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onOpenQuotes, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                            Text("Devis", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                item {
                    PressingTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "Rechercher un vêtement ou une catégorie",
                        modifier = Modifier.testTag("catalog_search_input")
                    )
                    if (categories.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("Tous (${state.core.catalogItems.size})") }
                            )
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                }

                if (filteredItems.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.Sell,
                            title = if (state.core.catalogItems.isEmpty()) "Aucun vêtement enregistré" else "Aucun résultat",
                            description = if (canManage) {
                                "Appuyez sur « Ajouter un vêtement et ses prix » pour créer votre grille tarifaire FCFA."
                            } else {
                                "Aucun article ne correspond à votre filtre actuel."
                            }
                        )
                    }
                } else {
                    items(filteredItems, key = { it.id }) { item ->
                        ElevatedCard(
                            onClick = { onOpenDetail(item) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("catalog_item_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GarmentCatalogThumbnail(
                                        articleName = item.name,
                                        category = item.category,
                                        imageKey = item.imageKey,
                                        customPhotoUri = item.customPhotoUri,
                                        size = 56.dp
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.category} • ${item.pricingMode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    StatusChip(
                                        label = item.washPriceXof.formatXof(),
                                        color = if (item.active) SuccessGreen else WarningAmber,
                                        icon = Icons.Filled.Sell
                                    )
                                    if (canManage) {
                                        IconButton(
                                            onClick = { editingItem = item },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                .testTag("catalog_edit_garment_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Modifier ${item.name}"
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Lavage : ${item.washPriceXof.formatXof()}", style = MaterialTheme.typography.labelSmall)
                                    Text("Repassage : ${item.ironPriceXof.formatXof()}", style = MaterialTheme.typography.labelSmall)
                                    Text("À sec : ${item.dryCleanPriceXof.formatXof()}", style = MaterialTheme.typography.labelSmall)
                                    if (item.proPriceXof > 0L) {
                                        Text("Pro : ${item.proPriceXof.formatXof()}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        GarmentPriceEditorDialog(
            existing = null,
            onDismiss = { showCreateDialog = false },
            onSave = { name, cat, mode, wash, iron, dry, express, stain, pro, active ->
                if (onSaveGarmentVisual == null) {
                    onSaveGarment(null, name, cat, mode, wash, iron, dry, express, stain, pro, active)
                }
                showCreateDialog = false
            },
            onSaveWithVisual = onSaveGarmentVisual?.let { visualCb ->
                { draft ->
                    visualCb(null, draft)
                    showCreateDialog = false
                }
            }
        )
    }

    editingItem?.let { item ->
        GarmentPriceEditorDialog(
            existing = item,
            onDismiss = { editingItem = null },
            onSave = { name, cat, mode, wash, iron, dry, express, stain, pro, active ->
                if (onSaveGarmentVisual == null) {
                    onSaveGarment(item, name, cat, mode, wash, iron, dry, express, stain, pro, active)
                }
                editingItem = null
            },
            onSaveWithVisual = onSaveGarmentVisual?.let { visualCb ->
                { draft ->
                    visualCb(item, draft)
                    editingItem = null
                }
            }
        )
    }
}

@Composable
fun GarmentVisualSelectionCard(
    articleName: String,
    category: String,
    selectedImageKey: String,
    customPhotoUri: String,
    onOpenGallery: () -> Unit,
    onPickDevicePhoto: () -> Unit,
    onClearCustomPhoto: () -> Unit
) {
    val selectedAsset = remember(selectedImageKey) { GarmentGalleryRegistry.byId(selectedImageKey) }
    val statusText = when {
        customPhotoUri.isNotBlank() -> "Photo personnelle importée"
        selectedAsset != null -> "${selectedAsset.labelFr} (${selectedAsset.category.labelFr})"
        else -> "Aperçu automatique • ${GarmentGalleryRegistry.allAssets.size} modèles disponibles"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garment_visual_selection_card")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GarmentCatalogThumbnail(
                    articleName = articleName.ifBlank { "Vêtement" },
                    category = category,
                    imageKey = selectedImageKey,
                    customPhotoUri = customPhotoUri,
                    size = 70.dp,
                    cornerRadius = 14.dp,
                    modifier = Modifier.testTag("garment_editor_image_preview")
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Visuel du vêtement",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenGallery,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("garment_open_gallery_button")
                ) {
                    Icon(Icons.Filled.Collections, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Galerie (${GarmentGalleryRegistry.allAssets.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onPickDevicePhoto,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("garment_pick_photo_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Photo tél.", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (customPhotoUri.isNotBlank()) {
                TextButton(
                    onClick = onClearCustomPhoto,
                    modifier = Modifier
                        .align(Alignment.End)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("garment_clear_photo_button")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Retirer la photo personnelle")
                }
            }
        }
    }
}

@Composable
fun GarmentPriceEditorForm(
    existing: CatalogItem?,
    onSave: (
        name: String,
        category: String,
        pricingMode: String,
        washPriceXof: Long,
        ironPriceXof: Long,
        dryCleanPriceXof: Long,
        expressExtraXof: Long,
        stainExtraXof: Long,
        proPriceXof: Long,
        active: Boolean
    ) -> Unit,
    onCancel: (() -> Unit)? = null,
    onSaveWithVisual: ((GarmentDraftSubmission) -> Unit)? = null
) {
    val context = LocalContext.current
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember(existing) { mutableStateOf(existing?.category?.ifBlank { "Hauts" } ?: "Hauts") }
    var pricingMode by remember(existing) { mutableStateOf(existing?.pricingMode ?: "PIECE") }
    var wash by remember(existing) { mutableStateOf(existing?.washPriceXof?.toString().orEmpty()) }
    var iron by remember(existing) { mutableStateOf(existing?.ironPriceXof?.toString().orEmpty()) }
    var dry by remember(existing) { mutableStateOf(existing?.dryCleanPriceXof?.toString().orEmpty()) }
    var pro by remember(existing) { mutableStateOf(existing?.proPriceXof?.toString().orEmpty()) }
    var express by remember(existing) { mutableStateOf(existing?.expressExtraXof?.toString() ?: "200") }
    var stain by remember(existing) { mutableStateOf(existing?.stainExtraXof?.toString() ?: "200") }
    var active by remember(existing) { mutableStateOf(existing?.active ?: true) }
    var imageKey by remember(existing) { mutableStateOf(existing?.imageKey.orEmpty()) }
    var customPhotoUri by remember(existing) { mutableStateOf(existing?.customPhotoUri.orEmpty()) }
    var showGalleryPicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyPickedPhotoToAppStorage(context, uri)
            if (!savedPath.isNullOrBlank()) {
                customPhotoUri = savedPath
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GarmentVisualSelectionCard(
            articleName = name,
            category = category,
            selectedImageKey = imageKey,
            customPhotoUri = customPhotoUri,
            onOpenGallery = { showGalleryPicker = true },
            onPickDevicePhoto = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearCustomPhoto = { customPhotoUri = "" }
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom du vêtement *") },
            placeholder = { Text("Ex. Chemise, Costume, Boubou, Drap") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("garment_name_input")
        )
        Text("Catégorie rapide", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SuggestedGarmentCategories.forEach { cat ->
                FilterChip(
                    selected = category.equals(cat, ignoreCase = true),
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Catégorie") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Mode de tarification", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("PIECE", "KG", "FORFAIT").forEach { mode ->
                FilterChip(
                    selected = pricingMode == mode,
                    onClick = { pricingMode = mode },
                    label = { Text(mode) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = wash,
                onValueChange = { wash = it.filter(Char::isDigit) },
                label = { Text("Lavage (FCFA)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("garment_wash_price_input")
            )
            OutlinedTextField(
                value = iron,
                onValueChange = { iron = it.filter(Char::isDigit) },
                label = { Text("Repassage (F)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("garment_iron_price_input")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = dry,
                onValueChange = { dry = it.filter(Char::isDigit) },
                label = { Text("À sec (FCFA)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("garment_dry_price_input")
            )
            OutlinedTextField(
                value = pro,
                onValueChange = { pro = it.filter(Char::isDigit) },
                label = { Text("Tarif Pro (F)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = express,
                onValueChange = { express = it.filter(Char::isDigit) },
                label = { Text("Express (+F)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = stain,
                onValueChange = { stain = it.filter(Char::isDigit) },
                label = { Text("Détachage (+F)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Actif dans le catalogue", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = active, onCheckedChange = { active = it })
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onCancel != null) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Annuler")
                }
            }
            Button(
                enabled = name.trim().isNotBlank(),
                onClick = {
                    val submission = GarmentDraftSubmission(
                        name = name.trim(),
                        category = category.trim().ifBlank { "Vêtements" },
                        pricingMode = pricingMode,
                        washPriceXof = wash.toLongOrNull() ?: 0L,
                        ironPriceXof = iron.toLongOrNull() ?: 0L,
                        dryCleanPriceXof = dry.toLongOrNull() ?: 0L,
                        expressExtraXof = express.toLongOrNull() ?: 0L,
                        stainExtraXof = stain.toLongOrNull() ?: 0L,
                        proPriceXof = pro.toLongOrNull() ?: 0L,
                        active = active,
                        imageKey = imageKey,
                        customPhotoUri = customPhotoUri
                    )
                    onSaveWithVisual?.invoke(submission)
                    onSave(
                        submission.name,
                        submission.category,
                        submission.pricingMode,
                        submission.washPriceXof,
                        submission.ironPriceXof,
                        submission.dryCleanPriceXof,
                        submission.expressExtraXof,
                        submission.stainExtraXof,
                        submission.proPriceXof,
                        submission.active
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("garment_save_button")
            ) {
                Text("Enregistrer")
            }
        }
    }

    if (showGalleryPicker) {
        GarmentGalleryPickerDialog(
            selectedImageKey = imageKey,
            onSelectAsset = { asset ->
                imageKey = asset.id
                customPhotoUri = ""
                if (name.isBlank()) {
                    name = asset.labelFr
                }
                if (existing == null) {
                    category = asset.category.defaultCatalogCategory
                    if (wash.isBlank()) {
                        wash = asset.suggestedWashPriceXof.toString()
                    }
                }
                showGalleryPicker = false
            },
            onPickDevicePhoto = {
                showGalleryPicker = false
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showGalleryPicker = false }
        )
    }
}

@Composable
fun GarmentPriceEditorDialog(
    existing: CatalogItem?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: String,
        pricingMode: String,
        washPriceXof: Long,
        ironPriceXof: Long,
        dryCleanPriceXof: Long,
        expressExtraXof: Long,
        stainExtraXof: Long,
        proPriceXof: Long,
        active: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onSaveWithVisual: ((GarmentDraftSubmission) -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "Ajouter un vêtement" else "Modifier ${existing.name}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            GarmentPriceEditorForm(
                existing = existing,
                onSave = onSave,
                onCancel = onDismiss,
                onSaveWithVisual = onSaveWithVisual
            )
        },
        confirmButton = {}
    )
}

@Composable
private fun CatalogCategoriesScreen(state: PressingAppUiState, navigator: AppNavigator) {
    val grouped = state.core.catalogItems.groupBy { it.category.ifBlank { "Vêtements" } }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Catégories de vêtements", "${grouped.size} catégorie(s)")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Toutes") })
                grouped.keys.sorted().forEach { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text("$cat (${grouped[cat]?.size ?: 0})") })
                }
            }
        }
        val itemsToShow = if (selectedCategory == null) state.core.catalogItems else grouped[selectedCategory].orEmpty()
        items(itemsToShow, key = { it.id }) { item ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E048, item.id) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GarmentCatalogThumbnail(
                            articleName = item.name,
                            category = item.category,
                            imageKey = item.imageKey,
                            customPhotoUri = item.customPhotoUri,
                            size = 48.dp
                        )
                        Column {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text(item.category, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(item.washPriceXof.formatXof(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CatalogServiceDetailScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val item = state.core.catalogItems.firstOrNull { it.id == entityId } ?: state.core.catalogItems.firstOrNull()
    if (item == null) {
        EmptyStateView(Icons.Filled.Sell, "Catalogue vide", "Ajoutez un vêtement depuis le catalogue pour définir ses prix.")
        return
    }
    val context = LocalContext.current
    val canManage = state.can(AppPermission.MANAGE_CATALOG)
    var name by remember(item.id) { mutableStateOf(item.name) }
    var category by remember(item.id) { mutableStateOf(item.category) }
    var pricingMode by remember(item.id) { mutableStateOf(item.pricingMode) }
    var wash by remember(item.id) { mutableStateOf(item.washPriceXof.toString()) }
    var iron by remember(item.id) { mutableStateOf(item.ironPriceXof.toString()) }
    var dry by remember(item.id) { mutableStateOf(item.dryCleanPriceXof.toString()) }
    var pro by remember(item.id) { mutableStateOf(item.proPriceXof.toString()) }
    var express by remember(item.id) { mutableStateOf(item.expressExtraXof.toString()) }
    var stain by remember(item.id) { mutableStateOf(item.stainExtraXof.toString()) }
    var active by remember(item.id) { mutableStateOf(item.active) }
    var imageKey by remember(item.id) { mutableStateOf(item.imageKey) }
    var customPhotoUri by remember(item.id) { mutableStateOf(item.customPhotoUri) }
    var showGalleryPicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyPickedPhotoToAppStorage(context, uri)
            if (!savedPath.isNullOrBlank()) {
                customPhotoUri = savedPath
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Modifier le vêtement", "${item.name} • v${item.version}")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (canManage) {
                    GarmentVisualSelectionCard(
                        articleName = name.ifBlank { item.name },
                        category = category,
                        selectedImageKey = imageKey,
                        customPhotoUri = customPhotoUri,
                        onOpenGallery = { showGalleryPicker = true },
                        onPickDevicePhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearCustomPhoto = { customPhotoUri = "" }
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GarmentCatalogThumbnail(
                            articleName = name.ifBlank { item.name },
                            category = category,
                            imageKey = imageKey,
                            customPhotoUri = customPhotoUri,
                            size = 72.dp,
                            cornerRadius = 14.dp
                        )
                        Column {
                            Text(name.ifBlank { item.name }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Catégorie : $category | Mode : $pricingMode", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                PressingTextField(name, { if (canManage) name = it }, "Nom du vêtement *", modifier = Modifier.testTag("detail_garment_name"))
                PressingTextField(category, { if (canManage) category = it }, "Catégorie")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PIECE", "KG", "FORFAIT").forEach { mode ->
                        FilterChip(
                            selected = pricingMode == mode,
                            enabled = canManage,
                            onClick = { pricingMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
                PressingTextField(wash, { if (canManage) wash = it.filter(Char::isDigit) }, "Lavage + Repassage (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(iron, { if (canManage) iron = it.filter(Char::isDigit) }, "Repassage seul (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(dry, { if (canManage) dry = it.filter(Char::isDigit) }, "Nettoyage à sec (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(pro, { if (canManage) pro = it.filter(Char::isDigit) }, "Tarif Entreprise / Pro (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(express, { if (canManage) express = it.filter(Char::isDigit) }, "Supplément Express (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                PressingTextField(stain, { if (canManage) stain = it.filter(Char::isDigit) }, "Supplément Détachage (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Actif dans le catalogue", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, enabled = canManage, onCheckedChange = { active = it })
                }
                if (canManage) {
                    Button(
                        enabled = name.trim().isNotBlank(),
                        onClick = {
                            viewModel.saveCatalogItem(
                                existing = item,
                                name = name.trim(),
                                category = category.trim().ifBlank { "Vêtements" },
                                pricingMode = pricingMode,
                                washPriceXof = wash.toLongOrNull() ?: item.washPriceXof,
                                ironPriceXof = iron.toLongOrNull() ?: item.ironPriceXof,
                                dryCleanPriceXof = dry.toLongOrNull() ?: item.dryCleanPriceXof,
                                expressExtraXof = express.toLongOrNull() ?: item.expressExtraXof,
                                stainExtraXof = stain.toLongOrNull() ?: item.stainExtraXof,
                                proPriceXof = pro.toLongOrNull() ?: item.proPriceXof,
                                active = active,
                                imageKey = imageKey,
                                customPhotoUri = customPhotoUri
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("detail_garment_save_button")
                    ) {
                        Text("Enregistrer les modifications")
                    }
                }
            }
        }
    }

    if (showGalleryPicker) {
        GarmentGalleryPickerDialog(
            selectedImageKey = imageKey,
            onSelectAsset = { asset ->
                imageKey = asset.id
                customPhotoUri = ""
                showGalleryPicker = false
            },
            onPickDevicePhoto = {
                showGalleryPicker = false
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showGalleryPicker = false }
        )
    }
}

@Composable
private fun SupplementsAndDiscountsScreen(state: PressingAppUiState) {
    val maxPct = state.maxDiscountPercent
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Suppléments & Remises", "Plafond de remise pour ${state.currentRole.labelFr} : $maxPct%")
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Discount, contentDescription = null, tint = TurquoiseTealAccessible)
                    Text("Règles tarifaires appliquées en réception", fontWeight = FontWeight.Bold)
                }
                Text("• Express (12h) : +200 FCFA / article ou paramétrage article")
                Text("• Détachage spécial : +200 FCFA / article")
                Text("• Tarif Entreprise/Pro : appliqué automatiquement aux clients ENTREPRISE")
            }
        }
        state.core.catalogItems.take(8).forEach { item ->
            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(item.name, fontWeight = FontWeight.SemiBold)
                    Text("Express +${item.expressExtraXof} F • Détachage +${item.stainExtraXof} F", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun QuotesScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    val quotes = state.workflow.orders.filter { it.status == OrderStatus.BROUILLON.name }
    var selectedCustomer by remember { mutableStateOf(state.core.customers.firstOrNull { !it.archived }) }
    val draftLines = remember { mutableStateListOf<OrderLineDraftInput>() }
    var notes by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Devis clients", "${quotes.size} devis en attente de conversion")
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nouveau devis rapide", fontWeight = FontWeight.Bold)
                    if (state.core.customers.isEmpty()) {
                        Text("Ajoutez d'abord un client pour établir un devis.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.core.customers.filter { !it.archived }.take(4).forEach { c ->
                                FilterChip(selected = selectedCustomer?.id == c.id, onClick = { selectedCustomer = c }, label = { Text(c.name.take(14)) })
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.core.catalogItems.take(4).forEach { cat ->
                                OutlinedButton(
                                    onClick = {
                                        draftLines += OrderLineDraftInput(
                                            catalogItemId = cat.id,
                                            articleName = cat.name,
                                            serviceType = ServiceType.LAVAGE_REPASSAGE.name,
                                            quantity = 1L,
                                            unitPriceXof = cat.washPriceXof,
                                            supplementsXof = 0L
                                        )
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) { Text("+ ${cat.name.take(10)}") }
                            }
                        }
                        val totalQuote = draftLines.sumOf { it.unitPriceXof * it.quantity }
                        Text("Lignes : ${draftLines.size} • Total estimé : ${totalQuote.formatXof()}", fontWeight = FontWeight.SemiBold)
                        PressingTextField(notes, { notes = it }, "Conditions du devis / validité")
                        Button(
                            onClick = {
                                val cust = selectedCustomer
                                if (cust != null && draftLines.isNotEmpty()) {
                                    viewModel.createQuoteOrder(cust, draftLines.toList(), false, 0L, 0L, notes)
                                    draftLines.clear(); notes = ""
                                }
                            },
                            enabled = selectedCustomer != null && draftLines.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Enregistrer le devis")
                        }
                    }
                }
            }
        }
        if (quotes.isEmpty()) {
            item { EmptyStateView(Icons.Filled.Description, "Aucun devis en cours", "Les devis enregistrés peuvent être convertis en commandes d'un clic.") }
        } else {
            items(quotes, key = { it.id }) { q ->
                val qLines = state.workflow.orderLines.filter { it.orderId == q.id }
                ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${q.number} • ${q.customerName}", fontWeight = FontWeight.Bold)
                            Text("${q.itemCount} art. • ${q.totalXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { viewModel.convertQuoteToOrder(q, qLines) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Convertir")
                        }
                    }
                }
            }
        }
    }
}
