package com.example.feature.orders

import android.graphics.Bitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.design.PhotoAttachBar
import com.example.core.design.SectionHeader
import com.example.core.design.StickyBottomActionBar
import com.example.core.design.UnsavedDraftBackHandler
import com.example.core.model.Customer
import com.example.core.model.PaymentMethod
import com.example.core.model.ServiceType
import com.example.core.model.formatXof
import com.example.core.network.OrderLineDraftInput
import com.example.core.security.RbacGuard
import com.example.ui.AiUiState
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.saveCustomer
import com.example.ui.saveOrderDraftOffline
import com.example.ui.submitNewOrder
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber
import java.util.UUID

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
        }
    }
    var showQuickCustomer by remember { mutableStateOf(false) }
    var quickCustName by remember { mutableStateOf("") }
    var quickCustPhone by remember { mutableStateOf("") }

    val lines = remember { mutableStateListOf<OrderLineDraftInput>() }
    var selectedCatalogId by remember { mutableStateOf(state.core.catalogItems.firstOrNull()?.id ?: "") }
    var customArticleName by remember { mutableStateOf("") }
    var customPriceText by remember { mutableStateOf("") }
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

    val taxRate = state.core.tenant?.taxRatePercent ?: 0.0
    val rawDiscount = discountText.toLongOrNull() ?: 0L
    val deliveryFee = deliveryFeeText.toLongOrNull() ?: 0L
    val rawPaid = paidText.toLongOrNull() ?: 0L

    val totals = PressingCalculations.calculateOrderTotals(
        lines = lines,
        discountXof = rawDiscount,
        taxRatePercent = taxRate,
        deliveryFeeXof = deliveryFee,
        paidXof = rawPaid
    )
    val maxDiscPct = RbacGuard.maxDiscountPercent(state.currentRole)
    val maxAllowedDiscount = (totals.subtotalXof * maxDiscPct) / 100L
    val discountExceeded = rawDiscount > maxAllowedDiscount && totals.subtotalXof > 0L
    val canSubmit = selectedCustomer != null && lines.isNotEmpty() && !discountExceeded && !busy

    UnsavedDraftBackHandler(
        hasUnsavedChanges = lines.isNotEmpty() || customArticleName.isNotBlank() || notes.isNotBlank(),
        onSaveDraft = selectedCustomer?.takeIf { lines.isNotEmpty() }?.let { cust ->
            {
                viewModel.saveOrderDraftOffline(
                    customer = cust,
                    lines = lines.toList(),
                    express = express,
                    discountXof = rawDiscount,
                    deliveryFeeXof = deliveryFee,
                    paidXof = rawPaid,
                    notes = notes
                )
                onBack()
            }
        },
        onDiscardAndBack = onBack
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            StickyBottomActionBar {
                OutlinedButton(
                    enabled = selectedCustomer != null && lines.isNotEmpty(),
                    onClick = {
                        viewModel.saveOrderDraftOffline(
                            customer = selectedCustomer!!,
                            lines = lines.toList(),
                            express = express,
                            discountXof = rawDiscount,
                            deliveryFeeXof = deliveryFee,
                            paidXof = rawPaid,
                            notes = notes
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
                        viewModel.submitNewOrder(
                            customer = selectedCustomer!!,
                            lines = lines.toList(),
                            express = express,
                            discountXof = rawDiscount,
                            deliveryFeeXof = deliveryFee,
                            paidXof = rawPaid,
                            paymentMethod = paymentMethod.name,
                            paymentRef = paymentRef,
                            notes = notes,
                            idempotencyKey = idempotencyKey,
                            onCreated = onOrderCreated
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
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
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = quickCustPhone,
                                onValueChange = { quickCustPhone = it },
                                label = { Text("Téléphone *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                enabled = quickCustName.trim().length >= 2 && quickCustPhone.trim().length >= 4,
                                onClick = {
                                    viewModel.saveCustomer(
                                        existingId = null,
                                        name = quickCustName,
                                        phonePrimary = quickCustPhone,
                                        phoneSecondary = "",
                                        address = "",
                                        quarter = "",
                                        email = "",
                                        customerType = "PARTICULIER",
                                        preferences = "",
                                        consentSms = true,
                                        consentWhatsapp = true
                                    )
                                    showQuickCustomer = false
                                    quickCustName = ""
                                    quickCustPhone = ""
                                }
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
                                    label = { Text("${cust.name} (${cust.phonePrimary})") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "2. Ajouter des articles & traçabilité")
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Articles du catalogue (FCFA)", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.core.catalogItems.forEach { item ->
                                FilterChip(
                                    selected = selectedCatalogId == item.id && customArticleName.isBlank(),
                                    onClick = {
                                        selectedCatalogId = item.id
                                        customArticleName = ""
                                    },
                                    label = { Text("${item.name} (${item.washPriceXof} F)") }
                                )
                            }
                        }
                        val activeCat = state.core.catalogItems.firstOrNull { it.id == selectedCatalogId }
                        if (activeCat != null && customArticleName.isBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GarmentCatalogThumbnail(articleName = activeCat.name, category = activeCat.category, size = 48.dp)
                                Column {
                                    Text(activeCat.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${activeCat.category} • ${activeCat.priceForService(selectedService, selectedCustomer?.customerType == "ENTREPRISE").formatXof()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = customArticleName,
                                onValueChange = { customArticleName = it },
                                label = { Text("Ou article personnalisé") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                            OutlinedTextField(
                                value = customPriceText,
                                onValueChange = { customPriceText = it.filter(Char::isDigit) },
                                label = { Text("PU (F)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }

                        Text("Prestation", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ServiceType.entries.forEach { srv ->
                                FilterChip(
                                    selected = selectedService == srv,
                                    onClick = { selectedService = srv },
                                    label = { Text(srv.labelFr) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = quantityText,
                                onValueChange = { quantityText = it.filter(Char::isDigit) },
                                label = { Text("Quantité") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("new_order_qty_input")
                            )
                            OutlinedTextField(
                                value = supplementText,
                                onValueChange = { supplementText = it.filter(Char::isDigit) },
                                label = { Text("Supplément (F)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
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
                                    viewModel.analyzeGarmentPhotoWithAi(
                                        photoBitmap!!,
                                        customArticleName.ifBlank {
                                            state.core.catalogItems.firstOrNull { it.id == selectedCatalogId }?.name ?: ""
                                        }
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
                                        Text(
                                            "Suggestion automatique (à vérifier) :",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "${ai.suggestion.suggestedCategory} • ${ai.suggestion.suggestedColor} • ${ai.suggestion.suggestedMaterial}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text("Défauts : ${ai.suggestion.possibleDefects}", style = MaterialTheme.typography.bodySmall)
                                        Button(onClick = {
                                            colorText = ai.suggestion.suggestedColor
                                            materialText = ai.suggestion.suggestedMaterial
                                            stainsNote = ai.suggestion.possibleDefects
                                            state.core.catalogItems.firstOrNull {
                                                it.name.equals(ai.suggestion.suggestedCategory, ignoreCase = true)
                                            }?.let { selectedCatalogId = it.id }
                                            viewModel.resetAiState()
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

                        Button(
                            onClick = {
                                val catItem = state.core.catalogItems.firstOrNull { it.id == selectedCatalogId }
                                val isPro = selectedCustomer?.customerType == "ENTREPRISE"
                                val articleName = customArticleName.trim().ifBlank { catItem?.name ?: "Article" }
                                val unitPrice = if (customArticleName.isNotBlank()) {
                                    customPriceText.toLongOrNull() ?: (catItem?.priceForService(selectedService, isPro) ?: 500L)
                                } else {
                                    catItem?.priceForService(selectedService, isPro) ?: 500L
                                }
                                val qty = (quantityText.toLongOrNull() ?: 1L).coerceAtLeast(1L)
                                val sup = (supplementText.toLongOrNull() ?: 0L).coerceAtLeast(0L) +
                                    (if (express) (catItem?.expressExtraXof ?: 0L) * qty else 0L)
                                lines.add(
                                    OrderLineDraftInput(
                                        catalogItemId = if (customArticleName.isBlank()) (catItem?.id ?: "") else "",
                                        articleName = articleName,
                                        serviceType = selectedService.name,
                                        quantity = qty,
                                        unitPriceXof = unitPrice,
                                        supplementsXof = sup,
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
                                .testTag("add_order_line_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ajouter à la commande")
                        }
                    }
                }
            }

            if (lines.isNotEmpty()) {
                item { SectionHeader(title = "Articles saisis (${lines.size} lignes • ${totals.itemCount} pièces)") }
                itemsIndexed(lines) { index, ln ->
                    Card(shape = RoundedCornerShape(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ln.quantity}x ${ln.articleName}", fontWeight = FontWeight.Bold)
                                Text(
                                    "${ln.serviceType} • PU ${ln.unitPriceXof.formatXof()}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                ((ln.unitPriceXof * ln.quantity) + ln.supplementsXof).formatXof(),
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { lines.removeAt(index) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Retirer ligne")
                            }
                        }
                    }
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
                            Switch(checked = express, onCheckedChange = { express = it })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = discountText,
                                onValueChange = { discountText = it.filter(Char::isDigit) },
                                label = { Text("Remise (max $maxDiscPct%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = deliveryFeeText,
                                onValueChange = { deliveryFeeText = it.filter(Char::isDigit) },
                                label = { Text("Livraison (F)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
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
                            modifier = Modifier.fillMaxWidth().testTag("new_order_paid_input")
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
                            Text(totals.totalXof.formatXof(), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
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
}
