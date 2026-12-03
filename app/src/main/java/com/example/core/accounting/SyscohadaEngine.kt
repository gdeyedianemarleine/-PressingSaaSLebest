package com.example.core.accounting

import com.example.core.model.Account
import com.example.core.model.JournalEntry
import com.example.core.model.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

data class JournalLineInput(
    val accountCode: String,
    val accountLabel: String,
    val debitXof: Long = 0L,
    val creditXof: Long = 0L
)

data class TrialBalanceRow(
    val accountCode: String,
    val accountLabel: String,
    val accountType: String,
    val totalDebitXof: Long,
    val totalCreditXof: Long,
    val balanceXof: Long
)

data class FinancialStatements(
    val totalRevenueXof: Long,
    val totalExpensesXof: Long,
    val netIncomeXof: Long,
    val totalAssetsXof: Long,
    val totalLiabilitiesXof: Long,
    val cashTreasuryXof: Long,
    val customerReceivablesXof: Long,
    val supplierPayablesXof: Long
)

data class DepreciationSchedule(
    val assetName: String,
    val grossValueXof: Long,
    val usefulLifeYears: Int,
    val elapsedMonths: Int,
    val annualDepreciationXof: Long,
    val monthlyDepreciationXof: Long,
    val accumulatedDepreciationXof: Long,
    val netBookValueXof: Long
)

data class VatSummary(
    val taxableSalesXof: Long,
    val collectedVatOrdersXof: Long,
    val postedVatLedgerXof: Long,
    val recoverableVatXof: Long,
    val netVatDueXof: Long
)

object SyscohadaEngine {
    data class DefaultAccountDef(val code: String, val label: String, val type: String)

    val defaultAccounts = listOf(
        DefaultAccountDef("241", "Matériel et outillage (Machines pressing)", "ACTIF"),
        DefaultAccountDef("284", "Amortissements du matériel", "ACTIF"),
        DefaultAccountDef("311", "Stocks de consommables & produits", "ACTIF"),
        DefaultAccountDef("401", "Fournisseurs et comptes rattachés", "PASSIF"),
        DefaultAccountDef("411", "Clients", "ACTIF"),
        DefaultAccountDef("4191", "Clients, avances et acomptes reçus", "PASSIF"),
        DefaultAccountDef("443", "TVA facturée / État taxes collectées", "PASSIF"),
        DefaultAccountDef("521", "Banques & Mobile Money (Wave/OM/MTN)", "TRESORERIE"),
        DefaultAccountDef("571", "Caisse espèces agence", "TRESORERIE"),
        DefaultAccountDef("601", "Achats de produits d'entretien", "CHARGE"),
        DefaultAccountDef("605", "Autres achats & maintenance", "CHARGE"),
        DefaultAccountDef("661", "Charges de personnel & primes", "CHARGE"),
        DefaultAccountDef("681", "Dotations aux amortissements", "CHARGE"),
        DefaultAccountDef("706", "Prestations de services pressing", "PRODUIT")
    )

    fun currentPeriodKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Africa/Abidjan")
        return sdf.format(Date(nowMs))
    }

    fun buildBalancedEntryLines(lines: List<JournalLineInput>): Pair<Long, Long> {
        val totalDebit = lines.sumOf { it.debitXof.coerceAtLeast(0L) }
        val totalCredit = lines.sumOf { it.creditXof.coerceAtLeast(0L) }
        require(lines.size >= 2) { "Une écriture SYSCOHADA requiert au moins 2 lignes." }
        require(totalDebit > 0L && totalDebit == totalCredit) {
            "Écriture déséquilibrée : Débit ($totalDebit) != Crédit ($totalCredit)"
        }
        return totalDebit to totalCredit
    }

    fun formatLinesSummary(lines: List<JournalLineInput>): List<String> =
        lines.map { line ->
            if (line.debitXof > 0L) {
                "${line.accountCode}|${line.accountLabel}|D|${line.debitXof}"
            } else {
                "${line.accountCode}|${line.accountLabel}|C|${line.creditXof}"
            }
        }

    fun parseLineSummary(raw: String): JournalLineInput {
        val parts = raw.split("|")
        if (parts.size == 4) {
            val amount = parts[3].toLongOrNull() ?: 0L
            return if (parts[2] == "D") {
                JournalLineInput(parts[0], parts[1], debitXof = amount, creditXof = 0L)
            } else {
                JournalLineInput(parts[0], parts[1], debitXof = 0L, creditXof = amount)
            }
        }
        return JournalLineInput("000", raw, 0L, 0L)
    }

    fun buildSaleRecognitionLines(
        totalXof: Long,
        taxXof: Long,
        paidXof: Long,
        paymentMethodCode: String
    ): List<JournalLineInput> {
        val lines = mutableListOf<JournalLineInput>()
        val netSales = (totalXof - taxXof).coerceAtLeast(0L)
        if (paidXof > 0L) {
            val treasuryCode = if (paymentMethodCode == "ESPECES") "571" else "521"
            val treasuryLabel = if (paymentMethodCode == "ESPECES") "Caisse espèces agence" else "Banques & Mobile Money"
            lines.add(JournalLineInput(treasuryCode, treasuryLabel, debitXof = paidXof.coerceAtMost(totalXof)))
        }
        val balance = (totalXof - paidXof).coerceAtLeast(0L)
        if (balance > 0L) {
            lines.add(JournalLineInput("411", "Clients", debitXof = balance))
        }
        if (netSales > 0L) {
            lines.add(JournalLineInput("706", "Prestations de services pressing", creditXof = netSales))
        }
        if (taxXof > 0L) {
            lines.add(JournalLineInput("443", "TVA facturée / État taxes collectées", creditXof = taxXof))
        }
        return lines
    }

    fun buildCollectionLines(amountXof: Long, methodCode: String): List<JournalLineInput> {
        val treasuryCode = if (methodCode == "ESPECES") "571" else "521"
        val treasuryLabel = if (methodCode == "ESPECES") "Caisse espèces agence" else "Banques & Mobile Money"
        return listOf(
            JournalLineInput(treasuryCode, treasuryLabel, debitXof = amountXof),
            JournalLineInput("411", "Clients", creditXof = amountXof)
        )
    }

    fun buildReversalLines(original: JournalEntry): List<JournalLineInput> {
        return original.linesSummary.map { raw ->
            val parsed = parseLineSummary(raw)
            JournalLineInput(
                accountCode = parsed.accountCode,
                accountLabel = parsed.accountLabel,
                debitXof = parsed.creditXof,
                creditXof = parsed.debitXof
            )
        }
    }

    fun buildExpenseEntryLines(
        expenseAccountCode: String,
        expenseAccountLabel: String,
        amountXof: Long,
        paymentMethodCode: String
    ): List<JournalLineInput> {
        val safeAmount = amountXof.coerceAtLeast(1L)
        val creditCode = when (paymentMethodCode) {
            "ESPECES" -> "571"
            "FOURNISSEUR" -> "401"
            else -> "521"
        }
        val creditLabel = when (creditCode) {
            "571" -> "Caisse espèces agence"
            "401" -> "Fournisseurs et comptes rattachés"
            else -> "Banques & Mobile Money"
        }
        return listOf(
            JournalLineInput(expenseAccountCode, expenseAccountLabel, debitXof = safeAmount),
            JournalLineInput(creditCode, creditLabel, creditXof = safeAmount)
        )
    }

    fun buildDepreciationEntryLines(amountXof: Long, assetLabel: String): List<JournalLineInput> {
        val safeAmount = amountXof.coerceAtLeast(1L)
        return listOf(
            JournalLineInput("681", "Dotations aux amortissements ($assetLabel)".take(100), debitXof = safeAmount),
            JournalLineInput("284", "Amortissements du matériel", creditXof = safeAmount)
        )
    }

    fun computeLinearDepreciation(
        assetName: String,
        assetValueXof: Long,
        usefulLifeYears: Int,
        elapsedMonths: Int
    ): DepreciationSchedule {
        val gross = assetValueXof.coerceAtLeast(0L)
        val years = usefulLifeYears.coerceIn(1, 30)
        val totalMonths = years * 12
        val months = elapsedMonths.coerceIn(0, totalMonths)
        val annual = (gross.toDouble() / years.toDouble()).roundToLong()
        val monthly = (gross.toDouble() / totalMonths.toDouble()).roundToLong()
        val accumulated = ((gross.toDouble() * months.toDouble()) / totalMonths.toDouble())
            .roundToLong()
            .coerceIn(0L, gross)
        val nbv = (gross - accumulated).coerceAtLeast(0L)
        return DepreciationSchedule(
            assetName = assetName,
            grossValueXof = gross,
            usefulLifeYears = years,
            elapsedMonths = months,
            annualDepreciationXof = annual,
            monthlyDepreciationXof = monthly,
            accumulatedDepreciationXof = accumulated,
            netBookValueXof = nbv
        )
    }

    fun computeVatSummary(orders: List<Order>, entries: List<JournalEntry>): VatSummary {
        val validOrders = orders.filter { it.status != "ANNULEE" && it.status != "BROUILLON" }
        val taxableSales = validOrders.sumOf { (it.subtotalXof - it.discountXof).coerceAtLeast(0L) }
        val collectedVatOrders = validOrders.sumOf { it.taxXof.coerceAtLeast(0L) }
        var postedVat = 0L
        var recoverableVat = 0L
        entries.filter { it.status != "BROUILLON" }.forEach { entry ->
            entry.linesSummary.forEach { raw ->
                val line = parseLineSummary(raw)
                if (line.accountCode.startsWith("443")) {
                    postedVat += (line.creditXof - line.debitXof)
                } else if (line.accountCode.startsWith("445")) {
                    recoverableVat += (line.debitXof - line.creditXof)
                }
            }
        }
        val referenceCollected = maxOf(collectedVatOrders, postedVat.coerceAtLeast(0L))
        return VatSummary(
            taxableSalesXof = taxableSales,
            collectedVatOrdersXof = collectedVatOrders,
            postedVatLedgerXof = postedVat,
            recoverableVatXof = recoverableVat.coerceAtLeast(0L),
            netVatDueXof = (referenceCollected - recoverableVat.coerceAtLeast(0L)).coerceAtLeast(0L)
        )
    }

    fun computeTrialBalance(accounts: List<Account>, entries: List<JournalEntry>): List<TrialBalanceRow> {
        val debitMap = mutableMapOf<String, Long>()
        val creditMap = mutableMapOf<String, Long>()
        val labelMap = mutableMapOf<String, String>()
        val typeMap = accounts.associate { it.code to it.accountType }
        accounts.forEach { labelMap[it.code] = it.label }

        entries.filter { it.status != "BROUILLON" }.forEach { entry ->
            entry.linesSummary.forEach { raw ->
                val line = parseLineSummary(raw)
                labelMap.putIfAbsent(line.accountCode, line.accountLabel)
                debitMap[line.accountCode] = (debitMap[line.accountCode] ?: 0L) + line.debitXof
                creditMap[line.accountCode] = (creditMap[line.accountCode] ?: 0L) + line.creditXof
            }
        }

        val allCodes = (accounts.map { it.code } + debitMap.keys + creditMap.keys).distinct().sorted()
        return allCodes.mapNotNull { code ->
            val d = debitMap[code] ?: 0L
            val c = creditMap[code] ?: 0L
            if (d == 0L && c == 0L) return@mapNotNull null
            val type = typeMap[code] ?: inferAccountType(code)
            TrialBalanceRow(
                accountCode = code,
                accountLabel = labelMap[code] ?: "Compte $code",
                accountType = type,
                totalDebitXof = d,
                totalCreditXof = c,
                balanceXof = d - c
            )
        }
    }

    fun computeFinancialStatements(trialBalance: List<TrialBalanceRow>): FinancialStatements {
        var revenue = 0L
        var expenses = 0L
        var assets = 0L
        var liabilities = 0L
        var cash = 0L
        var receivables = 0L
        var payables = 0L

        for (row in trialBalance) {
            when {
                row.accountCode.startsWith("7") -> revenue += (row.totalCreditXof - row.totalDebitXof)
                row.accountCode.startsWith("6") -> expenses += (row.totalDebitXof - row.totalCreditXof)
                row.accountCode.startsWith("5") -> {
                    val bal = row.totalDebitXof - row.totalCreditXof
                    cash += bal
                    assets += bal
                }
                row.accountCode.startsWith("41") -> {
                    val bal = row.totalDebitXof - row.totalCreditXof
                    receivables += bal
                    assets += bal
                }
                row.accountCode.startsWith("40") -> {
                    val bal = row.totalCreditXof - row.totalDebitXof
                    payables += bal
                    liabilities += bal
                }
                row.accountCode.startsWith("2") || row.accountCode.startsWith("3") -> {
                    assets += (row.totalDebitXof - row.totalCreditXof)
                }
                row.accountCode.startsWith("4") -> {
                    liabilities += (row.totalCreditXof - row.totalDebitXof)
                }
            }
        }
        return FinancialStatements(
            totalRevenueXof = revenue,
            totalExpensesXof = expenses,
            netIncomeXof = revenue - expenses,
            totalAssetsXof = assets,
            totalLiabilitiesXof = liabilities,
            cashTreasuryXof = cash,
            customerReceivablesXof = receivables,
            supplierPayablesXof = payables
        )
    }

    private fun inferAccountType(code: String): String = when {
        code.startsWith("7") -> "PRODUIT"
        code.startsWith("6") -> "CHARGE"
        code.startsWith("5") -> "TRESORERIE"
        code.startsWith("40") || code.startsWith("44") || code.startsWith("419") -> "PASSIF"
        else -> "ACTIF"
    }
}
