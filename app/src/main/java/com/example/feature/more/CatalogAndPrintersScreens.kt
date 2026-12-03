package com.example.feature.more

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.EmptyStateView
import com.example.core.design.GarmentCatalogThumbnail
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.CatalogItem
import com.example.core.model.Order
import com.example.core.model.PrintProtocol
import com.example.core.model.formatXof
import com.example.core.printer.BluetoothPrinterDevice
import com.example.core.printer.ReceiptRenderData
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.confirmAllCatalog
import com.example.ui.recordPrintJob
import com.example.ui.saveCatalogItem
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

@Composable
fun CatalogScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var editingItem by remember { mutableStateOf<CatalogItem?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (state.can(AppPermission.MANAGE_CATALOG)) {
                FloatingActionButton(onClick = { showCreate = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Nouvel article tarifaire")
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
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.core.catalogItems.isNotEmpty() && state.core.tenant?.catalogConfirmed == false && state.can(AppPermission.CONFIRM_CATALOG)) {
                    item {
                        Surface(
                            color = WarningAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Tarifs en attente de confirmation",
                                    fontWeight = FontWeight.Bold,
                                    color = WarningAmber
                                )
                                Text(
                                    "Vérifiez les prix FCFA ci-dessous puis confirmez pour activer l'ensemble du catalogue.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(onClick = { viewModel.confirmAllCatalog() }) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Confirmer et activer les tarifs")
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(title = "Catalogue & Grille tarifaire (${state.core.catalogItems.size})")
                }

                if (state.core.catalogItems.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.LocalLaundryService,
                            title = "Catalogue vide",
                            description = "Ajoutez vos propres articles et tarifs en FCFA à l'aide du bouton +."
                        )
                    }
                }

                items(state.core.catalogItems.sortedBy { it.name }, key = { it.id }) { item ->
                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentCatalogThumbnail(articleName = item.name, category = item.category, size = 56.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusChip(
                                        label = if (item.active) "Actif v${item.version}" else "Proposé",
                                        color = if (item.active) SuccessGreen else WarningAmber
                                    )
                                }
                                Text("${item.category} • Mode ${item.pricingMode}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "Lavage ${item.washPriceXof.formatXof()} | Repassage ${item.ironPriceXof.formatXof()} | Sec ${item.dryCleanPriceXof.formatXof()}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (state.can(AppPermission.MANAGE_CATALOG)) {
                                IconButton(onClick = { editingItem = item }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Modifier ${item.name}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editingItem != null) {
        val target = editingItem
        var name by remember(target) { mutableStateOf(target?.name ?: "") }
        var category by remember(target) { mutableStateOf(target?.category ?: "") }
        var mode by remember(target) { mutableStateOf(target?.pricingMode ?: "PIECE") }
        var wash by remember(target) { mutableStateOf(target?.washPriceXof?.toString() ?: "") }
        var iron by remember(target) { mutableStateOf(target?.ironPriceXof?.toString() ?: "") }
        var dry by remember(target) { mutableStateOf(target?.dryCleanPriceXof?.toString() ?: "") }
        var express by remember(target) { mutableStateOf(target?.expressExtraXof?.toString() ?: "") }
        var stain by remember(target) { mutableStateOf(target?.stainExtraXof?.toString() ?: "") }
        var pro by remember(target) { mutableStateOf(target?.proPriceXof?.toString() ?: "") }
        var active by remember(target) { mutableStateOf(target?.active ?: true) }

        AlertDialog(
            onDismissRequest = {
                showCreate = false
                editingItem = null
            },
            title = { Text(if (target == null) "Nouvel article" else "Modifier ${target.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Article *") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Catégorie") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PIECE", "KG", "FORFAIT").forEach { m ->
                            FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = wash, onValueChange = { wash = it.filter(Char::isDigit) },
                            label = { Text("Lavage (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = iron, onValueChange = { iron = it.filter(Char::isDigit) },
                            label = { Text("Repassage (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = dry, onValueChange = { dry = it.filter(Char::isDigit) },
                            label = { Text("À sec (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pro, onValueChange = { pro = it.filter(Char::isDigit) },
                            label = { Text("Tarif Pro (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = express, onValueChange = { express = it.filter(Char::isDigit) },
                            label = { Text("Express (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stain, onValueChange = { stain = it.filter(Char::isDigit) },
                            label = { Text("Détachage (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Actif dans le catalogue")
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(enabled = name.trim().isNotBlank(), onClick = {
                    viewModel.saveCatalogItem(
                        existing = target,
                        name = name,
                        category = category,
                        pricingMode = mode,
                        washPriceXof = wash.toLongOrNull() ?: 0L,
                        ironPriceXof = iron.toLongOrNull() ?: 0L,
                        dryCleanPriceXof = dry.toLongOrNull() ?: 0L,
                        expressExtraXof = express.toLongOrNull() ?: 0L,
                        stainExtraXof = stain.toLongOrNull() ?: 0L,
                        proPriceXof = pro.toLongOrNull() ?: 0L,
                        active = active
                    )
                    showCreate = false
                    editingItem = null
                }) { Text("Enregistrer") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCreate = false
                    editingItem = null
                }) { Text("Annuler") }
            }
        )
    }
}

@Composable
fun PrintersScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentHost by viewModel.printerHost.collectAsStateWithLifecycle()
    val currentPort by viewModel.printerPort.collectAsStateWithLifecycle()
    val currentWidth by viewModel.paperWidthMm.collectAsStateWithLifecycle()
    val currentBtMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val currentBtName by viewModel.bluetoothPrinterName.collectAsStateWithLifecycle()

    var hostInput by remember(currentHost) { mutableStateOf(currentHost) }
    var portInput by remember(currentPort) { mutableStateOf(currentPort.toString()) }
    var paperWidth by remember(currentWidth) { mutableStateOf(currentWidth) }
    var selectedProtocol by remember { mutableStateOf(PrintProtocol.ESC_POS) }
    var pairedDevices by remember { mutableStateOf<List<BluetoothPrinterDevice>>(emptyList()) }
    var diagMessage by remember { mutableStateOf<String?>(null) }

    fun refreshBluetoothDevices() {
        ThermalPrinterEngine.listPairedBluetoothPrinters(context)
            .onSuccess { list ->
                pairedDevices = list
                diagMessage = if (list.isEmpty()) {
                    "Aucun périphérique Bluetooth appairé trouvé. Appairez l'imprimante dans les paramètres Android."
                } else {
                    "${list.size} périphérique(s) Bluetooth appairé(s) détecté(s)."
                }
            }
            .onFailure { err ->
                diagMessage = err.localizedMessage ?: "Bluetooth indisponible."
            }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            refreshBluetoothDevices()
        } else {
            diagMessage = "Autorisation Bluetooth refusée."
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(title = "Imprimantes thermiques & documents")
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Protocole d'impression", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PrintProtocol.entries.forEach { proto ->
                                FilterChip(
                                    selected = selectedProtocol == proto,
                                    onClick = { selectedProtocol = proto },
                                    label = { Text(proto.name) }
                                )
                            }
                        }
                        Text(ThermalPrinterEngine.protocolDescription(selectedProtocol), style = MaterialTheme.typography.bodySmall)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = paperWidth == 58, onClick = { paperWidth = 58 }, label = { Text("Rouleau 58 mm") })
                            FilterChip(selected = paperWidth == 80, onClick = { paperWidth = 80 }, label = { Text("Rouleau 80 mm") })
                        }

                        // Bluetooth SPP thermal printer selector
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Bluetooth, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Imprimante Bluetooth", fontWeight = FontWeight.SemiBold)
                                    }
                                    if (currentBtMac.isNotBlank()) {
                                        TextButton(onClick = { viewModel.selectBluetoothPrinter("", "") }) {
                                            Text("Dissocier")
                                        }
                                    }
                                }
                                Text(
                                    text = if (currentBtMac.isNotBlank()) {
                                        "Active : ${currentBtName.ifBlank { "Imprimante BT" }} ($currentBtMac)"
                                    } else {
                                        "Aucune imprimante Bluetooth sélectionnée"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                            !ThermalPrinterEngine.hasBluetoothConnectPermission(context)
                                        ) {
                                            btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                        } else {
                                            refreshBluetoothDevices()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.BluetoothSearching, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Lister les imprimantes Bluetooth appairées")
                                }
                                pairedDevices.forEach { dev ->
                                    val selected = dev.macAddress.equals(currentBtMac, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            viewModel.selectBluetoothPrinter(dev.macAddress, dev.name)
                                            diagMessage = "Imprimante Bluetooth sélectionnée : ${dev.name} (${dev.macAddress})"
                                        },
                                        label = { Text("${dev.name} • ${dev.macAddress}") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = hostInput,
                            onValueChange = { hostInput = it },
                            label = { Text("Adresse IP imprimante réseau") },
                            placeholder = { Text("Adresse IP locale (optionnel si Bluetooth)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = portInput,
                            onValueChange = { portInput = it.filter(Char::isDigit) },
                            label = { Text("Port réseau") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.updatePrinterConfig(hostInput, portInput.toIntOrNull() ?: 9100, paperWidth)
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Enregistrer") }
                            OutlinedButton(
                                onClick = {
                                    val testOrder = Order(
                                        id = "test",
                                        number = "TEST-0001",
                                        customerName = "Test Diagnostic",
                                        totalXof = 0L,
                                        paidXof = 0L,
                                        balanceXof = 0L,
                                        itemCount = 1L
                                    )
                                    val data = ReceiptRenderData(
                                        companyName = state.core.tenant?.name ?: "PRESSING PRO",
                                        agencyName = state.activeAgency?.name ?: "Agence",
                                        agencyPhone = state.activeAgency?.phone ?: "",
                                        order = testOrder,
                                        lines = emptyList(),
                                        operatorName = state.profile?.displayName ?: "Test",
                                        paperWidthMm = paperWidth
                                    )
                                    val bytes = ThermalPrinterEngine.buildEscPosReceiptBytes(data)
                                    when {
                                        currentBtMac.isNotBlank() -> {
                                            scope.launch {
                                                ThermalPrinterEngine.sendOverBluetooth(context, currentBtMac, bytes)
                                                    .onSuccess {
                                                        viewModel.recordPrintJob("", "TEST", "ESC_POS", paperWidth.toLong(), 1L, false, "ENVOYE")
                                                        diagMessage = "Test envoyé en Bluetooth vers ${currentBtName.ifBlank { currentBtMac }}."
                                                    }
                                                    .onFailure { err ->
                                                        viewModel.recordPrintJob("", "TEST", "ESC_POS", paperWidth.toLong(), 1L, false, "ECHEC")
                                                        diagMessage = "Échec Bluetooth : ${err.localizedMessage}"
                                                    }
                                            }
                                        }
                                        hostInput.isNotBlank() -> {
                                            scope.launch {
                                                ThermalPrinterEngine.sendOverTcp(hostInput.trim(), portInput.toIntOrNull() ?: 9100, bytes)
                                                    .onSuccess {
                                                        viewModel.recordPrintJob("", "TEST", "ESC_POS", paperWidth.toLong(), 1L, false, "ENVOYE")
                                                        diagMessage = "Test envoyé avec succès vers $hostInput."
                                                    }
                                                    .onFailure { err ->
                                                        viewModel.recordPrintJob("", "TEST", "ESC_POS", paperWidth.toLong(), 1L, false, "ECHEC")
                                                        diagMessage = "Échec réseau : ${err.localizedMessage}"
                                                    }
                                            }
                                        }
                                        else -> {
                                            ThermalPrinterEngine.exportReceiptPdf(context, data).onSuccess { file ->
                                                viewModel.recordPrintJob("", "TEST", "PDF", paperWidth.toLong(), 1L, false, "ENVOYE")
                                                diagMessage = "Ticket test PDF généré (${file.name})."
                                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, file, "application/pdf", "Ticket Test"))
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.Print, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Test")
                            }
                        }
                        if (diagMessage != null) {
                            Text(diagMessage!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "File & Historique des impressions (${state.ops.printJobs.size})")
            }

            items(state.ops.printJobs, key = { it.id }) { job ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${job.documentType} • ${job.protocol} (${job.paperWidthMm}mm)", fontWeight = FontWeight.SemiBold)
                            Text(
                                if (job.duplicate) "Duplicata • ${job.copies} copie(s)" else "Original • ${job.copies} copie(s)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        StatusChip(job.state, if (job.state == "ENVOYE") SuccessGreen else WarningAmber)
                    }
                }
            }
        }
    }
}
