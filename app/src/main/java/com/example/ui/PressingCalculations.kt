package com.example.ui

import com.example.core.model.Customer
import com.example.core.model.Garment
import com.example.core.model.Order
import com.example.core.model.OrderStatus
import com.example.core.network.OrderLineDraftInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

data class OrderTotals(
    val subtotalXof: Long,
    val discountXof: Long,
    val taxXof: Long,
    val deliveryFeeXof: Long,
    val totalXof: Long,
    val paidXof: Long,
    val balanceXof: Long,
    val itemCount: Long
)

data class DashboardKpis(
    val todayRevenueXof: Long = 0L,
    val todayCollectedXof: Long = 0L,
    val todayOrdersCount: Int = 0,
    val inTreatmentCount: Int = 0,
    val readyCount: Int = 0,
    val overdueCount: Int = 0,
    val activeGarmentsCount: Int = 0
)

data class WeighingResult(
    val grossKg: Double,
    val tareKg: Double,
    val netKg: Double,
    val pricePerKgXof: Long,
    val amountXof: Long
)

data class InventoryVarianceResult(
    val theoreticalQty: Double,
    val countedQty: Double,
    val deltaQty: Double,
    val unitCostXof: Long,
    val varianceValueXof: Long
)

data class DuplicateCustomerPair(
    val primary: Customer,
    val duplicate: Customer,
    val reason: String
)

object PressingCalculations {

    fun calculateOrderTotals(
        lines: List<OrderLineDraftInput>,
        discountXof: Long,
        taxRatePercent: Double,
        deliveryFeeXof: Long,
        paidXof: Long
    ): OrderTotals {
        val subtotal = lines.sumOf { (it.unitPriceXof.coerceAtLeast(0L) * it.quantity.coerceAtLeast(1L)) + it.supplementsXof.coerceAtLeast(0L) }
        val safeDiscount = discountXof.coerceIn(0L, subtotal)
        val taxableBase = (subtotal - safeDiscount).coerceAtLeast(0L)
        val tax = ((taxableBase * taxRatePercent.coerceIn(0.0, 50.0)) / 100.0).roundToLong()
        val safeDelivery = deliveryFeeXof.coerceAtLeast(0L)
        val total = (taxableBase + tax + safeDelivery).coerceAtLeast(0L)
        val safePaid = paidXof.coerceIn(0L, total)
        val balance = (total - safePaid).coerceAtLeast(0L)
        val count = lines.sumOf { it.quantity.coerceAtLeast(1L) }
        return OrderTotals(
            subtotalXof = subtotal,
            discountXof = safeDiscount,
            taxXof = tax,
            deliveryFeeXof = safeDelivery,
            totalXof = total,
            paidXof = safePaid,
            balanceXof = balance,
            itemCount = count
        )
    }

    fun calculateWeighingAmount(
        grossKg: Double,
        tareKg: Double,
        pricePerKgXof: Long
    ): WeighingResult {
        val safeGross = grossKg.coerceAtLeast(0.0)
        val safeTare = tareKg.coerceIn(0.0, safeGross)
        val netKg = ((safeGross - safeTare) * 100.0).roundToLong() / 100.0
        val safePrice = pricePerKgXof.coerceAtLeast(0L)
        val amount = (netKg * safePrice.toDouble()).roundToLong().coerceAtLeast(0L)
        return WeighingResult(
            grossKg = safeGross,
            tareKg = safeTare,
            netKg = netKg,
            pricePerKgXof = safePrice,
            amountXof = amount
        )
    }

    fun computeInventoryVariance(
        theoreticalQty: Double,
        countedQty: Double,
        unitCostXof: Long
    ): InventoryVarianceResult {
        val safeTheory = theoreticalQty.coerceAtLeast(0.0)
        val safeCounted = countedQty.coerceAtLeast(0.0)
        val delta = safeCounted - safeTheory
        val valXof = (abs(delta) * unitCostXof.coerceAtLeast(0L).toDouble()).roundToLong() *
            if (delta < 0.0) -1L else 1L
        return InventoryVarianceResult(
            theoreticalQty = safeTheory,
            countedQty = safeCounted,
            deltaQty = delta,
            unitCostXof = unitCostXof.coerceAtLeast(0L),
            varianceValueXof = valXof
        )
    }

    fun computeSplitPaymentRemainder(targetXof: Long, parts: List<Long>): Long {
        val sum = parts.sumOf { it.coerceAtLeast(0L) }
        return targetXof.coerceAtLeast(0L) - sum
    }

    fun findDuplicateCustomers(
        customers: List<Customer>,
        nameFilter: String = "",
        phoneFilter: String = ""
    ): List<DuplicateCustomerPair> {
        val active = customers.filter { !it.archived }
        val results = mutableListOf<DuplicateCustomerPair>()
        val seenPairs = mutableSetOf<String>()
        val normalizedPhoneFilter = normalizePhone(phoneFilter)
        val normalizedNameFilter = nameFilter.trim().lowercase(Locale.FRANCE)

        for (i in active.indices) {
            for (j in (i + 1) until active.size) {
                val a = active[i]
                val b = active[j]
                val phoneA = normalizePhone(a.phonePrimary)
                val phoneB = normalizePhone(b.phonePrimary)
                val nameA = a.name.trim().lowercase(Locale.FRANCE)
                val nameB = b.name.trim().lowercase(Locale.FRANCE)

                val reason = when {
                    phoneA.isNotBlank() && phoneA == phoneB -> "Même téléphone ($phoneA)"
                    nameA.isNotBlank() && nameA == nameB -> "Nom identique"
                    else -> null
                } ?: continue

                if (normalizedNameFilter.isNotBlank() &&
                    !nameA.contains(normalizedNameFilter) &&
                    !nameB.contains(normalizedNameFilter)
                ) {
                    continue
                }
                if (normalizedPhoneFilter.isNotBlank() &&
                    !phoneA.contains(normalizedPhoneFilter) &&
                    !phoneB.contains(normalizedPhoneFilter)
                ) {
                    continue
                }
                val key = listOf(a.id, b.id).sorted().joinToString(":")
                if (seenPairs.add(key)) {
                    results += DuplicateCustomerPair(primary = a, duplicate = b, reason = reason)
                }
            }
        }
        return results
    }

    private fun normalizePhone(raw: String): String =
        raw.filter { it.isDigit() }

    fun isSameAbidjanDay(epochMs: Long, referenceMs: Long): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Africa/Abidjan")
        }
        return sdf.format(Date(epochMs)) == sdf.format(Date(referenceMs))
    }

    fun computeDashboardKpis(
        orders: List<Order>,
        garments: List<Garment>,
        nowMs: Long = System.currentTimeMillis()
    ): DashboardKpis {
        if (orders.isEmpty()) return DashboardKpis()
        val nonCancelled = orders.filter { it.status != OrderStatus.ANNULEE.name }
        val todayOrders = nonCancelled.filter { ord ->
            val tsMs = ord.createdAt?.toDate()?.time ?: nowMs
            isSameAbidjanDay(tsMs, nowMs)
        }
        val todayRevenue = todayOrders.sumOf { it.totalXof }
        val todayCollected = todayOrders.sumOf { it.paidXof }
        val inTreatment = nonCancelled.count {
            it.status == OrderStatus.VALIDEE.name || it.status == OrderStatus.EN_TRAITEMENT.name
        }
        val ready = nonCancelled.count {
            it.status == OrderStatus.PRETE.name || it.status == OrderStatus.PARTIELLEMENT_REMISE.name
        }
        val overdue = nonCancelled.count {
            it.status != OrderStatus.REMISE.name &&
                it.promisedAtEpochMs in 1L until nowMs
        }
        val activeGarments = garments.count { it.stage != "REMISE" }
        return DashboardKpis(
            todayRevenueXof = todayRevenue,
            todayCollectedXof = todayCollected,
            todayOrdersCount = todayOrders.size,
            inTreatmentCount = inTreatment,
            readyCount = ready,
            overdueCount = overdue,
            activeGarmentsCount = activeGarments
        )
    }

    fun generateNextOrderNumber(prefix: String, existingOrders: List<Order>): String {
        val cleanPrefix = prefix.trim().ifBlank { "PP-" }
        val maxSeq = existingOrders.mapNotNull { ord ->
            ord.number.removePrefix(cleanPrefix).toIntOrNull()
        }.maxOrNull() ?: 0
        return "$cleanPrefix${(maxSeq + 1).toString().padStart(4, '0')}"
    }
}
