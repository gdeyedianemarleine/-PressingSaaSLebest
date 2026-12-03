package com.example.feature.printers

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.EmptyStateView
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.Order
import com.example.core.model.PrintJob
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.printer.QrAndBarcodeGenerator
import com.example.core.printer.ReceiptRenderData
import com.example.core.printer.ThermalPrinterEngine
import com.example.feature.more.PrintersScreen
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.recordPrintJob
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.updatePrintJobState
import kotlinx.coroutines.launch

@Composable
fun Group07PrintersRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E072, ScreenId.E073, ScreenId.E074 -> PrintersScreen(state, viewModel)
        ScreenId.E075, ScreenId.E076 -> ReceiptInvoicePreviewScreen(screenId, entityId, state, viewModel)
        ScreenId.E077 -> GarmentLabelPreviewScreen(entityId, state, viewModel)
        ScreenId.E078 -> BatchPrintingScreen(state, viewModel)
        ScreenId.E079 -> PrintQueueScreen(state, viewModel)
        ScreenId.E080 -> DocumentsHistoryScreen(state, viewModel, navigator)
        else -> PrintersScreen(state, viewModel)
    }
}

@Composable
private fun ReceiptInvoicePreviewScreen(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host by viewModel.printerHost.collectAsStateWithLifecycle()
    val port by viewModel.printerPort.collectAsStateWithLifecycle()
    val width by viewModel.paperWidthMm.collectAsStateWithLifecycle()
    val btMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val btName by viewModel.bluetoothPrinterName.collectAsStateWithLifecycle()
    val order = state.workflow.orders.firstOrNull { it.id == entityId } ?: state.workflow.orders.firstOrNull()
    var duplicate by remember { mutableStateOf(false) }
    var printStatus by remember { mutableStateOf<String?>(null) }

    if (order == null) {
        EmptyStateView(Icons.Filled.Print, "Aucune commande", "Créez une commande pour générer un reçu ou une facture.")
        return
    }
    val lines = state.workflow.orderLines.filter { it.orderId == order.id }
    val data = ReceiptRenderData(
        companyName = state.core.tenant?.name ?: "PRESSING PRO",
        agencyName = state.activeAgency?.name ?: "Agence",
        agencyPhone = state.activeAgency?.phone.orEmpty(),
        order = order,
        lines = lines,
        operatorName = state.profile?.displayName ?: "Opérateur",
        duplicate = duplicate,
        paperWidthMm = width
    )
    val docType = if (screenId == ScreenId.E076) "FACTURE" else "RECU_DEPOT"

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(if (screenId == ScreenId.E076) "Aperçu facture" else "Aperçu reçu", "${order.number} • ${width}mm")
        FilterChip(selected = duplicate, onClick = { duplicate = !duplicate }, label = { Text(if (duplicate) "Mode DUPLICATA" else "Original") })
        Surface(color = Color(0xFFFFFBEB), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = ThermalPrinterEngine.formatReceiptPreviewText(data),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF172B4D),
                modifier = Modifier.padding(14.dp)
            )
        }
        if (!printStatus.isNullOrBlank()) {
            Text(printStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue, fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    ThermalPrinterEngine.exportReceiptPdf(context, data).onSuccess { f ->
                        viewModel.recordPrintJob(order.id, docType, "PDF", width.toLong(), 1L, duplicate, "ENVOYE")
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, f, "application/pdf", "$docType ${order.number}"))
                    }
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("PDF")
            }
            Button(
                onClick = {
                    val bytes = ThermalPrinterEngine.buildEscPosReceiptBytes(data)
                    when {
                        btMac.isNotBlank() -> {
                            scope.launch {
                                ThermalPrinterEngine.sendOverBluetooth(context, btMac, bytes)
                                    .onSuccess {
                                        viewModel.recordPrintJob(order.id, docType, "ESC_POS", width.toLong(), 1L, duplicate, "ENVOYE")
                                        printStatus = "Ticket imprimé via Bluetooth (${btName.ifBlank { btMac }})."
                                    }
                                    .onFailure { err ->
                                        viewModel.recordPrintJob(order.id, docType, "ESC_POS", width.toLong(), 1L, duplicate, "ECHEC")
                                        printStatus = "Échec Bluetooth : ${err.localizedMessage}"
                                    }
                            }
                        }
                        host.isNotBlank() -> {
                            scope.launch {
                                ThermalPrinterEngine.sendOverTcp(host, port, bytes)
                                    .onSuccess {
                                        viewModel.recordPrintJob(order.id, docType, "ESC_POS", width.toLong(), 1L, duplicate, "ENVOYE")
                                        printStatus = "Ticket envoyé vers $host:$port."
                                    }
                                    .onFailure { err ->
                                        viewModel.recordPrintJob(order.id, docType, "ESC_POS", width.toLong(), 1L, duplicate, "ECHEC")
                                        printStatus = "Échec TCP : ${err.localizedMessage}"
                                    }
                            }
                        }
                        else -> {
                            viewModel.recordPrintJob(order.id, docType, "ESC_POS", width.toLong(), 1L, duplicate, "EN_FILE")
                            printStatus = "Aucune imprimante active : ticket placé dans la file d'attente."
                        }
                    }
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Print, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (btMac.isNotBlank()) "Imprimer BT" else "Imprimer")
            }
        }
    }
}

@Composable
private fun GarmentLabelPreviewScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host by viewModel.printerHost.collectAsStateWithLifecycle()
    val port by viewModel.printerPort.collectAsStateWithLifecycle()
    val btMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val btName by viewModel.bluetoothPrinterName.collectAsStateWithLifecycle()
    val garment = state.workflow.garments.firstOrNull { it.id == entityId || it.code == entityId } ?: state.workflow.garments.firstOrNull()
    var labelStatus by remember { mutableStateOf<String?>(null) }

    if (garment == null) {
        EmptyStateView(Icons.Filled.QrCode2, "Aucune pièce", "Créez une commande pour imprimer une étiquette vêtement.")
        return
    }
    val order = state.workflow.orders.firstOrNull { it.id == garment.orderId }
    val company = state.core.tenant?.name ?: "PRESSING PRO"
    val promisedMs = order?.promisedAtEpochMs ?: 0L
    val preview = ThermalPrinterEngine.formatGarmentLabelText(company, garment, promisedMs)
    val tspl = ThermalPrinterEngine.buildTsplLabelBytes(company, garment, promisedMs)
    val qr = remember(garment.code) { QrAndBarcodeGenerator.generateOpaqueQrBitmap(garment.code, 220) }
    val barcode = remember(garment.code) { QrAndBarcodeGenerator.generateBarcodeBitmap(garment.code, 420, 96) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Aperçu étiquette vêtement", garment.code)
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(bitmap = qr.asImageBitmap(), contentDescription = "QR ${garment.code}", modifier = Modifier.size(160.dp))
                Image(bitmap = barcode.asImageBitmap(), contentDescription = "Code-barres ${garment.code}", modifier = Modifier.fillMaxWidth())
                Text(preview, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (!labelStatus.isNullOrBlank()) {
            Text(labelStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue, fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    ThermalPrinterEngine.exportGarmentLabelPdf(context, company, garment, promisedMs)
                        .onSuccess { pdfFile ->
                            viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "PDF", 50L, 1L, false, "ENVOYE")
                            context.startActivity(ThermalPrinterEngine.shareFileIntent(context, pdfFile, "application/pdf", "Étiquette ${garment.code}"))
                        }
                        .onFailure { err -> labelStatus = "Échec PDF : ${err.localizedMessage}" }
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("PDF")
            }
            Button(
                onClick = {
                    when {
                        btMac.isNotBlank() -> {
                            scope.launch {
                                ThermalPrinterEngine.sendOverBluetooth(context, btMac, tspl)
                                    .onSuccess {
                                        viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "TSPL", 40L, 1L, false, "ENVOYE")
                                        labelStatus = "Étiquette envoyée en Bluetooth (${btName.ifBlank { btMac }})."
                                    }
                                    .onFailure { err ->
                                        viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "TSPL", 40L, 1L, false, "ECHEC")
                                        labelStatus = "Échec Bluetooth : ${err.localizedMessage}"
                                    }
                            }
                        }
                        host.isNotBlank() -> {
                            scope.launch {
                                ThermalPrinterEngine.sendOverTcp(host, port, tspl)
                                    .onSuccess {
                                        viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "TSPL", 40L, 1L, false, "ENVOYE")
                                        labelStatus = "Étiquette envoyée vers $host:$port."
                                    }
                                    .onFailure { err ->
                                        viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "TSPL", 40L, 1L, false, "ECHEC")
                                        labelStatus = "Échec réseau : ${err.localizedMessage}"
                                    }
                            }
                        }
                        else -> {
                            viewModel.recordPrintJob(garment.orderId, "ETIQUETTE_PIECE", "TSPL", 40L, 1L, false, "EN_FILE")
                            labelStatus = "Étiquette placée dans la file d'attente."
                        }
                    }
                },
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Filled.Print, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        btMac.isNotBlank() -> "Imprimer BT"
                        host.isNotBlank() -> "Imprimer IP"
                        else -> "Mettre en file"
                    }
                )
            }
        }
    }
}

@Composable
private fun BatchPrintingScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host by viewModel.printerHost.collectAsStateWithLifecycle()
    val port by viewModel.printerPort.collectAsStateWithLifecycle()
    val btMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val btName by viewModel.bluetoothPrinterName.collectAsStateWithLifecycle()
    val readyOrders = state.workflow.orders.filter { it.status != "ANNULEE" }
    val company = state.core.tenant?.name ?: "PRESSING PRO"
    val promisedMap = remember(state.workflow.orders) { state.workflow.orders.associate { it.id to it.promisedAtEpochMs } }
    var batchStatus by remember { mutableStateOf<String?>(null) }

    fun dispatchBatch(orderId: String, garmentsToPrint: List<com.example.core.model.Garment>) {
        if (garmentsToPrint.isEmpty()) return
        val bytes = ThermalPrinterEngine.buildBatchTsplBytes(company, garmentsToPrint, promisedMap)
        val count = garmentsToPrint.size.toLong().coerceAtMost(50L)
        when {
            btMac.isNotBlank() -> scope.launch {
                ThermalPrinterEngine.sendOverBluetooth(context, btMac, bytes)
                    .onSuccess {
                        viewModel.recordPrintJob(orderId, "ETIQUETTE_LOT", "TSPL", 40L, count, false, "ENVOYE")
                        batchStatus = "Lot de $count étiquette(s) envoyé en Bluetooth (${btName.ifBlank { btMac }})."
                    }
                    .onFailure { err ->
                        viewModel.recordPrintJob(orderId, "ETIQUETTE_LOT", "TSPL", 40L, count, false, "ECHEC")
                        batchStatus = "Échec lot Bluetooth : ${err.localizedMessage}"
                    }
            }
            host.isNotBlank() -> scope.launch {
                ThermalPrinterEngine.sendOverTcp(host, port, bytes)
                    .onSuccess {
                        viewModel.recordPrintJob(orderId, "ETIQUETTE_LOT", "TSPL", 40L, count, false, "ENVOYE")
                        batchStatus = "Lot de $count étiquette(s) envoyé vers $host:$port."
                    }
                    .onFailure { err ->
                        viewModel.recordPrintJob(orderId, "ETIQUETTE_LOT", "TSPL", 40L, count, false, "ECHEC")
                        batchStatus = "Échec lot TCP : ${err.localizedMessage}"
                    }
            }
            else -> {
                viewModel.recordPrintJob(orderId, "ETIQUETTE_LOT", "TSPL", 40L, count, false, "EN_FILE")
                batchStatus = "Lot de $count étiquette(s) placé dans la file d'attente."
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Impression en lot", "${readyOrders.size} commandes disponibles")
            if (!batchStatus.isNullOrBlank()) {
                Text(batchStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue, fontWeight = FontWeight.SemiBold)
            }
            val activeGarments = state.workflow.garments.filter { it.stage != "REMISE" }
            Button(
                onClick = {
                    if (activeGarments.isNotEmpty()) {
                        dispatchBatch(activeGarments.first().orderId, activeGarments)
                    }
                },
                enabled = activeGarments.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) { Text("Imprimer toutes les étiquettes actives (${activeGarments.size})") }
        }
        items(readyOrders.take(15), key = { it.id }) { ord ->
            val orderGarments = state.workflow.garments.filter { it.orderId == ord.id }
            ElevatedCard(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("${ord.number} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                        Text("${ord.itemCount} pièce(s) • ${ord.totalXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = {
                            if (orderGarments.isNotEmpty()) dispatchBatch(ord.id, orderGarments)
                            else viewModel.recordPrintJob(ord.id, "ETIQUETTE_LOT", "TSPL", 40L, ord.itemCount.coerceAtMost(50L), false, "EN_FILE")
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) { Text("Lot") }
                }
            }
        }
    }
}

@Composable
private fun PrintQueueScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val host by viewModel.printerHost.collectAsStateWithLifecycle()
    val port by viewModel.printerPort.collectAsStateWithLifecycle()
    val btMac by viewModel.bluetoothPrinterMac.collectAsStateWithLifecycle()
    val width by viewModel.paperWidthMm.collectAsStateWithLifecycle()
    val jobs = state.ops.printJobs
    var queueStatus by remember { mutableStateOf<String?>(null) }

    fun retryPrintJob(job: PrintJob) {
        val order = state.workflow.orders.firstOrNull { it.id == job.orderId }
        val payload: ByteArray? = when {
            job.protocol == "TSPL" -> {
                val garments = state.workflow.garments.filter { it.orderId == job.orderId }
                if (garments.isNotEmpty()) {
                    ThermalPrinterEngine.buildBatchTsplBytes(
                        companyName = state.core.tenant?.name ?: "PRESSING PRO",
                        garments = garments,
                        promisedByOrderId = mapOf(job.orderId to (order?.promisedAtEpochMs ?: 0L))
                    )
                } else null
            }
            order != null -> {
                val data = ReceiptRenderData(
                    companyName = state.core.tenant?.name ?: "PRESSING PRO",
                    agencyName = state.activeAgency?.name ?: "Agence",
                    agencyPhone = state.activeAgency?.phone.orEmpty(),
                    order = order,
                    lines = state.workflow.orderLines.filter { it.orderId == order.id },
                    operatorName = state.profile?.displayName ?: "Opérateur",
                    duplicate = job.duplicate,
                    paperWidthMm = width
                )
                ThermalPrinterEngine.buildEscPosReceiptBytes(data)
            }
            else -> null
        }

        if (payload == null || (btMac.isBlank() && host.isBlank())) {
            viewModel.updatePrintJobState(job.id, "ENVOYE")
            queueStatus = "Tâche ${job.documentType} validée. Configurez une imprimante Bluetooth ou réseau pour l'impression directe."
            return
        }
        scope.launch {
            val res = if (btMac.isNotBlank()) {
                ThermalPrinterEngine.sendOverBluetooth(context, btMac, payload)
            } else {
                ThermalPrinterEngine.sendOverTcp(host, port, payload)
            }
            res.onSuccess {
                viewModel.updatePrintJobState(job.id, "ENVOYE")
                queueStatus = "Réimpression ${job.documentType} envoyée avec succès."
            }.onFailure { err ->
                viewModel.updatePrintJobState(job.id, "ECHEC")
                queueStatus = "Échec réimpression : ${err.localizedMessage}"
            }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            SectionHeader("File d'impression", "${jobs.count { it.state != "ENVOYE" }} en attente / échec")
            if (!queueStatus.isNullOrBlank()) {
                Text(queueStatus!!, style = MaterialTheme.typography.bodySmall, color = RoyalBlue, fontWeight = FontWeight.SemiBold)
            }
        }
        if (jobs.isEmpty()) {
            item { EmptyStateView(Icons.Filled.Print, "File vide", "Aucun ticket en attente d'impression.") }
        } else {
            items(jobs, key = { it.id }) { job ->
                PrintJobCard(job, onRetry = { retryPrintJob(job) })
            }
        }
    }
}

@Composable
private fun PrintJobCard(job: PrintJob, onRetry: () -> Unit) {
    Card(shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${job.documentType} • ${job.protocol} (${job.paperWidthMm}mm)", fontWeight = FontWeight.Bold)
                Text(if (job.duplicate) "Duplicata • ${job.copies} copie(s)" else "Original • ${job.copies} copie(s)", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(
                    label = job.state,
                    color = when (job.state) {
                        "ENVOYE" -> SuccessGreen
                        "ECHEC" -> ErrorRedAccessible
                        else -> WarningAmber
                    },
                    icon = if (job.state == "ECHEC") Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle
                )
                if (job.state != "ENVOYE") {
                    OutlinedButton(onClick = onRetry, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Relancer")
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentsHistoryScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { SectionHeader("Historique documents & duplicatas", "${state.ops.printJobs.size} documents") }
        items(state.ops.printJobs, key = { it.id }) { job ->
            ElevatedCard(
                onClick = { if (job.orderId.isNotBlank()) navigator.openScreen(ScreenId.E075, job.orderId) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${job.documentType} (${job.protocol})", fontWeight = FontWeight.Bold)
                        Text(if (job.duplicate) "Duplicata" else "Original", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.recordPrintJob(job.orderId, job.documentType, job.protocol, job.paperWidthMm, 1L, true, "EN_FILE")
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Duplicata")
                    }
                }
            }
        }
    }
}
