package com.example.feature.workshop

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.PhotoAttachBar
import com.example.core.design.QrBarcodeDialog
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Garment
import com.example.core.model.GarmentStage
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.advanceGarment
import com.example.ui.recordPrintJob
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTeal
import com.example.ui.theme.WarningAmber

@Composable
fun WorkshopScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    var searchCode by remember { mutableStateOf("") }
    var stageFilter by remember { mutableStateOf<GarmentStage?>(null) }
    var inspectGarment by remember { mutableStateOf<Garment?>(null) }
    var qrGarment by remember { mutableStateOf<Garment?>(null) }
    var tsplGarment by remember { mutableStateOf<Garment?>(null) }

    val garments = state.workflow.garments.filter { g ->
        val matchesStage = stageFilter == null || g.stage == stageFilter!!.name
        val matchesSearch = searchCode.isBlank() ||
            g.code.contains(searchCode, ignoreCase = true) ||
            g.orderNumber.contains(searchCode, ignoreCase = true) ||
            g.articleName.contains(searchCode, ignoreCase = true)
        matchesStage && matchesSearch
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchCode,
                    onValueChange = { searchCode = it },
                    label = { Text("Scanner / rechercher code pièce, lot ou commande") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workshop_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = stageFilter == null,
                        onClick = { stageFilter = null },
                        label = { Text("Toutes (${state.workflow.garments.size})") }
                    )
                    GarmentStage.entries.forEach { st ->
                        val count = state.workflow.garments.count { it.stage == st.name }
                        FilterChip(
                            selected = stageFilter == st,
                            onClick = { stageFilter = if (stageFilter == st) null else st },
                            label = { Text("${st.labelFr} ($count)") }
                        )
                    }
                }
            }

            if (garments.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.LocalLaundryService,
                        title = "Aucune pièce dans cet atelier",
                        description = "Les vêtements apparaissent ici dès la validation d'une commande."
                    )
                }
            } else {
                items(garments, key = { it.id }) { garment ->
                    val currentStage = GarmentStage.fromRaw(garment.stage)
                    val nextStage = nextWorkshopStage(currentStage)

                    ElevatedCard(
                        onClick = { inspectGarment = garment },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = garment.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusChip(
                                        label = currentStage.labelFr,
                                        color = when (currentStage) {
                                            GarmentStage.REMISE, GarmentStage.RANGEE -> SuccessGreen
                                            GarmentStage.INCIDENT, GarmentStage.REPRISE -> ErrorRed
                                            else -> RoyalBlue
                                        }
                                    )
                                    if (garment.express) StatusChip("Express", TurquoiseTeal)
                                }
                                IconButton(onClick = { qrGarment = garment }) {
                                    Icon(Icons.Filled.QrCode2, contentDescription = "QR ${garment.code}")
                                }
                            }
                            Text(
                                text = "${garment.articleName} (${garment.pieceRank}/${garment.pieceTotal}) • ${garment.serviceType}",
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            if (garment.color.isNotBlank() || garment.material.isNotBlank() || garment.rackLocation.isNotBlank()) {
                                Text(
                                    text = listOfNotNull(
                                        garment.color.takeIf { it.isNotBlank() },
                                        garment.material.takeIf { it.isNotBlank() },
                                        garment.rackLocation.takeIf { it.isNotBlank() }?.let { "Casier: $it" }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                            if (garment.damagedBlocked) {
                                Text(
                                    "BLOQUÉ INCIDENT : ${garment.reworkReason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (nextStage != null && !garment.damagedBlocked && state.can(AppPermission.WORKSHOP_TRANSITION)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.advanceGarment(garment, nextStage)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "→ ${nextStage.labelFr}",
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { tsplGarment = garment },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Étiquette", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inspectGarment?.let { g ->
        var rack by remember(g.id) { mutableStateOf(g.rackLocation) }
        var batchId by remember(g.id) { mutableStateOf(g.batchId) }
        var afterUri by remember(g.id) { mutableStateOf(g.afterPhotoUri) }
        var reason by remember(g.id) { mutableStateOf(g.reworkReason) }

        AlertDialog(
            onDismissRequest = { inspectGarment = null },
            title = { Text("Atelier & Contrôle • ${g.code}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${g.articleName} • Commande ${g.orderNumber}")
                    Text("Étape actuelle : ${GarmentStage.fromRaw(g.stage).labelFr}")
                    if (g.stainsNote.isNotBlank()) Text("Taches initiales : ${g.stainsNote}", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = batchId,
                        onValueChange = { batchId = it },
                        label = { Text("N° de lot lavage / machine") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rack,
                        onValueChange = { rack = it },
                        label = { Text("Emplacement portant / casier") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Note contrôle qualité / Reprise / Incident") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    PhotoAttachBar(
                        currentUri = afterUri,
                        onPhotoSelected = { uri, _ -> afterUri = uri }
                    )
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.can(AppPermission.QUALITY_CONTROL)) {
                            Button(onClick = {
                                viewModel.advanceGarment(
                                    garment = g,
                                    newStage = GarmentStage.EMBALLEE,
                                    rackLocation = rack,
                                    batchId = batchId,
                                    afterPhotoUri = afterUri,
                                    qualityPassed = true,
                                    damagedBlocked = false
                                )
                                inspectGarment = null
                            }) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Valider QC")
                            }
                        }
                        OutlinedButton(onClick = {
                            viewModel.advanceGarment(
                                garment = g,
                                newStage = GarmentStage.REPRISE,
                                rackLocation = rack,
                                batchId = batchId,
                                afterPhotoUri = afterUri,
                                qualityPassed = false,
                                reworkReason = reason.ifBlank { "Reprise demandée" }
                            )
                            inspectGarment = null
                        }) { Text("Reprise") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            viewModel.advanceGarment(
                                garment = g,
                                newStage = GarmentStage.INCIDENT,
                                rackLocation = rack,
                                batchId = batchId,
                                afterPhotoUri = afterUri,
                                damagedBlocked = true,
                                reworkReason = reason.ifBlank { "Article endommagé / bloqué" }
                            )
                            inspectGarment = null
                        }) {
                            Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = WarningAmber)
                            Spacer(Modifier.width(4.dp))
                            Text("Bloquer incident")
                        }
                        TextButton(onClick = { inspectGarment = null }) { Text("Fermer") }
                    }
                }
            }
        )
    }

    qrGarment?.let { g ->
        QrBarcodeDialog(
            title = "Traçabilité ${g.code}",
            codePayload = g.code,
            onDismiss = { qrGarment = null }
        )
    }

    tsplGarment?.let { g ->
        val order = state.workflow.orders.firstOrNull { it.id == g.orderId }
        val companyName = state.core.tenant?.name ?: "PRESSING PRO"
        val labelPreview = ThermalPrinterEngine.formatGarmentLabelText(companyName, g, order?.promisedAtEpochMs ?: 0L)
        AlertDialog(
            onDismissRequest = { tsplGarment = null },
            title = { Text("Étiquette vêtement • ${g.code}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(labelPreview, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.recordPrintJob(
                        orderId = g.orderId,
                        documentType = "ETIQUETTE_PIECE",
                        protocol = "TSPL",
                        paperWidthMm = 40L,
                        copies = 1L,
                        duplicate = false,
                        state = "EN_FILE"
                    )
                    tsplGarment = null
                }) { Text("Mettre en file d'impression") }
            },
            dismissButton = {
                TextButton(onClick = { tsplGarment = null }) { Text("Fermer") }
            }
        )
    }
}

private fun nextWorkshopStage(current: GarmentStage): GarmentStage? = when (current) {
    GarmentStage.RECUE -> GarmentStage.TRIEE
    GarmentStage.TRIEE -> GarmentStage.LAVAGE
    GarmentStage.LAVAGE -> GarmentStage.SECHAGE
    GarmentStage.SECHAGE -> GarmentStage.REPASSAGE
    GarmentStage.REPASSAGE -> GarmentStage.CONTROLE
    GarmentStage.CONTROLE -> GarmentStage.EMBALLEE
    GarmentStage.EMBALLEE -> GarmentStage.RANGEE
    GarmentStage.RANGEE -> GarmentStage.REMISE
    GarmentStage.REPRISE -> GarmentStage.CONTROLE
    GarmentStage.INCIDENT, GarmentStage.REMISE -> null
}
