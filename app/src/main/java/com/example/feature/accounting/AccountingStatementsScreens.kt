package com.example.feature.accounting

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import com.example.core.accounting.JournalLineInput
import com.example.core.accounting.SyscohadaEngine
import com.example.core.design.ChartSlice
import com.example.core.design.ConfirmIrreversibleDialog
import com.example.core.design.EmptyStateView
import com.example.core.design.HorizontalBarChartCard
import com.example.core.design.PressingTextField
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.formatXof
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.closeAccountingPeriod
import com.example.ui.createAccount
import com.example.ui.postManualJournalEntry
import com.example.ui.reverseJournalEntry
import com.example.ui.theme.ErrorRedAccessible
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun Group11AccountingRouter(
    screenId: ScreenId,
    entityId: String?,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    when (screenId) {
        ScreenId.E112 -> ChartOfAccountsScreen(state, viewModel)
        ScreenId.E113 -> AccountingHubScreen(state, viewModel, navigator)
        ScreenId.E114 -> ManualJournalEntryScreen(state, viewModel, navigator)
        ScreenId.E115 -> JournalEntryDetailScreen(entityId, state, viewModel, navigator)
        ScreenId.E116 -> GeneralLedgerScreen(state)
        ScreenId.E117 -> TrialBalanceScreen(state)
        ScreenId.E118 -> ReceivablesPayablesScreen(state)
        ScreenId.E119 -> ExpensesPostingScreen(state, viewModel)
        ScreenId.E120 -> FixedAssetsDepreciationScreen(state, viewModel)
        ScreenId.E121 -> BalanceSheetScreen(state)
        ScreenId.E122 -> IncomeStatementScreen(state)
        ScreenId.E123 -> AccountingClosingScreen(state, viewModel)
        ScreenId.E124 -> TaxAndExportsScreen(state)
        else -> AccountingScreen(state, viewModel)
    }
}

@Composable
private fun AccountingHubScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                ScreenId.E112 to "Plan",
                ScreenId.E114 to "Saisie",
                ScreenId.E116 to "Grand livre",
                ScreenId.E117 to "Balance",
                ScreenId.E118 to "Tiers",
                ScreenId.E119 to "Charges",
                ScreenId.E120 to "Immos",
                ScreenId.E121 to "Bilan",
                ScreenId.E122 to "Résultat",
                ScreenId.E123 to "Clôture",
                ScreenId.E124 to "TVA & Exports"
            ).forEach { (sid, lbl) ->
                OutlinedButton(onClick = { navigator.openScreen(sid) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) { Text(lbl) }
            }
        }
        AccountingScreen(state, viewModel)
    }
}

@Composable
private fun ChartOfAccountsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var code by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("CHARGE") }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Plan comptable SYSCOHADA", "${state.finance.accounts.size} compte(s)")
            if (state.can(AppPermission.POST_JOURNAL_ENTRY)) {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = code, onValueChange = { code = it }, label = "Numéro de compte")
                        PressingTextField(value = label, onValueChange = { label = it }, label = "Intitulé *")
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("ACTIF", "PASSIF", "CHARGE", "PRODUIT", "TRESORERIE").forEach { t ->
                                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                            }
                        }
                        Button(
                            enabled = code.trim().length >= 2 && label.trim().length >= 2,
                            onClick = { viewModel.createAccount(code, label, type); code = ""; label = "" },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                        ) { Text("Créer compte") }
                    }
                }
            }
        }
        items(state.finance.accounts.sortedBy { it.code }, key = { it.id }) { acc ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${acc.code} • ${acc.label}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    StatusChip(acc.accountType, RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun ManualJournalEntryScreen(state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    var journalType by remember { mutableStateOf("OD") }
    var ref by remember { mutableStateOf("OD-${state.finance.journalEntries.size + 1}") }
    var desc by remember { mutableStateOf("") }
    var debitCode by remember { mutableStateOf("601") }
    var creditCode by remember { mutableStateOf("571") }
    var amountText by remember { mutableStateOf("") }
    val amt = amountText.toLongOrNull() ?: 0L

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Saisie écriture", "Partie double équilibrée SYSCOHADA")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("OD", "ACHATS", "CAISSE", "BANQUE", "VENTES").forEach { jt ->
                            FilterChip(selected = journalType == jt, onClick = { journalType = jt }, label = { Text(jt) })
                        }
                    }
                    PressingTextField(value = ref, onValueChange = { ref = it }, label = "Référence pièce *")
                    PressingTextField(value = desc, onValueChange = { desc = it }, label = "Libellé *")
                    if (state.finance.accounts.isNotEmpty()) {
                        Text("Compte Débit rapide :", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.finance.accounts.sortedBy { it.code }.take(12).forEach { acc ->
                                FilterChip(selected = debitCode == acc.code, onClick = { debitCode = acc.code }, label = { Text("${acc.code} ${acc.label.take(10)}") })
                            }
                        }
                    }
                    PressingTextField(value = debitCode, onValueChange = { debitCode = it }, label = "Compte Débit *")
                    if (state.finance.accounts.isNotEmpty()) {
                        Text("Compte Crédit rapide :", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.finance.accounts.sortedBy { it.code }.take(12).forEach { acc ->
                                FilterChip(selected = creditCode == acc.code, onClick = { creditCode = acc.code }, label = { Text("${acc.code} ${acc.label.take(10)}") })
                            }
                        }
                    }
                    PressingTextField(value = creditCode, onValueChange = { creditCode = it }, label = "Compte Crédit *")
                    PressingTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit) }, label = "Montant (FCFA) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("Contrôle équilibre : Débit ${amt.formatXof()} = Crédit ${amt.formatXof()}", color = if (amt > 0L) SuccessGreen else WarningAmber)
                    Button(
                        enabled = amt > 0L && desc.isNotBlank() && state.can(AppPermission.POST_JOURNAL_ENTRY),
                        onClick = {
                            val dLbl = state.finance.accounts.firstOrNull { it.code == debitCode }?.label ?: "Compte $debitCode"
                            val cLbl = state.finance.accounts.firstOrNull { it.code == creditCode }?.label ?: "Compte $creditCode"
                            viewModel.postManualJournalEntry(journalType, ref, desc, listOf(JournalLineInput(debitCode, dLbl, debitXof = amt), JournalLineInput(creditCode, cLbl, creditXof = amt)))
                            navigator.back()
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Comptabiliser") }
                }
            }
        }
    }
}

@Composable
private fun JournalEntryDetailScreen(entityId: String?, state: PressingAppUiState, viewModel: PressingViewModel, navigator: AppNavigator) {
    val entry = state.finance.journalEntries.firstOrNull { it.id == entityId } ?: state.finance.journalEntries.firstOrNull()
    if (entry == null) {
        EmptyStateView(Icons.Filled.AccountBalance, "Aucune écriture", "Sélectionnez une écriture dans les journaux.")
        return
    }
    var showConfirm by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Détail écriture ${entry.reference}", "${entry.journalType} • Période ${entry.periodKey}")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(entry.status, if (entry.status == "CONTREPASSE") ErrorRedAccessible else SuccessGreen)
                    Text(entry.description, fontWeight = FontWeight.SemiBold)
                    entry.linesSummary.forEach { raw ->
                        val ln = SyscohadaEngine.parseLineSummary(raw)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${ln.accountCode} ${ln.accountLabel}", modifier = Modifier.weight(1f))
                            Text(if (ln.debitXof > 0L) "D ${ln.debitXof.formatXof()}" else "C ${ln.creditXof.formatXof()}")
                        }
                    }
                    if (entry.status == "VALIDE" && state.can(AppPermission.POST_JOURNAL_ENTRY)) {
                        Button(onClick = { showConfirm = true }, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)) {
                            Text("Contrepasser l'écriture")
                        }
                    }
                }
            }
        }
    }
    if (showConfirm) {
        ConfirmIrreversibleDialog(
            title = "Contrepasser ${entry.reference} ?",
            message = "Une écriture inverse de ${entry.totalDebitXof.formatXof()} sera créée.",
            confirmLabel = "Contrepasser",
            onConfirm = {
                showConfirm = false
                viewModel.reverseJournalEntry(entry)
                navigator.back()
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun GeneralLedgerScreen(state: PressingAppUiState) {
    var selectedCode by remember { mutableStateOf(state.finance.accounts.firstOrNull()?.code ?: "706") }
    val matching = state.finance.journalEntries.filter { entry ->
        entry.linesSummary.any { SyscohadaEngine.parseLineSummary(it).accountCode == selectedCode }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Grand livre", "Compte $selectedCode • ${matching.size} mouvement(s)")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.finance.accounts.sortedBy { it.code }.forEach { acc ->
                    FilterChip(selected = selectedCode == acc.code, onClick = { selectedCode = acc.code }, label = { Text(acc.code) })
                }
            }
        }
        items(matching, key = { it.id }) { je ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text("${je.reference} (${je.journalType})", fontWeight = FontWeight.Bold)
                    Text(je.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun TrialBalanceScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val rows = remember(state.finance.accounts, state.finance.journalEntries) {
        SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries)
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader(
                title = "Balance générale",
                subtitle = "${rows.size} compte(s) mouvementés",
                actionText = "Export CSV",
                onAction = {
                    val csv = buildString {
                        appendLine("Compte;Libelle;Debit;Credit;Solde")
                        rows.forEach { appendLine("${it.accountCode};${it.accountLabel};${it.totalDebitXof};${it.totalCreditXof};${it.balanceXof}") }
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "balance_syscohada.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Balance générale"))
                    }
                }
            )
        }
        items(rows, key = { it.accountCode }) { row ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("${row.accountCode} • ${row.accountLabel}", fontWeight = FontWeight.Bold)
                        Text("D ${row.totalDebitXof.formatXof()} | C ${row.totalCreditXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(row.balanceXof.formatXof(), fontWeight = FontWeight.Bold, color = RoyalBlue)
                }
            }
        }
    }
}

@Composable
private fun ReceivablesPayablesScreen(state: PressingAppUiState) {
    val debtors = state.core.customers.filter { it.balanceDueXof > 0L }
    val creditors = state.ops.suppliers.filter { it.debtXof > 0L }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionHeader("Créances et dettes", "Clients débiteurs (${debtors.size}) • Fournisseurs (${creditors.size})") }
        items(debtors, key = { "c_${it.id}" }) { c ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Client : ${c.name}", fontWeight = FontWeight.SemiBold)
                    Text(c.balanceDueXof.formatXof(), color = WarningAmber, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(creditors, key = { "s_${it.id}" }) { s ->
            Card(shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Fournisseur : ${s.name}", fontWeight = FontWeight.SemiBold)
                    Text(s.debtXof.formatXof(), color = ErrorRedAccessible, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ExpensesPostingScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var code by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("ESPECES") }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Charges et dépenses", "Imputation directe SYSCOHADA")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = code, onValueChange = { code = it }, label = "Compte charge *")
                    PressingTextField(value = label, onValueChange = { label = it }, label = "Libellé dépense *")
                    PressingTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit) }, label = "Montant (FCFA) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ESPECES", "BANQUE", "FOURNISSEUR").forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                        }
                    }
                    Button(
                        enabled = code.isNotBlank() && (amountText.toLongOrNull() ?: 0L) > 0L && label.isNotBlank() && state.can(AppPermission.POST_JOURNAL_ENTRY),
                        onClick = {
                            val amt = amountText.toLongOrNull() ?: 0L
                            val lines = SyscohadaEngine.buildExpenseEntryLines(code, label, amt, method)
                            viewModel.postManualJournalEntry("ACHATS", "DEP-${state.finance.journalEntries.size + 1}", label, lines)
                            code = ""; label = ""; amountText = ""
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Enregistrer dépense") }
                }
            }
        }
    }
}

@Composable
private fun FixedAssetsDepreciationScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var name by remember { mutableStateOf(state.ops.machines.firstOrNull()?.name ?: "") }
    var valueText by remember { mutableStateOf("") }
    var yearsText by remember { mutableStateOf("") }
    var monthsText by remember { mutableStateOf("") }
    val schedule = SyscohadaEngine.computeLinearDepreciation(
        assetName = name,
        assetValueXof = valueText.toLongOrNull() ?: 0L,
        usefulLifeYears = yearsText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
        elapsedMonths = monthsText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    )

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Immobilisations & amortissements", "Amortissement linéaire SYSCOHADA")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = name, onValueChange = { name = it }, label = "Équipement / Immobilisation")
                    PressingTextField(value = valueText, onValueChange = { valueText = it.filter(Char::isDigit) }, label = "Valeur brute (FCFA)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PressingTextField(value = yearsText, onValueChange = { yearsText = it.filter(Char::isDigit) }, label = "Durée (ans)", modifier = Modifier.weight(1f))
                        PressingTextField(value = monthsText, onValueChange = { monthsText = it.filter(Char::isDigit) }, label = "Mois écoulés", modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider()
                    Text("Dotation annuelle : ${schedule.annualDepreciationXof.formatXof()}")
                    Text("Cumul amorti : ${schedule.accumulatedDepreciationXof.formatXof()}")
                    Text("Valeur nette comptable (VNC) : ${schedule.netBookValueXof.formatXof()}", fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Button(
                        enabled = name.isNotBlank() && schedule.monthlyDepreciationXof > 0L && state.can(AppPermission.POST_JOURNAL_ENTRY),
                        onClick = {
                            val lines = SyscohadaEngine.buildDepreciationEntryLines(schedule.monthlyDepreciationXof, schedule.assetName)
                            viewModel.postManualJournalEntry("OD", "AMORT-${state.finance.journalEntries.size + 1}", "Dotation mensuelle ${schedule.assetName}", lines)
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Comptabiliser dotation mensuelle (${schedule.monthlyDepreciationXof.formatXof()})") }
                }
            }
        }
    }
}

@Composable
private fun BalanceSheetScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val tb = remember(state.finance.accounts, state.finance.journalEntries) { SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries) }
    val st = remember(tb) { SyscohadaEngine.computeFinancialStatements(tb) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader(
                title = "Bilan SYSCOHADA",
                actionText = "CSV",
                onAction = {
                    val csv = buildString {
                        appendLine("Poste;MontantXOF")
                        appendLine("Actif_Tresorerie;${st.cashTreasuryXof}")
                        appendLine("Actif_Clients;${st.customerReceivablesXof}")
                        appendLine("Total_Actif;${st.totalAssetsXof}")
                        appendLine("Passif_Fournisseurs;${st.supplierPayablesXof}")
                        appendLine("Total_Passif;${st.totalLiabilitiesXof}")
                    }
                    ThermalPrinterEngine.exportCsvFile(context, "bilan_syscohada.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Bilan SYSCOHADA"))
                    }
                }
            )
            HorizontalBarChartCard(
                title = "Structure Actif / Passif",
                slices = listOf(
                    ChartSlice("Trésorerie", st.cashTreasuryXof.coerceAtLeast(0L).toDouble(), st.cashTreasuryXof.formatXof(), SuccessGreen),
                    ChartSlice("Créances clients", st.customerReceivablesXof.coerceAtLeast(0L).toDouble(), st.customerReceivablesXof.formatXof(), RoyalBlue),
                    ChartSlice("Dettes fournisseurs", st.supplierPayablesXof.coerceAtLeast(0L).toDouble(), st.supplierPayablesXof.formatXof(), WarningAmber)
                )
            )
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ACTIF : Trésorerie ${st.cashTreasuryXof.formatXof()} • Clients ${st.customerReceivablesXof.formatXof()}")
                    Text("Total Actif : ${st.totalAssetsXof.formatXof()}", fontWeight = FontWeight.Bold, color = RoyalBlue)
                    HorizontalDivider()
                    Text("PASSIF : Fournisseurs ${st.supplierPayablesXof.formatXof()}")
                    Text("Total Passif suivi : ${st.totalLiabilitiesXof.formatXof()}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun IncomeStatementScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val tb = remember(state.finance.accounts, state.finance.journalEntries) { SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries) }
    val st = remember(tb) { SyscohadaEngine.computeFinancialStatements(tb) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader(
                title = "Compte de résultat",
                actionText = "CSV",
                onAction = {
                    val csv = "Rubrique;MontantXOF\nProduits_Cl7;${st.totalRevenueXof}\nCharges_Cl6;${st.totalExpensesXof}\nResultat_Net;${st.netIncomeXof}\n"
                    ThermalPrinterEngine.exportCsvFile(context, "compte_resultat_syscohada.csv", csv).onSuccess {
                        context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Compte de résultat"))
                    }
                }
            )
            HorizontalBarChartCard(
                title = "Équilibre d'exploitation",
                slices = listOf(
                    ChartSlice("Produits (Cl. 7)", st.totalRevenueXof.coerceAtLeast(0L).toDouble(), st.totalRevenueXof.formatXof(), SuccessGreen),
                    ChartSlice("Charges (Cl. 6)", st.totalExpensesXof.coerceAtLeast(0L).toDouble(), st.totalExpensesXof.formatXof(), ErrorRedAccessible)
                )
            )
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Produits d'exploitation (Cl. 7) : ${st.totalRevenueXof.formatXof()}")
                    Text("Charges d'exploitation (Cl. 6) : ${st.totalExpensesXof.formatXof()}")
                    HorizontalDivider()
                    Text("Résultat net : ${st.netIncomeXof.formatXof()}", fontWeight = FontWeight.ExtraBold, color = if (st.netIncomeXof >= 0L) SuccessGreen else ErrorRedAccessible)
                }
            }
        }
    }
}

@Composable
private fun AccountingClosingScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    var periodKey by remember { mutableStateOf(SyscohadaEngine.currentPeriodKey()) }
    var showConfirm by remember { mutableStateOf(false) }
    val entriesInPeriod = state.finance.journalEntries.filter { it.periodKey == periodKey }
    val unbalanced = entriesInPeriod.count { it.totalDebitXof != it.totalCreditXof }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Clôture comptable", "Verrouillage mensuel de période")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressingTextField(value = periodKey, onValueChange = { periodKey = it }, label = "Période (AAAA-MM)")
                    Text("Écritures sur la période : ${entriesInPeriod.size} • Anomalies équilibre : $unbalanced")
                    Button(
                        enabled = unbalanced == 0 && entriesInPeriod.isNotEmpty() && state.can(AppPermission.CLOSE_ACCOUNTING_PERIOD),
                        onClick = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Clôturer période $periodKey") }
                }
            }
        }
    }
    if (showConfirm) {
        ConfirmIrreversibleDialog(
            title = "Clôturer la période $periodKey ?",
            message = "Les écritures validées de cette période seront verrouillées en statut CLOTURE.",
            confirmLabel = "Clôturer",
            onConfirm = {
                showConfirm = false
                viewModel.closeAccountingPeriod(periodKey)
            },
            onDismiss = { showConfirm = false }
        )
    }
}

@Composable
private fun TaxAndExportsScreen(state: PressingAppUiState) {
    val context = LocalContext.current
    val vat = remember(state.workflow.orders, state.finance.journalEntries) {
        SyscohadaEngine.computeVatSummary(state.workflow.orders, state.finance.journalEntries)
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Fiscalité & exports", "TVA & liasse CSV")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Chiffre d'affaires taxable : ${vat.taxableSalesXof.formatXof()}")
                    Text("TVA facturée commandes : ${vat.collectedVatOrdersXof.formatXof()}")
                    Text("TVA récupérable (445) : ${vat.recoverableVatXof.formatXof()}")
                    HorizontalDivider()
                    Text("TVA nette à reverser : ${vat.netVatDueXof.formatXof()}", fontWeight = FontWeight.Bold, color = RoyalBlue)
                    OutlinedButton(
                        onClick = {
                            val csv = "CA_Taxable;TVA_Facturee;TVA_Recuperable;TVA_Nette\n${vat.taxableSalesXof};${vat.collectedVatOrdersXof};${vat.recoverableVatXof};${vat.netVatDueXof}\n"
                            ThermalPrinterEngine.exportCsvFile(context, "declaration_tva.csv", csv).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Export TVA"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Exporter déclaration TVA (CSV)") }
                    Button(
                        onClick = {
                            val fec = buildString {
                                appendLine("JournalCode;EcritureNum;Periode;CompteNum;CompteLib;EcritureLib;Debit;Credit;Statut")
                                state.finance.journalEntries.forEach { entry ->
                                    entry.linesSummary.forEach { raw ->
                                        val ln = SyscohadaEngine.parseLineSummary(raw)
                                        appendLine("${entry.journalType};${entry.reference};${entry.periodKey};${ln.accountCode};${ln.accountLabel};${entry.description};${ln.debitXof};${ln.creditXof};${entry.status}")
                                    }
                                }
                            }
                            ThermalPrinterEngine.exportCsvFile(context, "fec_syscohada_complet.csv", fec).onSuccess {
                                context.startActivity(ThermalPrinterEngine.shareFileIntent(context, it, "text/csv", "Export FEC SYSCOHADA"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Exporter fichier FEC comptable (${state.finance.journalEntries.size} écritures)") }
                }
            }
        }
    }
}
