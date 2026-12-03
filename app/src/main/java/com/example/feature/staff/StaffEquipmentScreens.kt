package com.example.feature.staff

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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.People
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.ChartSlice
import com.example.core.design.DonutBreakdownChartCard
import com.example.core.design.EmptyStateView
import com.example.core.design.HorizontalBarChartCard
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.MachineStatus
import com.example.core.model.UserRole
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.network.ExternalChannelLauncher
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.createEmployee
import com.example.ui.createMachine
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber
import com.example.ui.toggleEmployeePresence
import com.example.ui.updateMachineStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun Group13StaffRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E133 -> StaffListScreen(state, viewModel, navigator)
        ScreenId.E134 -> EmployeeDetailScreen(entityId, state, navigator)
        ScreenId.E135 -> StaffScheduleScreen(state)
        ScreenId.E136 -> AttendanceClockScreen(state, viewModel)
        ScreenId.E137 -> TeamPerformanceScreen(state)
        ScreenId.E138 -> EquipmentListScreen(state, viewModel, navigator)
        ScreenId.E139 -> MaintenanceScreen(entityId, state, viewModel)
        else -> StaffListScreen(state, viewModel, navigator)
    }
}

@Composable
private fun StaffListScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.RECEPTIONIST) }
    var schedule by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    ScreenId.E135 to "Planning",
                    ScreenId.E136 to "Pointage",
                    ScreenId.E137 to "Performance",
                    ScreenId.E138 to "Équipements",
                    ScreenId.E139 to "Maintenance"
                ).forEach { (sid, lbl) ->
                    OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text(lbl) }
                }
            }
            SectionHeader(
                title = "Personnel",
                subtitle = "${state.ops.employees.size} collaborateur(s)",
                actionText = if (showCreate) "Fermer" else "+ Ajouter",
                onAction = { showCreate = !showCreate }
            )
        }
        if (showCreate) {
            item {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = name, onValueChange = { name = it }, label = "Nom complet *")
                        PressingTextField(value = phone, onValueChange = { phone = it }, label = "Téléphone")
                        PressingTextField(value = schedule, onValueChange = { schedule = it }, label = "Horaires")
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(UserRole.RECEPTIONIST, UserRole.CASHIER, UserRole.WASHER, UserRole.PRESSER, UserRole.DRIVER).forEach { r ->
                                FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.labelFr) })
                            }
                        }
                        Button(
                            enabled = name.isNotBlank() && state.can(AppPermission.MANAGE_STAFF_RBAC),
                            onClick = { viewModel.createEmployee(name, phone, role, schedule); name = ""; phone = ""; showCreate = false },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Ajouter collaborateur") }
                    }
                }
            }
        }
        items(state.ops.employees, key = { it.id }) { emp ->
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E134, emp.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(emp.name, fontWeight = FontWeight.Bold)
                        Text("${UserRole.fromRaw(emp.roleId).labelFr} • ${emp.schedule}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(if (emp.presentToday) "Présent" else "Absent", if (emp.presentToday) SuccessGreen else WarningAmber)
                }
            }
        }
    }
}

@Composable
private fun EmployeeDetailScreen(entityId: String?, state: PressingAppUiState, navigator: AppNavigator) {
    val context = LocalContext.current
    val emp = state.ops.employees.firstOrNull { it.id == entityId } ?: state.ops.employees.firstOrNull()
    if (emp == null) {
        EmptyStateView(Icons.Filled.People, "Aucun collaborateur", "Ajoutez d'abord un collaborateur.")
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Fiche employé", emp.name)
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rôle : ${UserRole.fromRaw(emp.roleId).labelFr}", fontWeight = FontWeight.Bold)
                    Text("Téléphone : ${emp.phone.ifBlank { "-" }}")
                    Text("Horaires : ${emp.schedule}")
                    Text("Tâches accomplies : ${emp.tasksCompleted} • Dernier pointage : ${emp.lastCheckInText.ifBlank { "-" }}")
                    if (emp.phone.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { ExternalChannelLauncher.dialPhone(context, emp.phone) },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Appeler")
                            }
                            OutlinedButton(
                                onClick = { ExternalChannelLauncher.openWhatsApp(context, emp.phone, "Bonjour ${emp.name}, ") },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp")
                            }
                        }
                    }
                    OutlinedButton(onClick = { navigator.openScreen(ScreenId.E012) }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                        Text("Gérer les accès et rôles")
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffScheduleScreen(state: PressingAppUiState) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Planning personnel", "${state.ops.employees.size} créneau(x)") }
        items(state.ops.employees, key = { it.id }) { emp ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(emp.name, fontWeight = FontWeight.Bold)
                        Text(emp.schedule, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Absences : ${emp.absencesCount}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun AttendanceClockScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Pointage équipe", "Entrée / sortie horodatée") }
        items(state.ops.employees, key = { it.id }) { emp ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(emp.name, fontWeight = FontWeight.Bold)
                        Text("Dernier : ${emp.lastCheckInText.ifBlank { "Aucun" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = {
                            val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE).apply { timeZone = TimeZone.getTimeZone("Africa/Abidjan") }
                            viewModel.toggleEmployeePresence(emp, !emp.presentToday, sdf.format(Date()))
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) { Text(if (emp.presentToday) "Pointer sortie" else "Pointer entrée") }
                }
            }
        }
    }
}

@Composable
private fun TeamPerformanceScreen(state: PressingAppUiState) {
    val sorted = state.ops.employees.sortedByDescending { it.tasksCompleted }
    val perfSlices = sorted.take(8).mapIndexed { idx, emp ->
        ChartSlice(
            label = emp.name,
            value = emp.tasksCompleted.toDouble(),
            displayValue = "${emp.tasksCompleted} tâches",
            color = if (idx % 2 == 0) RoyalBlue else TurquoiseTealAccessible
        )
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Performance équipe", "${sorted.count { it.presentToday }}/${sorted.size} présent(s) aujourd'hui")
            HorizontalBarChartCard(
                title = "Volume de tâches par collaborateur",
                slices = perfSlices,
                emptyMessage = "Les tâches accomplies par l'équipe s'affichent ici en temps réel."
            )
        }
        items(sorted, key = { it.id }) { emp ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(emp.name, fontWeight = FontWeight.Bold)
                        Text(UserRole.fromRaw(emp.roleId).labelFr, style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip("${emp.tasksCompleted} tâches", RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun EquipmentListScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val machineTypes = listOf("Lave-linge industriel", "Sèche-linge", "Presse vapeur", "Machine à sec", "Chaudière")
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(machineTypes.first()) }
    var nextMaint by remember { mutableStateOf("") }

    val availableCount = state.ops.machines.count { it.status == MachineStatus.DISPONIBLE.name }
    val maintenanceCount = state.ops.machines.count { it.status == MachineStatus.MAINTENANCE.name }
    val breakdownCount = state.ops.machines.count { it.status == MachineStatus.PANNE.name }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Équipements & machines", "${state.ops.machines.size} machine(s)")
            if (state.ops.machines.isNotEmpty()) {
                DonutBreakdownChartCard(
                    title = "Disponibilité du parc machines",
                    centerLabel = "Parc",
                    centerValue = "${state.ops.machines.size}",
                    slices = listOf(
                        ChartSlice("Disponibles", availableCount.toDouble(), "$availableCount", SuccessGreen),
                        ChartSlice("Maintenance", maintenanceCount.toDouble(), "$maintenanceCount", WarningAmber),
                        ChartSlice("En panne", breakdownCount.toDouble(), "$breakdownCount", ErrorRedAccessible)
                    )
                )
            }
            if (state.can(AppPermission.MANAGE_MACHINES)) {
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = name, onValueChange = { name = it }, label = "Nom / N° machine *")
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            machineTypes.forEach { mt ->
                                FilterChip(selected = type == mt, onClick = { type = mt }, label = { Text(mt) })
                            }
                        }
                        PressingTextField(value = type, onValueChange = { type = it }, label = "Type d'équipement")
                        PressingTextField(value = nextMaint, onValueChange = { nextMaint = it }, label = "Prochaine révision")
                        Button(
                            enabled = name.isNotBlank(),
                            onClick = { viewModel.createMachine(name, type, nextMaint); name = ""; nextMaint = "" },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Ajouter équipement") }
                    }
                }
            }
        }
        items(state.ops.machines, key = { it.id }) { mac ->
            val st = MachineStatus.fromRaw(mac.status)
            ElevatedCard(onClick = { navigator.openScreen(ScreenId.E139, mac.id) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${mac.name} (${mac.machineType})", fontWeight = FontWeight.Bold)
                        Text("Révision : ${mac.nextMaintenanceText.ifBlank { "À planifier" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(st.labelFr, if (st == MachineStatus.DISPONIBLE) SuccessGreen else ErrorRedAccessible)
                }
            }
        }
    }
}

@Composable
private fun MaintenanceScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel) {
    var selected by remember(entityId, state.ops.machines) {
        mutableStateOf(state.ops.machines.firstOrNull { it.id == entityId } ?: state.ops.machines.firstOrNull())
    }
    if (selected == null) {
        EmptyStateView(Icons.Filled.Build, "Aucune machine", "Ajoutez d'abord un équipement.")
        return
    }
    var st by remember(selected!!.id) { mutableStateOf(MachineStatus.fromRaw(selected!!.status)) }
    var note by remember(selected!!.id) { mutableStateOf(selected!!.breakdownNote) }
    var costText by remember(selected!!.id) { mutableStateOf("0") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Maintenance équipements", selected!!.name)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.ops.machines.forEach { m ->
                    FilterChip(selected = selected?.id == m.id, onClick = { selected = m }, label = { Text(m.name) })
                }
            }
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(top = 8.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MachineStatus.entries.forEach { opt ->
                            FilterChip(selected = st == opt, onClick = { st = opt }, label = { Text(opt.labelFr) })
                        }
                    }
                    PressingTextField(value = note, onValueChange = { note = it }, label = "Rapport intervention / panne")
                    PressingTextField(value = costText, onValueChange = { costText = it.filter(Char::isDigit) }, label = "Coût intervention (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("Coût cumulé actuel : ${selected!!.maintenanceCostXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    Button(
                        enabled = state.can(AppPermission.MANAGE_MACHINES),
                        onClick = { viewModel.updateMachineStatus(selected!!, st, note, costText.toLongOrNull() ?: 0L) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Mettre à jour maintenance") }
                }
            }
        }
    }
}
