package com.example.core.network

import android.util.Log
import com.example.core.accounting.JournalLineInput
import com.example.core.accounting.SyscohadaEngine
import com.example.core.model.Account
import com.example.core.model.AiLog
import com.example.core.model.AuditEvent
import com.example.core.model.CashMovement
import com.example.core.model.CashSession
import com.example.core.model.Customer
import com.example.core.model.Delivery
import com.example.core.model.DeliveryStatus
import com.example.core.model.Employee
import com.example.core.model.JournalEntry
import com.example.core.model.Machine
import com.example.core.model.MachineStatus
import com.example.core.model.NotificationRecord
import com.example.core.model.Order
import com.example.core.model.Payment
import com.example.core.model.PaymentStatus
import com.example.core.model.PrintJob
import com.example.core.model.PurchaseOrder
import com.example.core.model.StockItem
import com.example.core.model.StockMovement
import com.example.core.model.Supplier
import com.example.core.model.UserRole
import com.example.core.model.serverTimestampMap
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class OperationsRepository(
    private val firestore: FirebaseFirestore
) {
    private fun <T> observeTenantCollection(
        tenantId: String,
        collection: String,
        uid: String,
        includeAllForSuperAdmin: Boolean = false,
        mapper: (DocumentSnapshot) -> T?
    ): Flow<RepoResource<List<T>>> {
        val path = "tenants/$tenantId/$collection"
        val baseRef = firestore.collection("tenants").document(tenantId).collection(collection)
        val query = if (includeAllForSuperAdmin) baseRef else baseRef.whereArrayContains("memberUids", uid)
        return query
            .snapshots()
            .map<_, RepoResource<List<T>>> { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        mapper(doc)
                    } catch (e: Exception) {
                        Log.e("OperationsRepo", "Mapping error in $path/${doc.id}", e)
                        null
                    }
                }
                RepoResource.Success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                emit(RepoResource.Error(handleFirestoreError(e, OperationType.LIST, path)))
            }
    }

    fun observePayments(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "payments", uid, includeAllForSuperAdmin) { it.toObject(Payment::class.java) }

    fun observeCashSessions(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "cashSessions", uid, includeAllForSuperAdmin) { it.toObject(CashSession::class.java) }

    fun observeCashMovements(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "cashMovements", uid, includeAllForSuperAdmin) { it.toObject(CashMovement::class.java) }

    fun observeAccounts(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "accounts", uid, includeAllForSuperAdmin) { it.toObject(Account::class.java) }

    fun observeJournalEntries(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "journalEntries", uid, includeAllForSuperAdmin) { it.toObject(JournalEntry::class.java) }

    fun observeStockItems(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "stockItems", uid, includeAllForSuperAdmin) { it.toObject(StockItem::class.java) }

    fun observeStockMovements(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "stockMovements", uid, includeAllForSuperAdmin) { it.toObject(StockMovement::class.java) }

    fun observeSuppliers(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "suppliers", uid, includeAllForSuperAdmin) { it.toObject(Supplier::class.java) }

    fun observePurchaseOrders(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "purchaseOrders", uid, includeAllForSuperAdmin) { it.toObject(PurchaseOrder::class.java) }

    fun observeEmployees(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "employees", uid, includeAllForSuperAdmin) { it.toObject(Employee::class.java) }

    fun observeMachines(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "machines", uid, includeAllForSuperAdmin) { it.toObject(Machine::class.java) }

    fun observeDeliveries(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "deliveries", uid, includeAllForSuperAdmin) { it.toObject(Delivery::class.java) }

    fun observePrintJobs(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "printJobs", uid, includeAllForSuperAdmin) { it.toObject(PrintJob::class.java) }

    fun observeNotifications(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "notifications", uid, includeAllForSuperAdmin) { it.toObject(NotificationRecord::class.java) }

    fun observeAiLogs(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "aiLogs", uid, includeAllForSuperAdmin) { it.toObject(AiLog::class.java) }

    fun observeAuditEvents(tenantId: String, uid: String, includeAllForSuperAdmin: Boolean = false) =
        observeTenantCollection(tenantId, "auditEvents", uid, includeAllForSuperAdmin) { it.toObject(AuditEvent::class.java) }

    // --- Payments & Cash Sessions (M10: F177-F198) ---
    suspend fun recordOrderPaymentAtomic(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        order: Order,
        customer: Customer?,
        amountXof: Long,
        method: String,
        providerRef: String,
        activeSession: CashSession?,
        confirmImmediately: Boolean = true
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/payments") {
        require(amountXof > 0L) { "Le montant doit être supérieur à 0 FCFA." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val payId = "pay_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val status = if (confirmImmediately) PaymentStatus.CONFIRME.name else PaymentStatus.EN_ATTENTE.name
        val batch = firestore.batch()

        batch.set(
            tenantRef.collection("payments").document(payId),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "orderId" to order.id,
                "orderNumber" to order.number,
                "customerId" to order.customerId,
                "amountXof" to amountXof,
                "method" to method,
                "providerRef" to providerRef.take(120),
                "status" to status,
                "refund" to false,
                "refundReason" to "",
                "idempotencyKey" to "idk_$payId",
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        if (confirmImmediately) {
            val newPaid = (order.paidXof + amountXof).coerceAtMost(order.totalXof)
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
                        "balanceDueXof" to (customer.balanceDueXof - amountXof).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (method == "ESPECES" && activeSession != null && activeSession.status == "OUVERTE") {
                batch.set(
                    tenantRef.collection("cashMovements").document("cmv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                    serverTimestampMap(
                        "tenantId" to tenantId,
                        "agencyId" to agencyId,
                        "sessionId" to activeSession.id,
                        "direction" to "ENTREE",
                        "amountXof" to amountXof,
                        "reason" to "Encaissement ${order.number}".take(200),
                        "sourceId" to payId,
                        "memberUids" to safeMembers,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    tenantRef.collection("cashSessions").document(activeSession.id),
                    serverTimestampMap(
                        "cashInXof" to (activeSession.cashInXof + amountXof),
                        "expectedXof" to (activeSession.expectedXof + amountXof),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val jeLines = SyscohadaEngine.buildCollectionLines(amountXof, method)
            val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(jeLines)
            val jType = if (method == "ESPECES") "CAISSE" else "BANQUE"
            batch.set(
                tenantRef.collection("journalEntries").document("je_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "journalType" to jType,
                    "reference" to order.number,
                    "description" to "Encaissement $method ${order.number}".take(300),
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

        batch.set(
            tenantRef.collection("auditEvents").document("aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "actorUid" to uid,
                "action" to "PAYMENT_${status}",
                "entityType" to "payment",
                "entityId" to payId,
                "summary" to "Paiement $amountXof FCFA ($method) sur ${order.number}".take(400),
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        payId
    }

    suspend fun refundPaymentAtomic(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        payment: Payment,
        order: Order?,
        reason: String,
        activeSession: CashSession?
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/payments/${payment.id}") {
        require(reason.isNotBlank()) { "Motif de remboursement obligatoire." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("payments").document(payment.id),
            serverTimestampMap(
                "status" to PaymentStatus.REMBOURSE.name,
                "refund" to true,
                "refundReason" to reason.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        if (order != null && order.status != "ANNULEE") {
            val newPaid = (order.paidXof - payment.amountXof).coerceAtLeast(0L)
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
        if (payment.method == "ESPECES" && activeSession != null && activeSession.status == "OUVERTE") {
            batch.set(
                tenantRef.collection("cashMovements").document("cmv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to payment.agencyId,
                    "sessionId" to activeSession.id,
                    "direction" to "SORTIE",
                    "amountXof" to payment.amountXof,
                    "reason" to "Remboursement ${payment.orderNumber} : $reason".take(200),
                    "sourceId" to payment.id,
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                tenantRef.collection("cashSessions").document(activeSession.id),
                serverTimestampMap(
                    "cashOutXof" to (activeSession.cashOutXof + payment.amountXof),
                    "expectedXof" to (activeSession.expectedXof - payment.amountXof),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun openCashSession(
        tenantId: String,
        agencyId: String,
        uid: String,
        cashierName: String,
        memberUids: List<String>,
        openingXof: Long
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/cashSessions") {
        val id = "cs_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val safeMembers = (memberUids + uid).distinct().take(25)
        firestore.collection("tenants").document(tenantId).collection("cashSessions").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "cashierUid" to uid,
                    "cashierName" to cashierName.ifBlank { "Caissier" }.take(120),
                    "openingXof" to openingXof.coerceAtLeast(0L),
                    "cashInXof" to 0L,
                    "cashOutXof" to 0L,
                    "expectedXof" to openingXof.coerceAtLeast(0L),
                    "countedXof" to 0L,
                    "varianceXof" to 0L,
                    "status" to "OUVERTE",
                    "closureNote" to "",
                    "memberUids" to safeMembers,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun recordManualCashMovement(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        session: CashSession,
        direction: String,
        amountXof: Long,
        reason: String
    ): Result<Unit> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/cashMovements") {
        require(amountXof > 0L && reason.isNotBlank()) { "Montant et motif requis." }
        val safeMembers = (memberUids + uid).distinct().take(25)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.set(
            tenantRef.collection("cashMovements").document("cmv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "sessionId" to session.id,
                "direction" to direction,
                "amountXof" to amountXof,
                "reason" to reason.trim().take(200),
                "sourceId" to "",
                "memberUids" to safeMembers,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        val newIn = if (direction == "ENTREE") session.cashInXof + amountXof else session.cashInXof
        val newOut = if (direction == "SORTIE") session.cashOutXof + amountXof else session.cashOutXof
        val newExp = session.openingXof + newIn - newOut
        batch.update(
            tenantRef.collection("cashSessions").document(session.id),
            serverTimestampMap(
                "cashInXof" to newIn,
                "cashOutXof" to newOut,
                "expectedXof" to newExp,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun closeCashSession(
        tenantId: String,
        session: CashSession,
        countedXof: Long,
        closureNote: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/cashSessions/${session.id}") {
        val variance = countedXof - session.expectedXof
        firestore.collection("tenants").document(tenantId).collection("cashSessions").document(session.id)
            .update(
                serverTimestampMap(
                    "countedXof" to countedXof.coerceAtLeast(0L),
                    "varianceXof" to variance,
                    "status" to "CLOTUREE",
                    "closureNote" to closureNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    // --- SYSCOHADA Accounting (M11: F199-F222) ---
    suspend fun createAccount(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        code: String,
        label: String,
        accountType: String
    ): Result<Unit> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/accounts") {
        val cleanCode = code.trim().take(20)
        val id = "acc_${cleanCode.replace(Regex("[^a-zA-Z0-9_-]"), "_")}"
        firestore.collection("tenants").document(tenantId).collection("accounts").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "code" to cleanCode,
                    "label" to label.trim().take(120),
                    "accountType" to accountType,
                    "active" to true,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun postBalancedJournalEntry(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        journalType: String,
        reference: String,
        description: String,
        lines: List<JournalLineInput>,
        reversalOfId: String = ""
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/journalEntries") {
        val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(lines)
        val id = "je_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("journalEntries").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "journalType" to journalType,
                    "reference" to reference.trim().ifBlank { "OD-${System.currentTimeMillis() % 10000}" }.take(60),
                    "description" to description.trim().take(300),
                    "periodKey" to SyscohadaEngine.currentPeriodKey(),
                    "status" to "VALIDE",
                    "totalDebitXof" to td,
                    "totalCreditXof" to tc,
                    "reversalOfId" to reversalOfId,
                    "sourceId" to "",
                    "linesSummary" to SyscohadaEngine.formatLinesSummary(lines),
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun reverseJournalEntry(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        original: JournalEntry
    ): Result<String> = runSafeWrite(OperationType.WRITE, "tenants/$tenantId/journalEntries/${original.id}") {
        val reversedLines = SyscohadaEngine.buildReversalLines(original)
        val (td, tc) = SyscohadaEngine.buildBalancedEntryLines(reversedLines)
        val revId = "je_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("journalEntries").document(original.id),
            serverTimestampMap(
                "status" to "CONTREPASSE",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("journalEntries").document(revId),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to original.agencyId,
                "journalType" to original.journalType,
                "reference" to "EXT-${original.reference}".take(60),
                "description" to "Contrepassation : ${original.description}".take(300),
                "periodKey" to SyscohadaEngine.currentPeriodKey(),
                "status" to "VALIDE",
                "totalDebitXof" to td,
                "totalCreditXof" to tc,
                "reversalOfId" to original.id,
                "sourceId" to original.sourceId,
                "linesSummary" to SyscohadaEngine.formatLinesSummary(reversedLines),
                "memberUids" to (memberUids + uid).distinct().take(25),
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        revId
    }

    // --- Stock & Suppliers (M12: F223-F239) ---
    suspend fun createStockItem(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        name: String,
        unit: String,
        quantity: Double,
        minThreshold: Double,
        unitCostXof: Long,
        expiryDateText: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/stockItems") {
        val id = "stk_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("stockItems").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "name" to name.trim().take(120),
                    "unit" to unit.trim().ifBlank { "Litre" }.take(30),
                    "quantity" to quantity.coerceAtLeast(0.0),
                    "minThreshold" to minThreshold.coerceAtLeast(0.0),
                    "unitCostXof" to unitCostXof.coerceAtLeast(0L),
                    "expiryDateText" to expiryDateText.trim().take(40),
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun recordStockMovement(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        item: StockItem,
        delta: Double,
        reason: String
    ): Result<Unit> = runSafeWrite(OperationType.WRITE, "tenants/$tenantId/stockItems/${item.id}") {
        require(delta != 0.0) { "La variation de quantité ne peut pas être nulle." }
        val newQty = (item.quantity + delta).coerceAtLeast(0.0)
        val tenantRef = firestore.collection("tenants").document(tenantId)
        val batch = firestore.batch()
        batch.update(
            tenantRef.collection("stockItems").document(item.id),
            serverTimestampMap(
                "quantity" to newQty,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            tenantRef.collection("stockMovements").document("smv_${UUID.randomUUID().toString().replace("-", "").take(12)}"),
            serverTimestampMap(
                "tenantId" to tenantId,
                "agencyId" to agencyId,
                "itemId" to item.id,
                "itemName" to item.name.take(120),
                "quantityDelta" to delta,
                "unitCostXof" to item.unitCostXof,
                "reason" to reason.trim().ifBlank { "Mouvement manuel" }.take(200),
                "memberUids" to (memberUids + uid).distinct().take(25),
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun createSupplier(
        tenantId: String,
        uid: String,
        memberUids: List<String>,
        name: String,
        phone: String,
        address: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/suppliers") {
        val id = "sup_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("suppliers").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "name" to name.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "address" to address.trim().take(250),
                    "debtXof" to 0L,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun createPurchaseOrder(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        supplier: Supplier,
        summary: String,
        totalXof: Long
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/purchaseOrders") {
        val id = "po_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("purchaseOrders").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "supplierId" to supplier.id,
                    "supplierName" to supplier.name.take(120),
                    "summary" to summary.trim().take(300),
                    "totalXof" to totalXof.coerceAtLeast(0L),
                    "status" to "COMMANDE",
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun receivePurchaseOrder(tenantId: String, po: PurchaseOrder): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/purchaseOrders/${po.id}") {
            firestore.collection("tenants").document(tenantId).collection("purchaseOrders").document(po.id)
                .update(
                    serverTimestampMap(
                        "status" to "RECU",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    // --- Employees, Machines, Deliveries (M09 & M13) ---
    suspend fun createEmployee(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        name: String,
        phone: String,
        role: UserRole,
        schedule: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/employees") {
        val id = "emp_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("employees").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "name" to name.trim().take(120),
                    "phone" to phone.trim().take(30),
                    "roleId" to role.name,
                    "schedule" to schedule.trim().ifBlank { "Lun-Sam 08:00-18:00" }.take(120),
                    "presentToday" to false,
                    "lastCheckInText" to "",
                    "tasksCompleted" to 0L,
                    "absencesCount" to 0L,
                    "leaveDays" to 0L,
                    "bonusXof" to 0L,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun toggleEmployeePresence(
        tenantId: String,
        employee: Employee,
        present: Boolean,
        timestampText: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/employees/${employee.id}") {
        firestore.collection("tenants").document(tenantId).collection("employees").document(employee.id)
            .update(
                serverTimestampMap(
                    "presentToday" to present,
                    "lastCheckInText" to timestampText.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun createMachine(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        name: String,
        machineType: String,
        nextMaintenanceText: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/machines") {
        val id = "mac_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("machines").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "name" to name.trim().take(100),
                    "machineType" to machineType.trim().take(60),
                    "status" to MachineStatus.DISPONIBLE.name,
                    "nextMaintenanceText" to nextMaintenanceText.trim().take(60),
                    "breakdownNote" to "",
                    "maintenanceCostXof" to 0L,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun updateMachineStatus(
        tenantId: String,
        machine: Machine,
        status: MachineStatus,
        breakdownNote: String,
        additionalCostXof: Long
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/machines/${machine.id}") {
        firestore.collection("tenants").document(tenantId).collection("machines").document(machine.id)
            .update(
                serverTimestampMap(
                    "status" to status.name,
                    "breakdownNote" to breakdownNote.trim().take(300),
                    "maintenanceCostXof" to (machine.maintenanceCostXof + additionalCostXof.coerceAtLeast(0L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun createDelivery(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        order: Order,
        address: String,
        missionType: String,
        driverName: String,
        feeXof: Long
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/deliveries") {
        val id = "del_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("deliveries").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to order.id,
                    "orderNumber" to order.number,
                    "customerName" to order.customerName.take(120),
                    "customerPhone" to order.customerPhone.take(30),
                    "address" to address.trim().ifBlank { "Adresse client à confirmer" }.take(250),
                    "missionType" to missionType,
                    "driverName" to driverName.trim().take(100),
                    "status" to DeliveryStatus.PLANIFIEE.name,
                    "feeXof" to feeXof.coerceAtLeast(0L),
                    "proofNote" to "",
                    "failureReason" to "",
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun updateDeliveryStatus(
        tenantId: String,
        delivery: Delivery,
        status: DeliveryStatus,
        proofNote: String,
        failureReason: String
    ): Result<Unit> = runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/deliveries/${delivery.id}") {
        firestore.collection("tenants").document(tenantId).collection("deliveries").document(delivery.id)
            .update(
                serverTimestampMap(
                    "status" to status.name,
                    "proofNote" to proofNote.trim().take(300),
                    "failureReason" to failureReason.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    // --- Print Jobs, Notifications, AI Logs, Audit Events ---
    suspend fun createPrintJob(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        orderId: String,
        documentType: String,
        protocol: String,
        paperWidthMm: Long,
        copies: Long,
        duplicate: Boolean,
        state: String
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/printJobs") {
        val id = "pj_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("printJobs").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "orderId" to orderId,
                    "documentType" to documentType,
                    "protocol" to protocol,
                    "paperWidthMm" to paperWidthMm,
                    "copies" to copies.coerceIn(1L, 50L),
                    "duplicate" to duplicate,
                    "state" to state,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun createNotificationRecord(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        customerId: String,
        customerName: String,
        channel: String,
        category: String,
        message: String,
        rating: Long = 0L
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/notifications") {
        val id = "not_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("notifications").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "customerId" to customerId,
                    "customerName" to customerName.take(120),
                    "channel" to channel,
                    "category" to category,
                    "message" to message.trim().take(500),
                    "status" to "ENVOYE",
                    "rating" to rating.coerceIn(0L, 5L),
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun logAiInteraction(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        featureCode: String,
        promptSummary: String,
        responseSummary: String,
        humanValidated: Boolean
    ): Result<String> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/aiLogs") {
        val id = "ai_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("aiLogs").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "featureCode" to featureCode.take(40),
                    "promptSummary" to promptSummary.take(400),
                    "responseSummary" to responseSummary.take(2000),
                    "humanValidated" to humanValidated,
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        id
    }

    suspend fun validateAiLog(tenantId: String, logId: String): Result<Unit> =
        runSafeWrite(OperationType.UPDATE, "tenants/$tenantId/aiLogs/$logId") {
            firestore.collection("tenants").document(tenantId).collection("aiLogs").document(logId)
                .update(
                    serverTimestampMap(
                        "humanValidated" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }

    suspend fun recordAuditEvent(
        tenantId: String,
        agencyId: String,
        uid: String,
        memberUids: List<String>,
        action: String,
        entityType: String,
        entityId: String,
        summary: String
    ): Result<Unit> = runSafeWrite(OperationType.CREATE, "tenants/$tenantId/auditEvents") {
        val id = "aud_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        firestore.collection("tenants").document(tenantId).collection("auditEvents").document(id)
            .set(
                serverTimestampMap(
                    "tenantId" to tenantId,
                    "agencyId" to agencyId,
                    "actorUid" to uid,
                    "action" to action.take(80),
                    "entityType" to entityType.take(60),
                    "entityId" to entityId.take(128),
                    "summary" to summary.take(400),
                    "memberUids" to (memberUids + uid).distinct().take(25),
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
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
