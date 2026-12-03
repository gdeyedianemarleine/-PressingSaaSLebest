package com.example.core.network

import com.example.core.accounting.SyscohadaEngine
import com.example.core.database.PressingLocalDatabase
import com.example.core.model.Agency
import com.example.core.model.CashSession
import com.example.core.model.Customer
import com.example.core.model.Garment
import com.example.core.model.GarmentStage
import com.example.core.model.JournalEntry
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.OrderStatus
import com.example.core.model.Payment
import com.example.core.model.PaymentStatus
import com.example.core.model.StockItem
import com.example.core.model.serverTimestampMap
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class SplitPaymentPart(
    val method: String,
    val amountXof: Long,
    val providerRef: String = "",
    val confirmImmediately: Boolean = true
)

class ExtendedOperationsRepository(
    private val firestore: FirebaseFirestore,
    private val localDb: PressingLocalDatabase
) {
    private val localDao = localDb.localDao()

    // --- Quotes / Devis (E051) ---
    suspend fun createQuoteOrder(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        quoteNumber: String,
        customer: Customer,
        lines: List<OrderLineDraftInput>,
        express: Boolean,
        promisedAtEpochMs: Long,
        discountXof: Long,
        taxXof: Long,
        deliveryFeeXof: Long,
        notes: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/orders") {
        require(lines.isNotEmpty()) { "Ajoutez au moins un article au devis." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val subtotal = lines.sumOf { (it.unitPriceXof * it.quantity) + it.supplementsXof }
        val safeDiscount = discountXof.coerceIn(0L, subtotal)
        val total = (subtotal - safeDiscount + taxXof + deliveryFeeXof).coerceAtLeast(0L)
        val totalPieces = lines.sumOf { it.quantity.coerceAtLeast(1L) }.coerceIn(1L, 10000L)

        val batch = firestore.batch()
        batch.set(
            tenantRef.collection("orders").document(orderId),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "number" to quoteNumber.take(40),
                "customerId" to customer.id,
                "customerName" to customer.name.take(120),
                "customerPhone" to customer.phonePrimary.take(30),
                "status" to OrderStatus.BROUILLON.name,
                "express" to express,
                "promisedAtEpochMs" to promisedAtEpochMs,
                "subtotalXof" to subtotal,
                "discountXof" to safeDiscount,
                "taxXof" to taxXof,
                "deliveryFeeXof" to deliveryFeeXof,
                "totalXof" to total,
                "paidXof" to 0L,
                "balanceXof" to total,
                "itemCount" to totalPieces,
                "notes" to "[DEVIS] ${notes.trim()}".take(500),
                "cancelReason" to "",
                "pickupSignatureNote" to "",
                "idempotencyKey" to "quote_$orderId",
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        lines.forEach { line ->
            val lineId = "lin_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val lineTotal = (line.unitPriceXof * line.quantity) + line.supplementsXof
            batch.set(
                tenantRef.collection("orderLines").document(lineId),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to orderId,
                    "catalogItemId" to line.catalogItemId,
                    "articleName" to line.articleName.take(100),
                    "serviceType" to line.serviceType.take(60),
                    "quantity" to line.quantity.coerceIn(1L, 1000L),
                    "unitPriceXof" to line.unitPriceXof,
                    "supplementsXof" to line.supplementsXof,
                    "lineTotalXof" to lineTotal,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "QUOTE_CREATED",
                "entityType" to "order",
                "entityId" to orderId,
                "summary" to "Devis $quoteNumber créé pour ${customer.name} ($total FCFA)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        orderId
    }

    suspend fun convertQuoteToValidatedOrder(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        quoteOrder: Order,
        quoteLines: List<OrderLine>,
        customer: Customer?
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/orders/${quoteOrder.id}") {
        require(quoteOrder.status == OrderStatus.BROUILLON.name) { "Ce devis est déjà converti ou clos." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()

        batch.update(
            tenantRef.collection("orders").document(quoteOrder.id),
            serverTimestampMap(
                "status" to OrderStatus.VALIDEE.name,
                "notes" to quoteOrder.notes.removePrefix("[DEVIS]").trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        var pieceSeq = 1L
        val totalPieces = quoteLines.sumOf { it.quantity.coerceAtLeast(1L) }.coerceAtLeast(1L)
        quoteLines.forEach { line ->
            for (q in 1..line.quantity.toInt().coerceAtLeast(1)) {
                val garmentId = "gar_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                val code = "${quoteOrder.number}-P${pieceSeq.toString().padStart(2, '0')}"
                batch.set(
                    tenantRef.collection("garments").document(garmentId),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to quoteOrder.agencyId,
                        "orderId" to quoteOrder.id,
                        "orderNumber" to quoteOrder.number,
                        "lineId" to line.id,
                        "code" to code,
                        "pieceRank" to pieceSeq,
                        "pieceTotal" to totalPieces,
                        "articleName" to line.articleName.take(100),
                        "serviceType" to line.serviceType.take(60),
                        "color" to "",
                        "brand" to "",
                        "size" to "",
                        "material" to "",
                        "initialState" to "Bon état",
                        "accessories" to "",
                        "stainsNote" to "",
                        "tearsNote" to "",
                        "specialInstructions" to "",
                        "stage" to GarmentStage.RECUE.name,
                        "assignedOperatorUid" to "",
                        "assignedOperatorName" to "",
                        "batchId" to "",
                        "rackLocation" to "",
                        "beforePhotoUri" to "",
                        "afterPhotoUri" to "",
                        "damagedBlocked" to false,
                        "express" to quoteOrder.express,
                        "qualityPassed" to false,
                        "reworkReason" to "",
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                pieceSeq++
            }
        }

        if (quoteOrder.totalXof > 0L) {
            val jeLines = SyscohadaEngine.buildSaleRecognitionLines(
                totalXof = quoteOrder.totalXof,
                taxXof = quoteOrder.taxXof,
                paidXof = quoteOrder.paidXof,
                paymentMethodCode = "ESPECES"
            )
            val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(jeLines)
            batch.set(
                tenantRef.collection("journalEntries").document("je_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to quoteOrder.agencyId,
                    "journalType" to "VENTES",
                    "reference" to quoteOrder.number,
                    "description" to "Conversion devis ${quoteOrder.number}".take(300),
                    "periodKey" to SyscohadaEngine.currentPeriodKey(),
                    "status" to "VALIDE",
                    "totalDebitXof" to td,
                    "totalCreditXof" to tc,
                    "reversalOfId" to "",
                    "sourceId" to quoteOrder.id,
                    "linesSummary" to SyscohadaEngine.formatLinesSummary(jeLines),
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        if (customer != null && quoteOrder.balanceXof > 0L) {
            batch.update(
                tenantRef.collection("customers").document(customer.id),
                serverTimestampMap(
                    "balanceDueXof" to (customer.balanceDueXof + quoteOrder.balanceXof),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to quoteOrder.agencyId,
                "actorUid" to uid,
                "action" to "QUOTE_CONVERTED",
                "entityType" to "order",
                "entityId" to quoteOrder.id,
                "summary" to "Devis ${quoteOrder.number} converti en commande validée".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Controlled Order Edit (E066) ---
    suspend fun updateOrderControlled(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        order: Order,
        express: Boolean,
        promisedAtEpochMs: Long,
        discountXof: Long,
        deliveryFeeXof: Long,
        notes: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/orders/${order.id}") {
        require(order.status != OrderStatus.ANNULEE.name && order.status != OrderStatus.REMISE.name) {
            "Commande clôturée ou annulée non modifiable."
        }
        val safeDiscount = discountXof.coerceIn(0L, order.subtotalXof)
        val safeDelivery = deliveryFeeXof.coerceAtLeast(0L)
        val newTotal = (order.subtotalXof - safeDiscount + order.taxXof + safeDelivery).coerceAtLeast(0L)
        val safePaid = order.paidXof.coerceIn(0L, newTotal)
        val newBalance = (newTotal - safePaid).coerceAtLeast(0L)
        val safeMembers = (memberUids + uid).distinct().take(25)

        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("orders").document(order.id),
            serverTimestampMap(
                "express" to express,
                "promisedAtEpochMs" to promisedAtEpochMs,
                "discountXof" to safeDiscount,
                "deliveryFeeXof" to safeDelivery,
                "totalXof" to newTotal,
                "paidXof" to safePaid,
                "balanceXof" to newBalance,
                "notes" to notes.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to order.agencyId,
                "actorUid" to uid,
                "action" to "ORDER_CONTROLLED_EDIT",
                "entityType" to "order",
                "entityId" to order.id,
                "summary" to "Modification contrôlée ${order.number} (total $newTotal FCFA, remise $safeDiscount FCFA)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Agency Management (E018, E019) ---
    suspend fun updateAgencyDetails(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        agency: Agency,
        name: String,
        address: String,
        phone: String,
        openingHours: String,
        active: Boolean
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/agencies/${agency.id}") {
        require(name.trim().isNotBlank()) { "Le nom de l'agence est obligatoire." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("agencies").document(agency.id),
            serverTimestampMap(
                "name" to name.trim().take(120),
                "address" to address.trim().take(250),
                "phone" to phone.trim().take(40),
                "openingHours" to openingHours.trim().take(120),
                "active" to active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agency.id,
                "actorUid" to uid,
                "action" to "AGENCY_UPDATED",
                "entityType" to "agency",
                "entityId" to agency.id,
                "summary" to "Agence ${name.trim()} mise à jour (active=$active)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Inter-agency Garment Transfer (E021) ---
    suspend fun transferGarmentInterAgency(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        garment: Garment,
        targetAgencyName: String,
        transferReason: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/garments/${garment.id}") {
        require(targetAgencyName.isNotBlank()) { "Agence destinataire requise." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val tag = "[TRANSFERT -> $targetAgencyName] ${transferReason.trim()}".take(300)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("garments").document(garment.id),
            serverTimestampMap(
                "specialInstructions" to tag,
                "rackLocation" to "TRANSIT-${targetAgencyName.take(12)}".take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to garment.agencyId,
                "actorUid" to uid,
                "action" to "INTER_AGENCY_TRANSFER",
                "entityType" to "garment",
                "entityId" to garment.id,
                "summary" to "Pièce ${garment.code} transférée vers $targetAgencyName ($transferReason)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Split Payment & Mobile Money Verification (E105, E106) ---
    suspend fun recordSplitPaymentAtomic(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        order: Order,
        customer: Customer?,
        parts: List<SplitPaymentPart>,
        activeSession: CashSession?
    ): Result<Unit> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/payments") {
        val validParts = parts.filter { it.amountXof > 0L }
        require(validParts.isNotEmpty()) { "Saisissez au moins un montant de paiement." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()

        var confirmedSum = 0L
        var cashSum = 0L
        validParts.forEach { part ->
            val payId = "pay_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val status = if (part.confirmImmediately) PaymentStatus.CONFIRME.name else PaymentStatus.EN_ATTENTE.name
            batch.set(
                tenantRef.collection("payments").document(payId),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to order.id,
                    "orderNumber" to order.number,
                    "customerId" to order.customerId,
                    "amountXof" to part.amountXof,
                    "method" to part.method,
                    "providerRef" to part.providerRef.take(120),
                    "status" to status,
                    "refund" to false,
                    "refundReason" to "",
                    "idempotencyKey" to "split_$payId",
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (part.confirmImmediately) {
                confirmedSum += part.amountXof
                if (part.method == "ESPECES") cashSum += part.amountXof
                val jeLines = SyscohadaEngine.buildCollectionLines(part.amountXof, part.method)
                val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(jeLines)
                batch.set(
                    tenantRef.collection("journalEntries").document("je_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to agencyId,
                        "journalType" to if (part.method == "ESPECES") "CAISSE" else "BANQUE",
                        "reference" to order.number,
                        "description" to "Paiement mixte ${part.method} ${order.number}".take(300),
                        "periodKey" to SyscohadaEngine.currentPeriodKey(),
                        "status" to "VALIDE",
                        "totalDebitXof" to td,
                        "totalCreditXof" to tc,
                        "reversalOfId" to "",
                        "sourceId" to payId,
                        "linesSummary" to SyscohadaEngine.formatLinesSummary(jeLines),
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        if (confirmedSum > 0L) {
            val newPaid = (order.paidXof + confirmedSum).coerceAtMost(order.totalXof)
            val newBalance = (order.totalXof - newPaid).coerceAtLeast(0L)
            batch.update(
                tenantRef.collection("orders").document(order.id),
                serverTimestampMap(
                    "paidXof" to newPaid,
                    "balanceXof" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (customer != null) {
                batch.update(
                    tenantRef.collection("customers").document(customer.id),
                    serverTimestampMap(
                        "balanceDueXof" to (customer.balanceDueXof - confirmedSum).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (cashSum > 0L && activeSession != null && activeSession.status == "OUVERTE") {
                batch.set(
                    tenantRef.collection("cashMovements").document("cmv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to agencyId,
                        "sessionId" to activeSession.id,
                        "direction" to "ENTREE",
                        "amountXof" to cashSum,
                        "reason" to "Part espèces paiement mixte ${order.number}".take(200),
                        "sourceId" to order.id,
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    tenantRef.collection("cashSessions").document(activeSession.id),
                    serverTimestampMap(
                        "cashInXof" to (activeSession.cashInXof + cashSum),
                        "expectedXof" to (activeSession.expectedXof + cashSum),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "SPLIT_PAYMENT_RECORDED",
                "entityType" to "order",
                "entityId" to order.id,
                "summary" to "Paiement mixte ${order.number} : ${validParts.joinToString { "${it.method}=${it.amountXof}" }}".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun confirmPendingMobileMoneyPayment(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        payment: Payment,
        order: Order?,
        customer: Customer?,
        verifiedRef: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/payments/${payment.id}") {
        require(payment.status == PaymentStatus.EN_ATTENTE.name || payment.status == PaymentStatus.INITIE.name) {
            "Ce paiement n'est plus en attente de confirmation."
        }
        require(verifiedRef.trim().length >= 3) { "Référence opérateur requise pour confirmer." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()

        batch.update(
            tenantRef.collection("payments").document(payment.id),
            serverTimestampMap(
                "status" to PaymentStatus.CONFIRME.name,
                "providerRef" to verifiedRef.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        if (order != null && order.status != OrderStatus.ANNULEE.name) {
            val newPaid = (order.paidXof + payment.amountXof).coerceAtMost(order.totalXof)
            val newBalance = (order.totalXof - newPaid).coerceAtLeast(0L)
            batch.update(
                tenantRef.collection("orders").document(order.id),
                serverTimestampMap(
                    "paidXof" to newPaid,
                    "balanceXof" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        if (customer != null) {
            batch.update(
                tenantRef.collection("customers").document(customer.id),
                serverTimestampMap(
                    "balanceDueXof" to (customer.balanceDueXof - payment.amountXof).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }

        val jeLines = SyscohadaEngine.buildCollectionLines(payment.amountXof, payment.method)
        val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(jeLines)
        batch.set(
            tenantRef.collection("journalEntries").document("je_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to payment.agencyId,
                "journalType" to "BANQUE",
                "reference" to payment.orderNumber.ifBlank { verifiedRef.take(30) },
                "description" to "Confirmation Mobile Money ${payment.method} (${verifiedRef.trim()})".take(300),
                "periodKey" to SyscohadaEngine.currentPeriodKey(),
                "status" to "VALIDE",
                "totalDebitXof" to td,
                "totalCreditXof" to tc,
                "reversalOfId" to "",
                "sourceId" to payment.id,
                "linesSummary" to SyscohadaEngine.formatLinesSummary(jeLines),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to payment.agencyId,
                "actorUid" to uid,
                "action" to "MOMO_PAYMENT_CONFIRMED",
                "entityType" to "payment",
                "entityId" to payment.id,
                "summary" to "Mobile Money ${payment.method} confirmé (${payment.amountXof} FCFA, ref=$verifiedRef)".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun failPendingMobileMoneyPayment(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        payment: Payment,
        reason: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/payments/${payment.id}") {
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("payments").document(payment.id),
            serverTimestampMap(
                "status" to PaymentStatus.ECHOUE.name,
                "providerRef" to reason.trim().ifBlank { payment.providerRef }.take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to payment.agencyId,
                "actorUid" to uid,
                "action" to "MOMO_PAYMENT_FAILED",
                "entityType" to "payment",
                "entityId" to payment.id,
                "summary" to "Mobile Money ${payment.method} marqué échoué (${payment.amountXof} FCFA): $reason".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Close Accounting Period (E123) ---
    suspend fun closeAccountingPeriodEntries(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        periodKey: String,
        entries: List<JournalEntry>
    ): Result<Int> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/journalEntries") {
        val toClose = entries.filter { it.periodKey == periodKey && it.status == "VALIDE" }
        require(toClose.isNotEmpty()) { "Aucune écriture VALIDE à clôturer pour $periodKey." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        toClose.chunked(200).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { entry ->
                batch.update(
                    tenantRef.collection("journalEntries").document(entry.id),
                    serverTimestampMap(
                        "status" to "CLOTURE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
        tenantRef.collection("auditEvents")
            .document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}")
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "actorUid" to uid,
                    "action" to "ACCOUNTING_PERIOD_CLOSED",
                    "entityType" to "journalEntry",
                    "entityId" to periodKey,
                    "summary" to "Période comptable $periodKey clôturée (${toClose.size} écritures)".take(400),
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        toClose.size
    }

    // --- Physical Inventory Count & Variance Adjustment (E128) ---
    suspend fun adjustStockCount(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        item: StockItem,
        countedQty: Double,
        note: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/stockItems/${item.id}") {
        val safeCounted = countedQty.coerceAtLeast(0.0)
        val delta = safeCounted - item.quantity
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()

        batch.update(
            tenantRef.collection("stockItems").document(item.id),
            serverTimestampMap(
                "quantity" to safeCounted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (delta != 0.0) {
            batch.set(
                tenantRef.collection("stockMovements").document("smv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "itemId" to item.id,
                    "itemName" to item.name.take(120),
                    "quantityDelta" to delta,
                    "unitCostXof" to item.unitCostXof,
                    "reason" to "Inventaire physique : ${note.ifBlank { "régularisation" }}".take(200),
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "STOCK_INVENTORY_ADJUSTED",
                "entityType" to "stockItem",
                "entityId" to item.id,
                "summary" to "Inventaire ${item.name} : ${item.quantity} -> $safeCounted ${item.unit}".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    // --- Notifications, Print Queue, User Profile & Local Sync ---
    suspend fun updateNotificationStatus(
        tenantId: String,
        notifId: String,
        status: String,
        rating: Long
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/notifications/$notifId") {
        firestore.collection("tenants").document(tenantId).collection("notifications").document(notifId)
            .update(
                serverTimestampMap(
                    "status" to status,
                    "rating" to rating.coerceIn(0L, 5L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun updatePrintJobState(
        tenantId: String,
        jobId: String,
        state: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/printJobs/$jobId") {
        firestore.collection("tenants").document(tenantId).collection("printJobs").document(jobId)
            .update(
                serverTimestampMap(
                    "state" to state,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun updateUserProfileDetails(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "users/$uid") {
        require(displayName.trim().isNotBlank()) { "Le nom affiché est obligatoire." }
        firestore.collection("users").document(uid)
            .update(
                serverTimestampMap(
                    "displayName" to displayName.trim().take(100),
                    "email" to email.trim().take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun markSyncOperationState(operationId: String, state: String, error: String = "") {
        localDao.updateSyncOperationState(operationId, state, error)
    }

    suspend fun deleteSyncOperation(operationId: String) {
        localDao.deleteSyncOperation(operationId)
    }

    suspend fun saveLocalPhoto(
        tenantId: String,
        orderId: String,
        garmentCode: String,
        localUri: String,
        phase: String,
        annotationNote: String
    ): String {
        val photoId = "pho_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        localDao.upsertLocalPhoto(
            com.example.core.database.LocalPhotoEntity(
                id = photoId,
                tenantId = tenantId,
                orderId = orderId,
                garmentCode = garmentCode,
                localUri = localUri,
                phase = phase,
                annotationNote = annotationNote.trim().take(300),
                uploadState = "QUEUED",
                createdAtMs = System.currentTimeMillis()
            )
        )
        return photoId
    }

    suspend fun markLocalPhotoSynced(photoId: String) {
        localDao.updateLocalPhotoState(photoId, "SYNCED")
    }

    private suspend fun <T> runSafeWrite(
        opType: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, opType, path)
            Result.failure(Exception(e.localizedMessage ?: formatted))
        }
    }
}
