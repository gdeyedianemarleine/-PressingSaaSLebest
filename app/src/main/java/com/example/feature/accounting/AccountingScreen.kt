package com.example.feature.accounting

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.core.design.EmptyStateView
import com.example.core.design.StatusChip
import com.example.core.model.AppPermission
import com.example.core.model.formatXof
import com.example.core.printer.ThermalPrinterEngine
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.createAccount
import com.example.ui.postManualJournalEntry
import com.example.ui.reverseJournalEntry
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen

@Composable
fun AccountingScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel
) {
    val context = LocalContext.current
    var tabIdx by remember { mutableIntStateOf(0) }
    var journalFilter by remember { mutableStateOf("TOUS") }
    var showNewEntry by remember { mutableStateOf(false) }
    var showNewAccount by remember { mutableStateOf(false) }

    val trialBalance = remember(state.finance.accounts, state.finance.journalEntries) {
        SyscohadaEngine.computeTrialBalance(state.finance.accounts, state.finance.journalEntries)
    }
    val statements = remember(trialBalance) {
        SyscohadaEngine.computeFinancialStatements(trialBalance)
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TabRow(selectedTabIndex = tabIdx) {
            listOf("Journaux", "Balance", "États", "Plan").forEachIndexed { i, title ->
                Tab(selected = tabIdx == i, onClick = { tabIdx = i }, text = { Text(title) })
            }
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIdx) {
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (state.can(AppPermission.POST_JOURNAL_ENTRY)) {
                                    Button(
                                        onClick = { showNewEntry = true },
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Nouvelle écriture", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val csv = buildString {
                                            appendLine("Reference;Journal;Periode;Statut;DebitXOF;CreditXOF;Description")
                                            state.finance.journalEntries.forEach {
                                                appendLine("${it.reference};${it.journalType};${it.periodKey};${it.status};${it.totalDebitXof};${it.totalCreditXof};${it.description}")
                                            }
                                        }
                                        ThermalPrinterEngine.exportCsvFile(context, "journal_syscohada.csv", csv)
                                            .onSuccess { file ->
                                                context.startActivity(
                                                    ThermalPrinterEngine.shareFileIntent(context, file, "text/csv", "Exporter Journal SYSCOHADA")
                                                )
                                            }
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("CSV", maxLines = 1)
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("TOUS", "VENTES", "CAISSE", "BANQUE", "ACHATS", "OD").forEach { jt ->
                                    FilterChip(selected = journalFilter == jt, onClick = { journalFilter = jt }, label = { Text(jt) })
                                }
                            }
                        }

                        val filtered = state.finance.journalEntries.filter {
                            journalFilter == "TOUS" || it.journalType == journalFilter
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Filled.AccountBalance,
                                    title = "Aucune écriture comptable",
                                    description = "Les écritures SYSCOHADA sont générées automatiquement lors des ventes, encaissements ou saisies manuelles."
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { je ->
                                Card(shape = RoundedCornerShape(14.dp)) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${je.journalType} • ${je.reference}",
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            StatusChip(
                                                label = je.status,
                                                color = if (je.status == "CONTREPASSE") ErrorRed else SuccessGreen
                                            )
                                        }
                                        Text(je.description, style = MaterialTheme.typography.bodySmall)
                                        je.linesSummary.forEach { raw ->
                                            val parsed = SyscohadaEngine.parseLineSummary(raw)
                                            Text(
                                                text = "${parsed.accountCode} ${parsed.accountLabel} : " +
                                                    if (parsed.debitXof > 0L) "D ${parsed.debitXof.formatXof()}" else "C ${parsed.creditXof.formatXof()}",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Total : ${je.totalDebitXof.formatXof()}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (je.status == "VALIDE" && state.can(AppPermission.POST_JOURNAL_ENTRY)) {
                                                TextButton(onClick = { viewModel.reverseJournalEntry(je) }) {
                                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Contrepasser")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (trialBalance.isEmpty()) {
                            item {
                                EmptyStateView(
                                    icon = Icons.Filled.AccountBalance,
                                    title = "Balance générale vide",
                                    description = "Les soldes des comptes apparaîtront dès la première écriture validée."
                                )
                            }
                        } else {
                            items(trialBalance, key = { it.accountCode }) { row ->
                                Card(shape = RoundedCornerShape(12.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${row.accountCode} • ${row.accountLabel}", fontWeight = FontWeight.SemiBold)
                                            Text("Débit ${row.totalDebitXof.formatXof()} | Crédit ${row.totalCreditXof.formatXof()}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text(
                                            row.balanceXof.formatXof(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (row.balanceXof >= 0L) RoyalBlue else ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Compte de résultat (SYSCOHADA)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    StatementRow("Produits d'exploitation (Cl. 7)", statements.totalRevenueXof)
                                    StatementRow("Charges d'exploitation (Cl. 6)", statements.totalExpensesXof)
                                    HorizontalDivider()
                                    StatementRow("Résultat net", statements.netIncomeXof, bold = true)
                                }
                            }
                        }
                        item {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Bilan synthétique (SYSCOHADA)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    StatementRow("Trésorerie (521 / 571)", statements.cashTreasuryXof)
                                    StatementRow("Créances clients (411)", statements.customerReceivablesXof)
                                    StatementRow("Total Actif suivi", statements.totalAssetsXof, bold = true)
                                    HorizontalDivider()
                                    StatementRow("Dettes fournisseurs (401)", statements.supplierPayablesXof)
                                    StatementRow("Total Passif suivi", statements.totalLiabilitiesXof, bold = true)
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            if (state.can(AppPermission.POST_JOURNAL_ENTRY)) {
                                Button(onClick = { showNewAccount = true }) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ajouter un compte SYSCOHADA")
                                }
                            }
                        }
                        items(state.finance.accounts.sortedBy { it.code }, key = { it.id }) { acc ->
                            Card(shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${acc.code} • ${acc.label}", fontWeight = FontWeight.SemiBold)
                                    }
                                    StatusChip(acc.accountType, RoyalBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewEntry) {
        var journalType by remember { mutableStateOf("OD") }
        var ref by remember { mutableStateOf("OD-${state.finance.journalEntries.size + 1}") }
        var desc by remember { mutableStateOf("") }
        var debitCode by remember { mutableStateOf("601") }
        var creditCode by remember { mutableStateOf("571") }
        var amountText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showNewEntry = false },
            title = { Text("Écriture en partie double") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("OD", "ACHATS", "CAISSE", "BANQUE", "VENTES").forEach { jt ->
                            FilterChip(selected = journalType == jt, onClick = { journalType = jt }, label = { Text(jt) })
                        }
                    }
                    OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Référence pièce") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Libellé *") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = debitCode, onValueChange = { debitCode = it }, label = { Text("Compte Débit") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = creditCode, onValueChange = { creditCode = it }, label = { Text("Compte Crédit") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("Montant équilibré (FCFA)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                val amt = amountText.toLongOrNull() ?: 0L
                Button(
                    enabled = amt > 0L && desc.isNotBlank() && debitCode.isNotBlank() && creditCode.isNotBlank(),
                    onClick = {
                        val dLabel = state.finance.accounts.firstOrNull { it.code == debitCode }?.label ?: "Compte $debitCode"
                        val cLabel = state.finance.accounts.firstOrNull { it.code == creditCode }?.label ?: "Compte $creditCode"
                        viewModel.postManualJournalEntry(
                            journalType = journalType,
                            reference = ref,
                            description = desc,
                            lines = listOf(
                                JournalLineInput(debitCode, dLabel, debitXof = amt),
                                JournalLineInput(creditCode, cLabel, creditXof = amt)
                            )
                        )
                        showNewEntry = false
                    }
                ) { Text("Comptabiliser") }
            },
            dismissButton = { TextButton(onClick = { showNewEntry = false }) { Text("Annuler") } }
        )
    }

    if (showNewAccount) {
        var code by remember { mutableStateOf("") }
        var label by remember { mutableStateOf("") }
        var accType by remember { mutableStateOf("CHARGE") }
        AlertDialog(
            onDismissRequest = { showNewAccount = false },
            title = { Text("Nouveau compte SYSCOHADA") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Numéro de compte") }, singleLine = true)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Intitulé") }, singleLine = true)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ACTIF", "PASSIF", "CHARGE", "PRODUIT", "TRESORERIE").forEach { t ->
                            FilterChip(selected = accType == t, onClick = { accType = t }, label = { Text(t) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(enabled = code.trim().length >= 2 && label.trim().length >= 2, onClick = {
                    viewModel.createAccount(code, label, accType)
                    showNewAccount = false
                }) { Text("Ajouter") }
            },
            dismissButton = { TextButton(onClick = { showNewAccount = false }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun StatementRow(label: String, amountXof: Long, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(amountXof.formatXof(), fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}
