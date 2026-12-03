package com.example.feature.workshop

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import com.example.core.design.EmptyStateView
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.Garment
import com.example.core.model.GarmentStage
import com.example.core.model.ServiceType
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.advanceGarment
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun Group08WorkshopRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E081 -> WorkshopKanbanHubScreen(state, viewModel, navigator)
        ScreenId.E082 -> WorkshopQueueScreen("File de tri", listOf(GarmentStage.RECUE), GarmentStage.TRIEE, "Valider le tri", state, viewModel, navigator)
        ScreenId.E083 -> WashBatchesScreen(state, viewModel, navigator)
        ScreenId.E084 -> WashSheetScreen(entityId, state, viewModel)
        ScreenId.E085 -> DryCleaningStationScreen(state, viewModel)
        ScreenId.E086 -> WorkshopQueueScreen("Séchage", listOf(GarmentStage.LAVAGE, GarmentStage.SECHAGE), GarmentStage.REPASSAGE, "Terminer séchage", state, viewModel, navigator)
        ScreenId.E087 -> WorkshopQueueScreen("Repassage & finition", listOf(GarmentStage.SECHAGE, GarmentStage.REPASSAGE), GarmentStage.CONTROLE, "Envoyer au QC", state, viewModel, navigator)
        ScreenId.E088 -> QualityControlStationScreen(state, viewModel)
        ScreenId.E089 -> ReworkStationScreen(state, viewModel)
        ScreenId.E090 -> WorkshopQueueScreen("Emballage", listOf(GarmentStage.EMBALLEE), GarmentStage.RANGEE, "Confirmer emballage", state, viewModel, navigator)
        ScreenId.E091 -> RackingStationScreen(state, viewModel)
        ScreenId.E092 -> WorkshopIncidentsScreen(state, viewModel)
        ScreenId.E093 -> WorkshopPlanningScreen(state, navigator)
        else -> WorkshopScreen(state, viewModel)
    }
}

@Composable
private fun WorkshopKanbanHubScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    val stations = listOf(
        ScreenId.E082 to "Tri",
        ScreenId.E083 to "Lots lavage",
        ScreenId.E085 to "À sec",
        ScreenId.E086 to "Séchage",
        ScreenId.E087 to "Repassage",
        ScreenId.E088 to "QC",
        ScreenId.E089 to "Reprises",
        ScreenId.E090 to "Emballage",
        ScreenId.E091 to "Rangement",
        ScreenId.E092 to "Incidents",
        ScreenId.E093 to "Planning"
    )
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            stations.forEach { (sid, label) ->
                OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text(label)
                }
            }
        }
        WorkshopScreen(state, viewModel)
    }
}

@Composable
private fun WorkshopQueueScreen(
    title: String,
    sourceStages: List<GarmentStage>,
    targetStage: GarmentStage,
    actionLabel: String,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    var query by remember { mutableStateOf("") }
    val items = state.workflow.garments
        .filter { !it.damagedBlocked && GarmentStage.fromRaw(it.stage) in sourceStages }
        .filter { query.isBlank() || it.code.contains(query, true) || it.orderNumber.contains(query, true) || it.articleName.contains(query, true) }
        .sortedByDescending { it.express }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(title, "${items.size} pièce(s) en file")
            PressingTextField(value = query, onValueChange = { query = it }, label = "Filtrer par code pièce, commande ou article")
            if (items.size > 1 && state.can(AppPermission.WORKSHOP_TRANSITION)) {
                Button(
                    onClick = { items.take(20).forEach { g -> viewModel.advanceGarment(g, targetStage) } },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).defaultMinSize(minHeight = 48.dp)
                ) { Text("$actionLabel — Lot complet (${items.size.coerceAtMost(20)} pièces)") }
            }
        }
        if (items.isEmpty()) {
            item { EmptyStateView(Icons.Filled.LocalLaundryService, "File vide", "Aucune pièce en attente sur ce poste.") }
        } else {
            items(items, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                            if (g.express) StatusChip("Express", WarningAmber)
                        }
                        Text("Commande ${g.orderNumber} • ${g.serviceType} • ${g.color} ${g.material}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { navigator.openScreen(ScreenId.E071, g.id) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                Text("Fiche")
                            }
                            if (state.can(AppPermission.WORKSHOP_TRANSITION)) {
                                Button(onClick = { viewModel.advanceGarment(g, targetStage) }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) {
                                    Text(actionLabel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WashBatchesScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var batchCode by remember { mutableStateOf("LOT-${(state.workflow.garments.size % 90) + 10}") }
    val candidates = state.workflow.garments.filter { it.stage == GarmentStage.TRIEE.name && !it.damagedBlocked }
    var selectedIds by remember(candidates.size) { mutableStateOf(candidates.take(5).map { it.id }.toSet()) }
    val inWash = state.workflow.garments.filter { it.stage == GarmentStage.LAVAGE.name }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Lots de lavage", "${candidates.size} triée(s) • ${inWash.size} en cours")
            PressingTextField(value = batchCode, onValueChange = { batchCode = it }, label = "Nom / N° de lot")
            if (candidates.isNotEmpty() && state.can(AppPermission.WORKSHOP_TRANSITION)) {
                Button(
                    enabled = selectedIds.isNotEmpty() && batchCode.isNotBlank(),
                    onClick = {
                        candidates.filter { it.id in selectedIds }.forEach { g ->
                            viewModel.advanceGarment(g, GarmentStage.LAVAGE, batchId = batchCode.trim())
                        }
                        selectedIds = emptySet()
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).defaultMinSize(minHeight = 48.dp)
                ) { Text("Lancer le lot $batchCode (${selectedIds.size} pièce(s))") }
            }
        }
        items(candidates, key = { it.id }) { g ->
            val checked = g.id in selectedIds
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { c -> selectedIds = if (c) selectedIds + g.id else selectedIds - g.id }
                    )
                    Column(Modifier.weight(1f)) {
                        Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                        Text("${g.color.ifBlank { "Standard" }} • ${g.serviceType}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        enabled = state.can(AppPermission.WORKSHOP_TRANSITION),
                        onClick = { viewModel.advanceGarment(g, GarmentStage.LAVAGE, batchId = batchCode.trim()) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) { Text("Seul") }
                }
            }
        }
        items(inWash, key = { "w_${it.id}" }) { g ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E084, g.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${g.code} • Lot ${g.batchId.ifBlank { "Général" }}", fontWeight = FontWeight.Bold)
                    StatusChip("En lavage", RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun WashSheetScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    val garment = state.workflow.garments.firstOrNull { it.id == entityId }
        ?: state.workflow.garments.firstOrNull { it.stage == GarmentStage.LAVAGE.name }
    if (garment == null) {
        EmptyStateView(Icons.Filled.LocalLaundryService, "Aucune fiche lavage active", "Lancez d'abord un lot de lavage.")
        return
    }
    var program by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Fiche lavage", "${garment.code} • Lot ${garment.batchId.ifBlank { "-" }}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pièce : ${garment.articleName} (${garment.material.ifBlank { "Textile" }})")
                    PressingTextField(value = program, onValueChange = { program = it }, label = "Programme validé")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.advanceGarment(garment, GarmentStage.INCIDENT, damagedBlocked = true, reworkReason = "Incident lavage ($program)") },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Incident", color = ErrorRedAccessible) }
                        Button(
                            onClick = { viewModel.advanceGarment(garment, GarmentStage.SECHAGE, batchId = garment.batchId) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                        ) { Text("Terminer -> Séchage") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DryCleaningStationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val items = state.workflow.garments.filter {
        it.serviceType == ServiceType.NETTOYAGE_A_SEC.name && it.stage in listOf(GarmentStage.RECUE.name, GarmentStage.TRIEE.name, GarmentStage.LAVAGE.name)
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Nettoyage à sec", "${items.size} pièce(s) dédiées solvant") }
        if (items.isEmpty()) {
            item { EmptyStateView(Icons.Filled.LocalLaundryService, "Aucune pièce nettoyage à sec", "Les pièces marquées Nettoyage à sec apparaissent ici.") }
        } else {
            items(items, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                            Text("Matière : ${g.material.ifBlank { "Délicate" }}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            enabled = state.can(AppPermission.WORKSHOP_TRANSITION),
                            onClick = { viewModel.advanceGarment(g, GarmentStage.REPASSAGE, batchId = "SEC") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Confirmer sec") }
                    }
                }
            }
        }
    }
}

@Composable
private fun QualityControlStationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val items = state.workflow.garments.filter { it.stage == GarmentStage.CONTROLE.name && !it.damagedBlocked }
    val reworkPresets = listOf("Tache persistante", "Repassage à reprendre", "Bouton / couture", "Odeur / rinçage")
    var selectedReworkReason by remember { mutableStateOf(reworkPresets.first()) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Contrôle qualité", "${items.size} pièce(s) à inspecter")
            Text("Motif de reprise par défaut :", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                reworkPresets.forEach { preset ->
                    FilterChip(selected = selectedReworkReason == preset, onClick = { selectedReworkReason = preset }, label = { Text(preset) })
                }
            }
            PressingTextField(value = selectedReworkReason, onValueChange = { selectedReworkReason = it }, label = "Motif précis si reprise")
        }
        if (items.isEmpty()) {
            item { EmptyStateView(Icons.Filled.CheckCircle, "Aucune pièce en attente QC", "Les pièces repassées arrivent ici pour validation.") }
        } else {
            items(items, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                        Text("Taches initiales : ${g.stainsNote.ifBlank { "Aucune" }}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                enabled = state.can(AppPermission.QUALITY_CONTROL),
                                onClick = {
                                    viewModel.advanceGarment(
                                        g,
                                        GarmentStage.REPRISE,
                                        qualityPassed = false,
                                        reworkReason = selectedReworkReason.ifBlank { "Qualité insuffisante" }
                                    )
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Reprise") }
                            Button(
                                enabled = state.can(AppPermission.QUALITY_CONTROL),
                                onClick = { viewModel.advanceGarment(g, GarmentStage.EMBALLEE, qualityPassed = true, damagedBlocked = false) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) { Text("Accepter") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReworkStationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val items = state.workflow.garments.filter { it.stage == GarmentStage.REPRISE.name }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Reprises traitement", "${items.size} reprise(s) en cours") }
        if (items.isEmpty()) {
            item { EmptyStateView(Icons.Filled.CheckCircle, "Aucune reprise", "Toutes les pièces ont passé le contrôle qualité.") }
        } else {
            items(items, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                            Text("Motif : ${g.reworkReason.ifBlank { "À vérifier" }}", style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                        }
                        Button(onClick = { viewModel.advanceGarment(g, GarmentStage.CONTROLE, reworkReason = "") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                            Text("Retour QC")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RackingStationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val rackPresets = listOf("PORTANT-A1", "PORTANT-A2", "PORTANT-B1", "CASIER-01", "VIP-01")
    var rackInput by remember { mutableStateOf(rackPresets.first()) }
    val items = state.workflow.garments.filter { it.stage == GarmentStage.EMBALLEE.name || it.stage == GarmentStage.RANGEE.name }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Rangement & Casiers", "${items.size} pièce(s)")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rackPresets.forEach { preset ->
                    val count = state.workflow.garments.count { it.rackLocation == preset && it.stage == GarmentStage.RANGEE.name }
                    FilterChip(
                        selected = rackInput == preset,
                        onClick = { rackInput = preset },
                        label = { Text("$preset ($count)") }
                    )
                }
            }
            PressingTextField(value = rackInput, onValueChange = { rackInput = it }, label = "Emplacement casier / portant cible")
        }
        items(items, key = { it.id }) { g ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold)
                        Text("Actuel : ${g.rackLocation.ifBlank { "Non rangé" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        enabled = rackInput.isNotBlank() && state.can(AppPermission.WORKSHOP_TRANSITION),
                        onClick = { viewModel.advanceGarment(g, GarmentStage.RANGEE, rackLocation = rackInput.trim()) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) { Text("Affecter") }
                }
            }
        }
    }
}

@Composable
private fun WorkshopIncidentsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val incidents = state.workflow.garments.filter { it.damagedBlocked || it.stage == GarmentStage.INCIDENT.name }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Incidents atelier", "${incidents.size} incident(s) bloqué(s)") }
        if (incidents.isEmpty()) {
            item { EmptyStateView(Icons.Filled.ReportProblem, "Aucun incident actif", "Les vêtements bloqués pour défaut ou sinistre apparaissent ici.") }
        } else {
            items(incidents, key = { it.id }) { g ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${g.code} • ${g.articleName}", fontWeight = FontWeight.Bold, color = ErrorRedAccessible)
                            Text(g.reworkReason.ifBlank { "Incident signalé" }, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            enabled = state.can(AppPermission.QUALITY_CONTROL),
                            onClick = { viewModel.advanceGarment(g, GarmentStage.CONTROLE, damagedBlocked = false, reworkReason = "Incident résolu") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("Résoudre") }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopPlanningScreen(state: PressingAppUiState, navigator: AppNavigator) {
    val staff = state.ops.employees
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Planning atelier", "${state.workflow.garments.count { it.stage != GarmentStage.REMISE.name }} pièces actives") }
        items(staff, key = { it.id }) { emp ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E134, emp.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(emp.name, fontWeight = FontWeight.Bold)
                        Text("${emp.roleId} • ${emp.schedule}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(if (emp.presentToday) "Présent" else "Absent", if (emp.presentToday) SuccessGreen else WarningAmber)
                }
            }
        }
    }
}
