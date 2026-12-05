package com.example.ui

import androidx.lifecycle.viewModelScope
import com.example.core.accounting.JournalLineInput
import com.example.core.model.Agency
import com.example.core.model.AppPermission
import com.example.core.model.CashSession
import com.example.core.model.CatalogItem
import com.example.core.model.Customer
import com.example.core.model.Delivery
import com.example.core.model.DeliveryStatus
import com.example.core.model.Employee
import com.example.core.model.Garment
import com.example.core.model.GarmentStage
import com.example.core.model.JournalEntry
import com.example.core.model.Machine
import com.example.core.model.MachineStatus
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.OrderStatus
import com.example.core.model.Payment
import com.example.core.model.PurchaseOrder
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.SaasSubscriptionPlan
import com.example.core.model.StockItem
import com.example.core.model.Supplier
import com.example.core.model.UserRole
import com.example.core.network.OrderLineDraftInput
import com.example.core.network.SplitPaymentPart
import com.example.core.security.RbacGuard
import kotlinx.coroutines.launch

fun PressingViewModel.createTenantOnboarding(
    companyName: String,
    agencyName: String,
    address: String,
    phone: String,
    taxRatePercent: Double,
    receiptPrefix: String,
    defaultDelayHours: Long,
    confirmCatalogImmediately: Boolean
) = launchWrite("Pressing configuré avec succès") {
    pressingRepo.createTenantWithDefaults(
        uid = uid,
        ownerName = userDisplayName,
        ownerEmail = userEmail,
        companyName = companyName,
        agencyName = agencyName,
        address = address,
        phone = phone,
        taxRatePercent = taxRatePercent,
        receiptPrefix = receiptPrefix,
        defaultDelayHours = defaultDelayHours,
        confirmCatalogImmediately = confirmCatalogImmediately
    )
}

fun PressingViewModel.setDarkModePref(pref: String) = launchWrite {
    pressingRepo.updateUserPreferences(uid = uid, darkModePref = pref)
}

fun PressingViewModel.setBiometricLockPref(enabled: Boolean) = launchWrite(
    if (enabled) "Verrouillage local activé" else "Verrouillage local désactivé"
) {
    pressingRepo.updateUserPreferences(uid = uid, biometricLockEnabled = enabled)
}

fun PressingViewModel.switchActiveAgency(agencyId: String) = launchWrite("Agence active changée") {
    pressingRepo.updateUserPreferences(uid = uid, activeAgencyId = agencyId)
}

fun PressingViewModel.updateUserProfileDetails(displayName: String, email: String) =
    launchWrite("Profil utilisateur mis à jour") {
        extRepo.updateUserProfileDetails(uid = uid, displayName = displayName, email = email)
    }

fun PressingViewModel.confirmAllCatalog() =
    launchProtectedWrite(AppPermission.CONFIRM_CATALOG, "Tarifs du catalogue confirmés et activés") { st ->
        pressingRepo.confirmAllCatalogItems(st.activeTenantId, st.core.catalogItems)
    }

fun PressingViewModel.saveCustomer(
    existingId: String?,
    name: String,
    phonePrimary: String,
    phoneSecondary: String,
    address: String,
    quarter: String,
    email: String,
    customerType: String,
    preferences: String,
    consentSms: Boolean,
    consentWhatsapp: Boolean,
    archived: Boolean = false
) = launchProtectedWrite(
    AppPermission.MANAGE_CUSTOMERS,
    if (existingId == null) "Client enregistré" else "Fiche client mise à jour"
) { st ->
    pressingRepo.upsertCustomer(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        existingId = existingId,
        name = name,
        phonePrimary = phonePrimary,
        phoneSecondary = phoneSecondary,
        address = address,
        quarter = quarter,
        email = email,
        customerType = customerType,
        preferences = preferences,
        consentSms = consentSms,
        consentWhatsapp = consentWhatsapp,
        archived = archived
    )
}

fun PressingViewModel.mergeCustomers(primary: Customer, duplicate: Customer) =
    launchProtectedWrite(AppPermission.MERGE_CUSTOMERS, "Doublon fusionné vers ${primary.name}") { st ->
        pressingRepo.mergeCustomers(st.activeTenantId, uid, primary, duplicate)
    }

fun PressingViewModel.saveCatalogItem(
    existing: CatalogItem?,
    name: String,
    category: String,
    pricingMode: String,
    washPriceXof: Long,
    ironPriceXof: Long,
    dryCleanPriceXof: Long,
    expressExtraXof: Long,
    stainExtraXof: Long,
    proPriceXof: Long,
    active: Boolean,
    imageKey: String = existing?.imageKey.orEmpty(),
    customPhotoUri: String = existing?.customPhotoUri.orEmpty(),
    onSaved: (String) -> Unit = {}
) {
    if (!requirePermission(AppPermission.MANAGE_CATALOG)) return
    viewModelScope.launch {
        _busy.value = true
        val st = uiState.value
        val result = pressingRepo.upsertCatalogItem(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            existing = existing,
            name = name,
            category = category,
            pricingMode = pricingMode,
            washPriceXof = washPriceXof,
            ironPriceXof = ironPriceXof,
            dryCleanPriceXof = dryCleanPriceXof,
            expressExtraXof = expressExtraXof,
            stainExtraXof = stainExtraXof,
            proPriceXof = proPriceXof,
            active = active,
            imageKey = imageKey,
            customPhotoUri = customPhotoUri
        )
        _busy.value = false
        result.onSuccess { savedId ->
            _feedbackMessage.value = "Vêtement « ${name.trim()} » enregistré"
            onSaved(savedId)
        }.onFailure { err ->
            _feedbackMessage.value = err.localizedMessage ?: "Erreur lors de l'enregistrement du vêtement"
        }
    }
}

fun PressingViewModel.submitNewOrder(
    customer: Customer,
    lines: List<OrderLineDraftInput>,
    express: Boolean,
    discountXof: Long,
    deliveryFeeXof: Long,
    paidXof: Long,
    paymentMethod: String,
    paymentRef: String,
    notes: String,
    idempotencyKey: String,
    onCreated: (String) -> Unit
) {
    if (!requirePermission(AppPermission.CREATE_ORDER)) return
    val subtotalCheck = lines.sumOf { it.quantity * it.unitPriceXof + it.supplementsXof }
    if (!requireDiscountWithinLimit(subtotalCheck, discountXof)) return
    viewModelScope.launch {
        _busy.value = true
        val st = uiState.value
        val prefix = st.core.tenant?.receiptPrefix ?: "PP-"
        val number = PressingCalculations.generateNextOrderNumber(prefix, st.workflow.orders)
        val taxPct = st.core.tenant?.taxRatePercent ?: 0.0
        val totals = PressingCalculations.calculateOrderTotals(lines, discountXof, taxPct, deliveryFeeXof, paidXof)
        val delayHours = if (express) 12L else (st.core.tenant?.defaultDelayHours ?: 48L)
        val promisedMs = System.currentTimeMillis() + delayHours * 3_600_000L
        val session = st.openCashSession

        val res = pressingRepo.createValidatedOrderAtomic(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            orderNumber = number,
            customer = customer,
            lines = lines,
            express = express,
            promisedAtEpochMs = promisedMs,
            discountXof = totals.discountXof,
            taxXof = totals.taxXof,
            deliveryFeeXof = totals.deliveryFeeXof,
            paidXof = totals.paidXof,
            paymentMethod = paymentMethod,
            paymentRef = paymentRef,
            notes = notes,
            activeCashSessionId = session?.id,
            currentCashInXof = session?.cashInXof ?: 0L,
            currentExpectedCashXof = session?.expectedXof ?: 0L,
            idempotencyKey = idempotencyKey
        )
        _busy.value = false
        res.onSuccess { orderId ->
            _feedbackMessage.value = "Commande $number validée (${totals.totalXof} FCFA)"
            onCreated(orderId)
        }.onFailure { err ->
            _feedbackMessage.value = err.localizedMessage ?: "Échec création commande"
        }
    }
}

fun PressingViewModel.createQuoteOrder(
    customer: Customer,
    lines: List<OrderLineDraftInput>,
    express: Boolean,
    discountXof: Long,
    deliveryFeeXof: Long,
    notes: String,
    onCreated: (String) -> Unit = {}
) {
    if (!requirePermission(AppPermission.CREATE_ORDER)) return
    val subtotalCheck = lines.sumOf { it.quantity * it.unitPriceXof + it.supplementsXof }
    if (!requireDiscountWithinLimit(subtotalCheck, discountXof)) return
    viewModelScope.launch {
        _busy.value = true
        val st = uiState.value
        val quoteNum = PressingCalculations.generateNextOrderNumber("DV-", st.workflow.orders)
        val taxPct = st.core.tenant?.taxRatePercent ?: 0.0
        val totals = PressingCalculations.calculateOrderTotals(lines, discountXof, taxPct, deliveryFeeXof, 0L)
        val delayHours = if (express) 12L else (st.core.tenant?.defaultDelayHours ?: 48L)
        val promisedMs = System.currentTimeMillis() + delayHours * 3_600_000L
        val res = extRepo.createQuoteOrder(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            quoteNumber = quoteNum,
            customer = customer,
            lines = lines,
            express = express,
            promisedAtEpochMs = promisedMs,
            discountXof = totals.discountXof,
            taxXof = totals.taxXof,
            deliveryFeeXof = totals.deliveryFeeXof,
            notes = notes
        )
        _busy.value = false
        res.onSuccess { id ->
            _feedbackMessage.value = "Devis $quoteNum enregistré (${totals.totalXof} FCFA)"
            onCreated(id)
        }.onFailure { err ->
            _feedbackMessage.value = err.localizedMessage ?: "Erreur création devis"
        }
    }
}

fun PressingViewModel.convertQuoteToOrder(quoteOrder: Order, lines: List<OrderLine>) =
    launchProtectedWrite(AppPermission.CREATE_ORDER, "Devis ${quoteOrder.number} converti en commande") { st ->
        val customer = st.core.customers.firstOrNull { it.id == quoteOrder.customerId }
        extRepo.convertQuoteToValidatedOrder(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            quoteOrder = quoteOrder,
            quoteLines = lines,
            customer = customer
        )
    }

fun PressingViewModel.updateOrderControlled(
    order: Order,
    express: Boolean,
    promisedAtEpochMs: Long,
    discountXof: Long,
    deliveryFeeXof: Long,
    notes: String
) {
    if (!requirePermission(AppPermission.CREATE_ORDER)) return
    if (!requireDiscountWithinLimit(order.subtotalXof.coerceAtLeast(order.totalXof), discountXof)) return
    launchWrite("Commande ${order.number} mise à jour") { st ->
        extRepo.updateOrderControlled(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            order = order,
            express = express,
            promisedAtEpochMs = promisedAtEpochMs,
            discountXof = discountXof,
            deliveryFeeXof = deliveryFeeXof,
            notes = notes
        )
    }
}

fun PressingViewModel.saveOrderDraftOffline(
    customer: Customer,
    lines: List<OrderLineDraftInput>,
    express: Boolean,
    discountXof: Long,
    deliveryFeeXof: Long,
    paidXof: Long,
    notes: String
) {
    if (!requirePermission(AppPermission.CREATE_ORDER)) return
    viewModelScope.launch {
        val st = uiState.value
        pressingRepo.saveOrderDraftLocally(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            customerId = customer.id,
            customerName = customer.name,
            customerPhone = customer.phonePrimary,
            lines = lines,
            express = express,
            discountXof = discountXof,
            deliveryFeeXof = deliveryFeeXof,
            paidXof = paidXof,
            notes = notes
        )
        _feedbackMessage.value = "Brouillon enregistré hors connexion"
    }
}

fun PressingViewModel.advanceGarment(
    garment: Garment,
    newStage: GarmentStage,
    rackLocation: String? = null,
    batchId: String? = null,
    afterPhotoUri: String? = null,
    qualityPassed: Boolean? = null,
    damagedBlocked: Boolean? = null,
    reworkReason: String? = null
) {
    val requiredPerm = if (qualityPassed != null) {
        AppPermission.QUALITY_CONTROL
    } else if (newStage == GarmentStage.REMISE) {
        AppPermission.DELIVER_ORDER
    } else {
        AppPermission.WORKSHOP_TRANSITION
    }
    launchProtectedWrite(requiredPerm, "Pièce ${garment.code} -> ${newStage.labelFr}") { st ->
        val order = st.workflow.orders.firstOrNull { it.id == garment.orderId }
        val orderGarments = st.workflow.garments.filter { it.orderId == garment.orderId }
        pressingRepo.advanceGarmentStage(
            tenantId = st.activeTenantId,
            uid = uid,
            operatorName = st.profile?.displayName ?: userDisplayName,
            garment = garment,
            newStage = newStage,
            orderGarments = orderGarments,
            order = order,
            rackLocation = rackLocation,
            batchId = batchId,
            afterPhotoUri = afterPhotoUri,
            qualityPassed = qualityPassed,
            damagedBlocked = damagedBlocked,
            reworkReason = reworkReason
        )
    }
}

fun PressingViewModel.transferGarmentInterAgency(
    garment: Garment,
    targetAgencyName: String,
    reason: String
) = launchProtectedWrite(AppPermission.WORKSHOP_TRANSITION, "Transfert vers $targetAgencyName enregistré") { st ->
    extRepo.transferGarmentInterAgency(
        tenantId = st.activeTenantId,
        uid = uid,
        memberUids = st.memberUids,
        garment = garment,
        targetAgencyName = targetAgencyName,
        transferReason = reason
    )
}

fun PressingViewModel.updateOrderStatus(
    order: Order,
    newStatus: OrderStatus,
    signatureNote: String = "",
    cancelReason: String = ""
) {
    val requiredPerm = when (newStatus) {
        OrderStatus.ANNULEE -> AppPermission.CANCEL_ORDER
        OrderStatus.REMISE, OrderStatus.PARTIELLEMENT_REMISE -> AppPermission.DELIVER_ORDER
        else -> AppPermission.CREATE_ORDER
    }
    launchProtectedWrite(requiredPerm, "Commande ${order.number} -> ${newStatus.labelFr}") { st ->
        pressingRepo.updateOrderStatusAndPickup(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            order = order,
            newStatus = newStatus,
            pickupSignatureNote = signatureNote,
            cancelReason = cancelReason
        )
    }
}

fun PressingViewModel.collectPayment(
    order: Order,
    amountXof: Long,
    method: String,
    providerRef: String,
    confirmImmediately: Boolean = true
) = launchProtectedWrite(
    AppPermission.COLLECT_PAYMENT,
    if (confirmImmediately) "Paiement de $amountXof FCFA confirmé"
    else "Demande Mobile Money de $amountXof FCFA en attente"
) { st ->
    val customer = st.core.customers.firstOrNull { it.id == order.customerId }
    opsRepo.recordOrderPaymentAtomic(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        order = order,
        customer = customer,
        amountXof = amountXof,
        method = method,
        providerRef = providerRef,
        activeSession = st.openCashSession,
        confirmImmediately = confirmImmediately
    )
}

fun PressingViewModel.recordSplitPayment(order: Order, parts: List<SplitPaymentPart>) =
    launchProtectedWrite(AppPermission.COLLECT_PAYMENT, "Paiement mixte enregistré") { st ->
        val customer = st.core.customers.firstOrNull { it.id == order.customerId }
        extRepo.recordSplitPaymentAtomic(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            order = order,
            customer = customer,
            parts = parts,
            activeSession = st.openCashSession
        )
    }

fun PressingViewModel.confirmMobileMoneyPayment(payment: Payment, verifiedRef: String) =
    launchProtectedWrite(AppPermission.COLLECT_PAYMENT, "Paiement Mobile Money confirmé") { st ->
        val order = st.workflow.orders.firstOrNull { it.id == payment.orderId }
        val customer = st.core.customers.firstOrNull { it.id == payment.customerId }
        extRepo.confirmPendingMobileMoneyPayment(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            payment = payment,
            order = order,
            customer = customer,
            verifiedRef = verifiedRef
        )
    }

fun PressingViewModel.failMobileMoneyPayment(payment: Payment, reason: String) =
    launchProtectedWrite(AppPermission.COLLECT_PAYMENT, "Paiement marqué en échec") { st ->
        extRepo.failPendingMobileMoneyPayment(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            payment = payment,
            reason = reason
        )
    }

fun PressingViewModel.refundPayment(payment: Payment, reason: String) =
    launchProtectedWrite(AppPermission.REFUND_PAYMENT, "Remboursement enregistré") { st ->
        val order = st.workflow.orders.firstOrNull { it.id == payment.orderId }
        opsRepo.refundPaymentAtomic(
            tenantId = st.activeTenantId,
            uid = uid,
            memberUids = st.memberUids,
            payment = payment,
            order = order,
            reason = reason,
            activeSession = st.openCashSession
        )
    }

fun PressingViewModel.openCashSession(openingXof: Long) =
    launchProtectedWrite(AppPermission.MANAGE_CASH_SESSION, "Session de caisse ouverte") { st ->
        opsRepo.openCashSession(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            cashierName = st.profile?.displayName ?: userDisplayName,
            memberUids = st.memberUids,
            openingXof = openingXof
        )
    }

fun PressingViewModel.recordManualCashMovement(
    session: CashSession,
    direction: String,
    amountXof: Long,
    reason: String
) = launchProtectedWrite(AppPermission.MANAGE_CASH_SESSION, "Mouvement de caisse enregistré") { st ->
    opsRepo.recordManualCashMovement(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        session = session,
        direction = direction,
        amountXof = amountXof,
        reason = reason
    )
}

fun PressingViewModel.closeCashSession(session: CashSession, countedXof: Long, closureNote: String) =
    launchProtectedWrite(AppPermission.MANAGE_CASH_SESSION, "Caisse clôturée") { st ->
        opsRepo.closeCashSession(st.activeTenantId, session, countedXof, closureNote)
    }

fun PressingViewModel.postManualJournalEntry(
    journalType: String,
    reference: String,
    description: String,
    lines: List<JournalLineInput>
) = launchProtectedWrite(AppPermission.POST_JOURNAL_ENTRY, "Écriture SYSCOHADA enregistrée") { st ->
    opsRepo.postBalancedJournalEntry(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        journalType = journalType,
        reference = reference,
        description = description,
        lines = lines
    )
}

fun PressingViewModel.reverseJournalEntry(entry: JournalEntry) =
    launchProtectedWrite(AppPermission.POST_JOURNAL_ENTRY, "Écriture contrepassée") { st ->
        opsRepo.reverseJournalEntry(st.activeTenantId, uid, st.memberUids, entry)
    }

fun PressingViewModel.closeAccountingPeriod(periodKey: String) =
    launchProtectedWrite(AppPermission.CLOSE_ACCOUNTING_PERIOD, "Période $periodKey clôturée") { st ->
        extRepo.closeAccountingPeriodEntries(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            periodKey = periodKey,
            entries = st.finance.journalEntries
        )
    }

fun PressingViewModel.validateAiLog(logId: String) =
    launchProtectedWrite(AppPermission.USE_AI_ASSISTANT, "Suggestion IA validée") { st ->
        opsRepo.validateAiLog(st.activeTenantId, logId)
    }

fun PressingViewModel.updateTenantConfig(
    name: String,
    address: String,
    phone: String,
    taxRatePercent: Double,
    receiptPrefix: String,
    defaultDelayHours: Long,
    catalogConfirmed: Boolean,
    photoRetentionDays: Long,
    enabledModules: List<String>
) = launchProtectedWrite(AppPermission.MANAGE_TENANT_SETTINGS, "Paramètres entreprise enregistrés") { st ->
    pressingRepo.updateTenantSettings(
        tenantId = st.activeTenantId,
        uid = uid,
        name = name,
        address = address,
        phone = phone,
        taxRatePercent = taxRatePercent,
        receiptPrefix = receiptPrefix,
        defaultDelayHours = defaultDelayHours,
        catalogConfirmed = catalogConfirmed,
        photoRetentionDays = photoRetentionDays,
        enabledModules = enabledModules
    )
}

fun PressingViewModel.addAgency(name: String, address: String, phone: String, openingHours: String) =
    launchProtectedWrite(AppPermission.MANAGE_AGENCIES, "Agence ajoutée") { st ->
        pressingRepo.createAgency(st.activeTenantId, uid, st.memberUids, name, address, phone, openingHours)
    }

fun PressingViewModel.updateAgencyDetails(
    agency: Agency,
    name: String,
    address: String,
    phone: String,
    openingHours: String,
    active: Boolean
) = launchProtectedWrite(AppPermission.MANAGE_AGENCIES, "Agence mise à jour") { st ->
    extRepo.updateAgencyDetails(
        tenantId = st.activeTenantId,
        uid = uid,
        memberUids = st.memberUids,
        agency = agency,
        name = name,
        address = address,
        phone = phone,
        openingHours = openingHours,
        active = active
    )
}

fun PressingViewModel.saveMembership(
    targetUid: String,
    displayName: String,
    email: String,
    role: UserRole,
    agencyIds: List<String>,
    active: Boolean
) {
    val st = uiState.value
    if (!requirePermission(AppPermission.MANAGE_STAFF_RBAC)) return
    if (role !in RbacGuard.assignableRolesFor(st.currentRole)) {
        _feedbackMessage.value = "Action bloquée : seul le Super-Admin peut attribuer le rôle ${role.labelFr}"
        return
    }
    launchWrite("Accès collaborateur mis à jour") { current ->
        pressingRepo.upsertMembershipAndMemberUids(
            tenantId = current.activeTenantId,
            actorUid = uid,
            targetUid = targetUid,
            displayName = displayName,
            email = email,
            role = role,
            agencyIds = agencyIds,
            active = active,
            currentMemberUids = current.memberUids
        )
    }
}

fun PressingViewModel.createAccount(code: String, label: String, accountType: String) =
    launchProtectedWrite(AppPermission.POST_JOURNAL_ENTRY, "Compte SYSCOHADA ajouté") { st ->
        opsRepo.createAccount(st.activeTenantId, uid, st.memberUids, code, label, accountType)
    }

fun PressingViewModel.createStockItem(
    name: String,
    unit: String,
    quantity: Double,
    minThreshold: Double,
    unitCostXof: Long,
    expiryDateText: String
) = launchProtectedWrite(AppPermission.MANAGE_STOCK, "Article stock ajouté") { st ->
    opsRepo.createStockItem(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        name = name,
        unit = unit,
        quantity = quantity,
        minThreshold = minThreshold,
        unitCostXof = unitCostXof,
        expiryDateText = expiryDateText
    )
}

fun PressingViewModel.recordStockMovement(item: StockItem, delta: Double, reason: String) =
    launchProtectedWrite(AppPermission.MANAGE_STOCK, "Mouvement de stock enregistré") { st ->
        opsRepo.recordStockMovement(st.activeTenantId, st.activeAgencyId, uid, st.memberUids, item, delta, reason)
    }

fun PressingViewModel.adjustPhysicalInventory(item: StockItem, countedQty: Double, note: String) =
    launchProtectedWrite(AppPermission.MANAGE_STOCK, "Inventaire ajusté pour ${item.name}") { st ->
        extRepo.adjustStockCount(
            tenantId = st.activeTenantId,
            agencyId = st.activeAgencyId,
            uid = uid,
            memberUids = st.memberUids,
            item = item,
            countedQty = countedQty,
            note = note
        )
    }

fun PressingViewModel.createSupplier(name: String, phone: String, address: String) =
    launchProtectedWrite(AppPermission.MANAGE_STOCK, "Fournisseur ajouté") { st ->
        opsRepo.createSupplier(st.activeTenantId, uid, st.memberUids, name, phone, address)
    }

fun PressingViewModel.createPurchaseOrder(supplier: Supplier, summary: String, totalXof: Long) =
    launchProtectedWrite(AppPermission.MANAGE_STOCK, "Bon de commande fournisseur créé") { st ->
        opsRepo.createPurchaseOrder(st.activeTenantId, st.activeAgencyId, uid, st.memberUids, supplier, summary, totalXof)
    }

fun PressingViewModel.receivePurchaseOrder(po: PurchaseOrder) =
    launchProtectedWrite(AppPermission.MANAGE_STOCK, "Réception fournisseur confirmée") { st ->
        opsRepo.receivePurchaseOrder(st.activeTenantId, po)
    }

fun PressingViewModel.createEmployee(name: String, phone: String, role: UserRole, schedule: String) {
    val st = uiState.value
    if (!requirePermission(AppPermission.MANAGE_STAFF_RBAC)) return
    if (role !in RbacGuard.assignableRolesFor(st.currentRole)) {
        _feedbackMessage.value = "Action bloquée : seul le Super-Admin peut attribuer le rôle ${role.labelFr}"
        return
    }
    launchWrite("Collaborateur ajouté") { current ->
        opsRepo.createEmployee(current.activeTenantId, current.activeAgencyId, uid, current.memberUids, name, phone, role, schedule)
    }
}

fun PressingViewModel.toggleEmployeePresence(employee: Employee, present: Boolean, timestampText: String) =
    launchProtectedWrite(
        AppPermission.MANAGE_STAFF_RBAC,
        if (present) "Pointage entrée enregistré" else "Pointage sortie enregistré"
    ) { st ->
        opsRepo.toggleEmployeePresence(st.activeTenantId, employee, present, timestampText)
    }

fun PressingViewModel.createMachine(name: String, machineType: String, nextMaintenanceText: String) =
    launchProtectedWrite(AppPermission.MANAGE_MACHINES, "Machine ajoutée") { st ->
        opsRepo.createMachine(st.activeTenantId, st.activeAgencyId, uid, st.memberUids, name, machineType, nextMaintenanceText)
    }

fun PressingViewModel.updateMachineStatus(machine: Machine, status: MachineStatus, breakdownNote: String, costXof: Long) =
    launchProtectedWrite(AppPermission.MANAGE_MACHINES, "Statut machine mis à jour") { st ->
        opsRepo.updateMachineStatus(st.activeTenantId, machine, status, breakdownNote, costXof)
    }

fun PressingViewModel.createDelivery(order: Order, address: String, missionType: String, driverName: String, feeXof: Long) =
    launchProtectedWrite(AppPermission.DELIVER_ORDER, "Mission livraison planifiée") { st ->
        opsRepo.createDelivery(st.activeTenantId, st.activeAgencyId, uid, st.memberUids, order, address, missionType, driverName, feeXof)
    }

fun PressingViewModel.updateDeliveryStatus(delivery: Delivery, status: DeliveryStatus, proofNote: String, failureReason: String) =
    launchProtectedWrite(AppPermission.DELIVER_ORDER, "Livraison mise à jour") { st ->
        opsRepo.updateDeliveryStatus(st.activeTenantId, delivery, status, proofNote, failureReason)
    }

fun PressingViewModel.recordPrintJob(
    orderId: String,
    documentType: String,
    protocol: String,
    paperWidthMm: Long,
    copies: Long,
    duplicate: Boolean,
    state: String
) = launchWrite("Impression enregistrée ($documentType)") { st ->
    opsRepo.createPrintJob(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        orderId = orderId,
        documentType = documentType,
        protocol = protocol,
        paperWidthMm = paperWidthMm,
        copies = copies,
        duplicate = duplicate,
        state = state
    )
}

fun PressingViewModel.updatePrintJobState(jobId: String, state: String) =
    launchWrite("Statut file d'impression mis à jour") { st ->
        extRepo.updatePrintJobState(st.activeTenantId, jobId, state)
    }

fun PressingViewModel.sendNotification(
    customerId: String,
    customerName: String,
    channel: String,
    category: String,
    message: String,
    rating: Long = 0L
) = launchWrite("Notification enregistrée") { st ->
    opsRepo.createNotificationRecord(
        tenantId = st.activeTenantId,
        agencyId = st.activeAgencyId,
        uid = uid,
        memberUids = st.memberUids,
        customerId = customerId,
        customerName = customerName,
        channel = channel,
        category = category,
        message = message,
        rating = rating
    )
}

fun PressingViewModel.updateNotificationStatus(notifId: String, status: String, rating: Long = 0L) =
    launchWrite("Statut mis à jour") { st ->
        extRepo.updateNotificationStatus(st.activeTenantId, notifId, status, rating)
    }

fun PressingViewModel.deleteDraftAfterSync(draftId: String) {
    viewModelScope.launch {
        val tid = uiState.value.activeTenantId
        pressingRepo.deleteLocalDraft(tid, draftId)
        _feedbackMessage.value = "Brouillon synchronisé et nettoyé"
    }
}

fun PressingViewModel.resolveSyncOperation(operationId: String, resolution: String) {
    viewModelScope.launch {
        extRepo.markSyncOperationState(operationId, resolution, "")
        _feedbackMessage.value = "Opération synchronisée ($resolution)"
    }
}

fun PressingViewModel.saveLocalPhoto(
    orderId: String,
    garmentCode: String,
    localUri: String,
    phase: String,
    annotationNote: String
) {
    viewModelScope.launch {
        val tid = uiState.value.activeTenantId
        if (tid.isBlank() || localUri.isBlank()) return@launch
        extRepo.saveLocalPhoto(
            tenantId = tid,
            orderId = orderId,
            garmentCode = garmentCode,
            localUri = localUri,
            phase = phase,
            annotationNote = annotationNote
        )
        _feedbackMessage.value = "Photo enregistrée localement (prête à synchroniser)"
    }
}

fun PressingViewModel.markLocalPhotoSynced(photoId: String) {
    viewModelScope.launch {
        extRepo.markLocalPhotoSynced(photoId)
        _feedbackMessage.value = "Photo marquée synchronisée"
    }
}

fun PressingViewModel.saveReducedMotionOverride(override: Boolean?) {
    localPrefs.setReducedMotionOverride(override)
    _feedbackMessage.value = "Préférence animations mise à jour"
}

fun PressingViewModel.saveLanguageCode(code: String) {
    localPrefs.setLanguageCode(code)
    _feedbackMessage.value = "Langue : ${code.uppercase()}"
}

fun PressingViewModel.saveAiSettings(consent: Boolean, autoClassify: Boolean) {
    localPrefs.setAiSettings(consent, autoClassify)
    _feedbackMessage.value = "Paramètres IA enregistrés"
}

fun PressingViewModel.saveMessageTemplates(waTemplate: String, smsTemplate: String) {
    localPrefs.saveMessageTemplates(waTemplate, smsTemplate)
    _feedbackMessage.value = "Modèles de messages enregistrés"
}

fun PressingViewModel.saveClientPortalNotifPrefs(orderNotifs: Boolean, promoNotifs: Boolean) {
    localPrefs.saveClientNotifPrefs(orderNotifs, promoNotifs)
    _feedbackMessage.value = "Préférences notifications enregistrées"
}

fun PressingViewModel.seedDefaultSaasPlans() =
    launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Formules 5 000 FCFA et 8 000 FCFA initialisées") {
        saasRepo.seedDefaultPlansIfMissing(uid)
    }

fun PressingViewModel.saveSaasPlan(plan: SaasSubscriptionPlan) =
    launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Formule « ${plan.name} » enregistrée") {
        saasRepo.upsertSaasPlan(actorUid = uid, plan = plan)
    }

fun PressingViewModel.toggleSaasPlanFeature(
    plan: SaasSubscriptionPlan,
    featureKey: String,
    enabled: Boolean
) {
    val updatedEnabled = if (enabled) {
        (plan.enabledFeatures + featureKey).distinct()
    } else {
        plan.enabledFeatures.filterNot { it == featureKey }
    }
    launchProtectedWrite(
        AppPermission.MANAGE_SUPER_ADMIN,
        if (enabled) "Fonctionnalité activée sur ${plan.name}" else "Fonctionnalité désactivée sur ${plan.name}"
    ) {
        saasRepo.upsertSaasPlan(
            actorUid = uid,
            plan = plan.copy(enabledFeatures = updatedEnabled)
        )
    }
}

fun PressingViewModel.addCustomFeatureToPlan(
    plan: SaasSubscriptionPlan,
    featureLabel: String,
    enableImmediately: Boolean
) {
    val cleanLabel = featureLabel.trim().take(80)
    if (cleanLabel.length < 2) {
        _feedbackMessage.value = "Saisissez un nom de fonctionnalité valide"
        return
    }
    val updatedCustom = (plan.customFeatures + cleanLabel).distinct()
    val updatedEnabled = if (enableImmediately) {
        (plan.enabledFeatures + cleanLabel).distinct()
    } else {
        plan.enabledFeatures
    }
    launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Fonctionnalité « $cleanLabel » ajoutée à ${plan.name}") {
        saasRepo.upsertSaasPlan(
            actorUid = uid,
            plan = plan.copy(
                customFeatures = updatedCustom,
                enabledFeatures = updatedEnabled
            )
        )
    }
}

fun PressingViewModel.removeCustomFeatureFromPlan(
    plan: SaasSubscriptionPlan,
    featureLabel: String
) = launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Fonctionnalité « $featureLabel » retirée de ${plan.name}") {
    saasRepo.upsertSaasPlan(
        actorUid = uid,
        plan = plan.copy(
            customFeatures = plan.customFeatures.filterNot { it == featureLabel },
            enabledFeatures = plan.enabledFeatures.filterNot { it == featureLabel }
        )
    )
}

fun PressingViewModel.applySaasPlanFeaturesToTenants(plan: SaasSubscriptionPlan) =
    launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Fonctionnalités de ${plan.name} synchronisées sur les pressings abonnés") { st ->
        saasRepo.applyPlanFeaturesToTenants(
            planCode = plan.code,
            enabledFeatures = plan.enabledFeatures,
            tenants = st.saasAdmin.allTenants
        )
    }

fun PressingViewModel.updateTenantSaasSubscription(
    tenantId: String,
    planCode: String,
    status: String,
    enabledModules: List<String>
) = launchProtectedWrite(AppPermission.MANAGE_SUPER_ADMIN, "Abonnement du pressing mis à jour") {
    saasRepo.updateTenantSubscriptionAndStatus(
        tenantId = tenantId,
        subscriptionPlan = planCode,
        status = status,
        enabledModules = enabledModules
    )
}

fun PressingViewModel.saveRolePolicy(policy: RoleAccessPolicy) {
    val role = policy.resolvedRole()
    if (role == UserRole.SUPER_ADMIN) {
        _feedbackMessage.value = "Les privilèges du Super-Admin sont immuables"
        return
    }
    launchProtectedWrite(
        AppPermission.MANAGE_SUPER_ADMIN,
        "Droits RBAC mis à jour pour « ${role.labelFr} »"
    ) {
        saasRepo.upsertRolePolicy(actorUid = uid, policy = policy)
    }
}

fun PressingViewModel.resetRolePolicyToDefault(role: UserRole) {
    if (role == UserRole.SUPER_ADMIN) return
    launchProtectedWrite(
        AppPermission.MANAGE_SUPER_ADMIN,
        "Profil « ${role.labelFr} » réinitialisé par défaut"
    ) {
        saasRepo.resetRolePolicyToDefault(actorUid = uid, role = role)
    }
}


