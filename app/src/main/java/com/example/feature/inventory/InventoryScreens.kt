package com.example.feature.inventory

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.PressingCalculations
import com.example.ui.PressingViewModel
import com.example.ui.adjustPhysicalInventory
import com.example.ui.createPurchaseOrder
import com.example.ui.createStockItem
import com.example.ui.createSupplier
import com.example.ui.receivePurchaseOrder
import com.example.ui.recordStockMovement
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun Group12InventoryRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E125 -> StockConsumablesScreen(state, viewModel, navigator)
        ScreenId.E126 -> StockItemDetailScreen(entityId, state, navigator)
        ScreenId.E127 -> StockMovementScreen(entityId, state, viewModel)
        ScreenId.E128 -> PhysicalInventoryScreen(state, viewModel)
        ScreenId.E129 -> SuppliersScreen(state, viewModel)
        ScreenId.E130 -> PurchaseOrdersScreen(state, viewModel, navigator)
        ScreenId.E131 -> PurchaseReceptionScreen(state, viewModel)
        ScreenId.E132 -> StockAlertsScreen(state, navigator)
        else -> StockConsumablesScreen(state, viewModel, navigator)
    }
}

@Composable
private fun StockConsumablesScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var minT by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }

    val items = state.ops.stockItems.filter { query.isBlank() || it.name.contains(query, true) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    ScreenId.E127 to "Mouvement",
                    ScreenId.E128 to "Inventaire",
                    ScreenId.E129 to "Fournisseurs",
                    ScreenId.E130 to "Achats",
                    ScreenId.E131 to "Réception",
                    ScreenId.E132 to "Alertes"
                ).forEach { (sid, lbl) ->
                    OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text(lbl) }
                }
            }
            SectionHeader(
                title = "Stock consommables",
                subtitle = "${items.size} produit(s)",
                actionText = if (showAdd) "Fermer" else "+ Ajouter",
                onAction = { showAdd = !showAdd }
            )
            PressingTextField(value = query, onValueChange = { query = it }, label = "Rechercher un consommable")
        }
        if (showAdd) {
            item {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = name, onValueChange = { name = it }, label = "Désignation *")
                        PressingTextField(value = unit, onValueChange = { unit = it }, label = "Unité")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PressingTextField(value = qty, onValueChange = { qty = it }, label = "Qté", modifier = Modifier.weight(1f))
                            PressingTextField(value = minT, onValueChange = { minT = it }, label = "Seuil", modifier = Modifier.weight(1f))
                        }
                        PressingTextField(value = cost, onValueChange = { cost = it.filter(Char::isDigit) }, label = "Coût (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Button(
                            enabled = name.isNotBlank() && state.can(AppPermission.MANAGE_STOCK),
                            onClick = {
                                viewModel.createStockItem(name, unit, qty.toDoubleOrNull() ?: 0.0, minT.toDoubleOrNull() ?: 0.0, cost.toLongOrNull() ?: 0L, "")
                                name = ""; unit = ""; qty = ""; minT = ""; cost = ""; showAdd = false
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Enregistrer produit") }
                    }
                }
            }
        }
        items(items, key = { it.id }) { item ->
            val low = item.quantity <= item.minThreshold
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E126, item.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, fontWeight = FontWeight.Bold)
                        Text("${item.quantity} ${item.unit} (seuil ${item.minThreshold}) • ${item.unitCostXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (low) StatusChip("Seuil critique", ErrorRedAccessible)
                }
            }
        }
    }
}

@Composable
private fun StockItemDetailScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val item = state.ops.stockItems.firstOrNull { it.id == entityId } ?: state.ops.stockItems.firstOrNull()
    if (item == null) {
        EmptyStateView(Icons.Filled.Inventory, "Aucun produit", "Ajoutez un produit depuis le stock consommables.")
        return
    }
    val moves = state.ops.stockMovements.filter { it.itemId == item.id }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Fiche produit stock", item.name)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Quantité : ${item.quantity} ${item.unit}", fontWeight = FontWeight.Bold)
                    Text("Seuil alerte : ${item.minThreshold} ${item.unit} • Coût : ${item.unitCostXof.formatXof()}")
                    if (item.expiryDateText.isNotBlank()) Text("Péremption : ${item.expiryDateText}")
                    Button(onClick = { navigator.openScreen(ScreenId.E127, item.id) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                        Text("Enregistrer mouvement")
                    }
                }
            }
        }
        items(moves, key = { it.id }) { mv ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(mv.reason, modifier = Modifier.weight(1f))
                    Text("${if (mv.quantityDelta >= 0) "+" else ""}${mv.quantityDelta} ${item.unit}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StockMovementScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    var selected by remember(entityId, state.ops.stockItems) {
        mutableStateOf(state.ops.stockItems.firstOrNull { it.id == entityId } ?: state.ops.stockItems.firstOrNull())
    }
    var isEntry by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Mouvement de stock", selected?.name ?: "Sélectionnez un article")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.ops.stockItems.forEach { it ->
                    FilterChip(selected = selected?.id == it.id, onClick = { selected = it }, label = { Text(it.name) })
                }
            }
            if (selected != null) {
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isEntry, onClick = { isEntry = true }, label = { Text("Entrée (+)") })
                            FilterChip(selected = !isEntry, onClick = { isEntry = false }, label = { Text("Sortie (-)") })
                        }
                        PressingTextField(value = qtyText, onValueChange = { qtyText = it }, label = "Quantité (${selected!!.unit})", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        PressingTextField(value = reason, onValueChange = { reason = it }, label = "Motif / lot")
                        val q = qtyText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        Button(
                            enabled = q > 0.0 && state.can(AppPermission.MANAGE_STOCK),
                            onClick = { viewModel.recordStockMovement(selected!!, if (isEntry) q else -q, reason) },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Enregistrer mouvement") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysicalInventoryScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var selected by remember(state.ops.stockItems) { mutableStateOf(state.ops.stockItems.firstOrNull()) }
    var countedText by remember(selected?.id) { mutableStateOf((selected?.quantity ?: 0.0).toString()) }
    var note by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Inventaire physique", "Écart théorique / réel")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.ops.stockItems.forEach { it ->
                    FilterChip(selected = selected?.id == it.id, onClick = { selected = it }, label = { Text(it.name) })
                }
            }
            if (selected != null) {
                val counted = countedText.replace(',', '.').toDoubleOrNull() ?: selected!!.quantity
                val variance = PressingCalculations.computeInventoryVariance(selected!!.quantity, counted, selected!!.unitCostXof)
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Théorique : ${variance.theoreticalQty} ${selected!!.unit}")
                        PressingTextField(value = countedText, onValueChange = { countedText = it }, label = "Quantité réelle comptée", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        Text("Écart : ${variance.deltaQty} ${selected!!.unit} (${variance.varianceValueXof.formatXof()})", fontWeight = FontWeight.Bold, color = if (variance.deltaQty == 0.0) SuccessGreen else WarningAmber)
                        PressingTextField(value = note, onValueChange = { note = it }, label = "Note d'inventaire")
                        Button(
                            enabled = variance.deltaQty != 0.0 && state.can(AppPermission.MANAGE_STOCK),
                            onClick = { viewModel.adjustPhysicalInventory(selected!!, counted, note) },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Ajuster stock") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuppliersScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Fournisseurs", "${state.ops.suppliers.size} partenaire(s)")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = name, onValueChange = { name = it }, label = "Nom fournisseur *")
                    PressingTextField(value = phone, onValueChange = { phone = it }, label = "Téléphone *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    PressingTextField(value = address, onValueChange = { address = it }, label = "Adresse")
                    Button(
                        enabled = name.isNotBlank() && phone.length >= 4 && state.can(AppPermission.MANAGE_STOCK),
                        onClick = { viewModel.createSupplier(name, phone, address); name = ""; phone = ""; address = "" },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Créer fournisseur") }
                }
            }
        }
        items(state.ops.suppliers, key = { it.id }) { sup ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(sup.name, fontWeight = FontWeight.Bold)
                        Text("${sup.phone} • ${sup.address}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Dette : ${sup.debtXof.formatXof()}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun PurchaseOrdersScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var selectedSup by remember(state.ops.suppliers) { mutableStateOf(state.ops.suppliers.firstOrNull()) }
    var summary by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Commandes fournisseurs", "${state.ops.purchaseOrders.size} bon(s)")
            if (selectedSup != null) {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.ops.suppliers.forEach { sup ->
                                FilterChip(selected = selectedSup?.id == sup.id, onClick = { selectedSup = sup }, label = { Text(sup.name) })
                            }
                        }
                        PressingTextField(value = summary, onValueChange = { summary = it }, label = "Lignes / articles commandés *")
                        PressingTextField(value = totalText, onValueChange = { totalText = it.filter(Char::isDigit) }, label = "Montant total (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        Button(
                            enabled = summary.isNotBlank() && state.can(AppPermission.MANAGE_STOCK),
                            onClick = { viewModel.createPurchaseOrder(selectedSup!!, summary, totalText.toLongOrNull() ?: 0L); summary = ""; totalText = "" },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Soumettre commande") }
                    }
                }
            }
        }
        items(state.ops.purchaseOrders, key = { it.id }) { po ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E131, po.id) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${po.supplierName} • ${po.totalXof.formatXof()}", fontWeight = FontWeight.Bold)
                        Text(po.summary, style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(po.status, if (po.status == "RECU") SuccessGreen else RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun PurchaseReceptionScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val pending = state.ops.purchaseOrders.filter { it.status == "COMMANDE" }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Réception achats", "${pending.size} commande(s) en attente de livraison") }
        if (pending.isEmpty()) {
            item { EmptyStateView(Icons.Filled.Inventory, "Aucune réception en attente", "Créez d'abord une commande fournisseur.") }
        } else {
            items(pending, key = { it.id }) { po ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${po.supplierName} • ${po.totalXof.formatXof()}", fontWeight = FontWeight.Bold)
                            Text(po.summary, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = { viewModel.receivePurchaseOrder(po) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Confirmer réception")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StockAlertsScreen(state: PressingAppUiState, navigator: AppNavigator) {
    val alerts = state.ops.stockItems.filter { it.quantity <= it.minThreshold || it.expiryDateText.isNotBlank() }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Alertes stock", "${alerts.size} produit(s) à surveiller") }
        if (alerts.isEmpty()) {
            item { EmptyStateView(Icons.Filled.Warning, "Aucune alerte stock", "Tous les niveaux sont au-dessus des seuils.") }
        } else {
            items(alerts, key = { it.id }) { item ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, color = ErrorRedAccessible)
                            Text("Qté ${item.quantity}/${item.minThreshold} ${item.unit} • Péremption ${item.expiryDateText.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = { navigator.openScreen(ScreenId.E130) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Commander")
                        }
                    }
                }
            }
        }
    }
}
