package com.example.core.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val activeTenantId: String = "",
    val activeAgencyId: String = "",
    val biometricLockEnabled: Boolean = false,
    val darkModePref: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TenantLink(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tenantId: String = "",
    val tenantName: String = "",
    val roleId: String = UserRole.OWNER.name,
    val agencyIds: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Tenant(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val name: String = "",
    val legalName: String = "",
    val address: String = "",
    val phone: String = "",
    val currency: String = "XOF",
    val timezone: String = "Africa/Abidjan",
    val taxRatePercent: Double = 0.0,
    val receiptPrefix: String = "PP-",
    val defaultDelayHours: Long = 48L,
    val subscriptionPlan: String = "PRO",
    val status: String = "ACTIVE",
    val catalogConfirmed: Boolean = false,
    val photoRetentionDays: Long = 365L,
    val enabledModules: List<String> = FeatureModule.entries.map { it.code },
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun canOperate(): Boolean = status == "ACTIVE"
}

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val openingHours: String = "",
    val active: Boolean = true,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Membership(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val roleId: String = UserRole.OWNER.name,
    val agencyIds: List<String> = emptyList(),
    val active: Boolean = true,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRole(): UserRole = UserRole.fromRaw(roleId)

    fun hasAgencyAccess(agencyId: String): Boolean {
        if (!active) return false
        if (resolvedRole().isEnterpriseWide || agencyIds.isEmpty()) return true
        return agencyId in agencyIds
    }
}

@Keep
@IgnoreExtraProperties
data class Customer(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val name: String = "",
    val phonePrimary: String = "",
    val phoneSecondary: String = "",
    val address: String = "",
    val quarter: String = "",
    val email: String = "",
    val customerType: String = "PARTICULIER",
    val preferences: String = "",
    val consentSms: Boolean = true,
    val consentWhatsapp: Boolean = true,
    val loyaltyPoints: Long = 0L,
    val balanceDueXof: Long = 0L,
    val claimsCount: Long = 0L,
    val archived: Boolean = false,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogItem(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val name: String = "",
    val category: String = "Vêtements",
    val pricingMode: String = "PIECE",
    val washPriceXof: Long = 0L,
    val ironPriceXof: Long = 0L,
    val dryCleanPriceXof: Long = 0L,
    val expressExtraXof: Long = 200L,
    val stainExtraXof: Long = 200L,
    val proPriceXof: Long = 0L,
    val taxPercent: Double = 0.0,
    val imageKey: String = "",
    val customPhotoUri: String = "",
    val active: Boolean = true,
    val version: Long = 1L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun priceForService(serviceType: ServiceType, isProCustomer: Boolean = false): Long {
        if (isProCustomer && proPriceXof > 0L) return proPriceXof
        return when (serviceType) {
            ServiceType.LAVAGE_REPASSAGE -> washPriceXof
            ServiceType.LAVAGE_SIMPLE -> (washPriceXof * 80L) / 100L
            ServiceType.REPASSAGE -> if (ironPriceXof > 0L) ironPriceXof else washPriceXof / 2L
            ServiceType.NETTOYAGE_A_SEC -> if (dryCleanPriceXof > 0L) dryCleanPriceXof else washPriceXof + 300L
            ServiceType.DETACHAGE_SPECIAL -> washPriceXof + stainExtraXof
        }
    }
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val number: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val status: String = OrderStatus.VALIDEE.name,
    val express: Boolean = false,
    val promisedAtEpochMs: Long = 0L,
    val subtotalXof: Long = 0L,
    val discountXof: Long = 0L,
    val taxXof: Long = 0L,
    val deliveryFeeXof: Long = 0L,
    val totalXof: Long = 0L,
    val paidXof: Long = 0L,
    val balanceXof: Long = 0L,
    val itemCount: Long = 1L,
    val notes: String = "",
    val cancelReason: String = "",
    val pickupSignatureNote: String = "",
    val idempotencyKey: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): OrderStatus = OrderStatus.fromRaw(status)

    fun isReadyForPickup(): Boolean =
        status == OrderStatus.PRETE.name || status == OrderStatus.PARTIELLEMENT_REMISE.name

    fun isSettled(): Boolean = balanceXof <= 0L
}

@Keep
@IgnoreExtraProperties
data class OrderLine(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val orderId: String = "",
    val catalogItemId: String = "",
    val articleName: String = "",
    val serviceType: String = ServiceType.LAVAGE_REPASSAGE.name,
    val quantity: Long = 1L,
    val unitPriceXof: Long = 0L,
    val supplementsXof: Long = 0L,
    val lineTotalXof: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Garment(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val lineId: String = "",
    val code: String = "",
    val pieceRank: Long = 1L,
    val pieceTotal: Long = 1L,
    val articleName: String = "",
    val serviceType: String = ServiceType.LAVAGE_REPASSAGE.name,
    val color: String = "",
    val brand: String = "",
    val size: String = "",
    val material: String = "",
    val initialState: String = "Bon état",
    val accessories: String = "",
    val stainsNote: String = "",
    val tearsNote: String = "",
    val specialInstructions: String = "",
    val stage: String = GarmentStage.RECUE.name,
    val assignedOperatorUid: String = "",
    val assignedOperatorName: String = "",
    val batchId: String = "",
    val rackLocation: String = "",
    val beforePhotoUri: String = "",
    val afterPhotoUri: String = "",
    val damagedBlocked: Boolean = false,
    val express: Boolean = false,
    val qualityPassed: Boolean = false,
    val reworkReason: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Payment(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val customerId: String = "",
    val amountXof: Long = 0L,
    val method: String = PaymentMethod.ESPECES.name,
    val providerRef: String = "",
    val status: String = PaymentStatus.CONFIRME.name,
    val refund: Boolean = false,
    val refundReason: String = "",
    val idempotencyKey: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CashSession(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val cashierUid: String = "",
    val cashierName: String = "",
    val openingXof: Long = 0L,
    val cashInXof: Long = 0L,
    val cashOutXof: Long = 0L,
    val expectedXof: Long = 0L,
    val countedXof: Long = 0L,
    val varianceXof: Long = 0L,
    val status: String = "OUVERTE",
    val closureNote: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CashMovement(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val sessionId: String = "",
    val direction: String = "ENTREE",
    val amountXof: Long = 0L,
    val reason: String = "",
    val sourceId: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Account(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val code: String = "",
    val label: String = "",
    val accountType: String = "ACTIF",
    val active: Boolean = true,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JournalEntry(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val journalType: String = "VENTES",
    val reference: String = "",
    val description: String = "",
    val periodKey: String = "",
    val status: String = "VALIDE",
    val totalDebitXof: Long = 0L,
    val totalCreditXof: Long = 0L,
    val reversalOfId: String = "",
    val sourceId: String = "",
    val linesSummary: List<String> = emptyList(),
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StockItem(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val name: String = "",
    val unit: String = "Litre",
    val quantity: Double = 0.0,
    val minThreshold: Double = 5.0,
    val unitCostXof: Long = 0L,
    val expiryDateText: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StockMovement(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val quantityDelta: Double = 0.0,
    val unitCostXof: Long = 0L,
    val reason: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Supplier(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val debtXof: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PurchaseOrder(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val supplierId: String = "",
    val supplierName: String = "",
    val summary: String = "",
    val totalXof: Long = 0L,
    val status: String = "COMMANDE",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Employee(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val name: String = "",
    val phone: String = "",
    val roleId: String = UserRole.RECEPTIONIST.name,
    val schedule: String = "Lun-Sam 08:00-18:00",
    val presentToday: Boolean = false,
    val lastCheckInText: String = "",
    val tasksCompleted: Long = 0L,
    val absencesCount: Long = 0L,
    val leaveDays: Long = 0L,
    val bonusXof: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Machine(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val name: String = "",
    val machineType: String = "Lave-linge",
    val status: String = MachineStatus.DISPONIBLE.name,
    val nextMaintenanceText: String = "",
    val breakdownNote: String = "",
    val maintenanceCostXof: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Delivery(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val orderId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val missionType: String = "LIVRAISON",
    val driverName: String = "",
    val status: String = DeliveryStatus.PLANIFIEE.name,
    val feeXof: Long = 0L,
    val proofNote: String = "",
    val failureReason: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrintJob(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val orderId: String = "",
    val documentType: String = "RECU_DEPOT",
    val protocol: String = PrintProtocol.ESC_POS.name,
    val paperWidthMm: Long = 58L,
    val copies: Long = 1L,
    val duplicate: Boolean = false,
    val state: String = "EN_FILE",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationRecord(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val channel: String = "IN_APP",
    val category: String = "PRETE",
    val message: String = "",
    val status: String = "ENVOYE",
    val rating: Long = 0L,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiLog(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val featureCode: String = "",
    val promptSummary: String = "",
    val responseSummary: String = "",
    val humanValidated: Boolean = false,
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditEvent(
    @DocumentId val id: String = "",
    val tenantId: String = "",
    val agencyId: String = "",
    val actorUid: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val summary: String = "",
    val memberUids: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SaasSubscriptionPlan(
    @DocumentId val id: String = "",
    val code: String = "ESSENTIEL_5000",
    val name: String = "Formule Essentiel",
    val monthlyPriceXof: Long = 5000L,
    val billingCycle: String = "MENSUEL",
    val description: String = "",
    val maxAgencies: Long = 1L,
    val maxStaff: Long = 5L,
    val enabledFeatures: List<String> = emptyList(),
    val customFeatures: List<String> = emptyList(),
    val active: Boolean = true,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoleAccessPolicy(
    @DocumentId val id: String = "",
    val roleId: String = UserRole.RECEPTIONIST.name,
    val enabled: Boolean = true,
    val permissions: List<String> = emptyList(),
    val allowedModules: List<String> = emptyList(),
    val maxDiscountPercent: Long = 0L,
    val strictDashboardIsolation: Boolean = true,
    val notes: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRole(): UserRole = UserRole.fromRaw(roleId.ifBlank { id })

    fun resolvedPermissions(): Set<AppPermission> =
        permissions.mapNotNull { AppPermission.fromRaw(it) }.toSet()

    fun resolvedModules(): Set<String> =
        allowedModules.map { it.trim().uppercase() }.filter { it.isNotBlank() }.toSet()
}

object SaasPlanDefaults {
    const val PLAN_5000_ID = "plan_5000"
    const val PLAN_8000_ID = "plan_8000"
    const val PLAN_5000_CODE = "ESSENTIEL_5000"
    const val PLAN_8000_CODE = "PRO_8000"

    val essentielFeatures: List<String> = listOf(
        FeatureModule.M01.code,
        FeatureModule.M03.code,
        FeatureModule.M04.code,
        FeatureModule.M05.code,
        FeatureModule.M06.code,
        FeatureModule.M07.code,
        FeatureModule.M08.code,
        FeatureModule.M10.code
    )

    val proFeatures: List<String> = FeatureModule.entries.map { it.code }

    fun defaultPlans(): List<SaasSubscriptionPlan> = listOf(
        SaasSubscriptionPlan(
            id = PLAN_5000_ID,
            code = PLAN_5000_CODE,
            name = "Formule Essentiel",
            monthlyPriceXof = 5000L,
            billingCycle = "MENSUEL",
            description = "Gestion complète d'un pressing : clients, vêtements & tarifs, commandes, atelier, tickets et caisse FCFA.",
            maxAgencies = 1L,
            maxStaff = 5L,
            enabledFeatures = essentielFeatures,
            customFeatures = emptyList(),
            active = true
        ),
        SaasSubscriptionPlan(
            id = PLAN_8000_ID,
            code = PLAN_8000_CODE,
            name = "Formule Pro Complet",
            monthlyPriceXof = 8000L,
            billingCycle = "MENSUEL",
            description = "Toutes les fonctionnalités SaaS : multi-agences, comptabilité SYSCOHADA, stocks, livraisons, personnel, portail client et IA.",
            maxAgencies = 10L,
            maxStaff = 50L,
            enabledFeatures = proFeatures,
            customFeatures = emptyList(),
            active = true
        )
    )

    fun priceForPlanCode(planCode: String, plans: List<SaasSubscriptionPlan>): Long {
        val matched = plans.firstOrNull { it.code.equals(planCode, ignoreCase = true) || it.id.equals(planCode, ignoreCase = true) }
        if (matched != null) return matched.monthlyPriceXof
        return when (planCode.uppercase()) {
            PLAN_5000_CODE, "ESSENTIEL", "STARTER", "5000" -> 5000L
            else -> 8000L
        }
    }

    fun labelForPlanCode(planCode: String, plans: List<SaasSubscriptionPlan>): String {
        val matched = plans.firstOrNull { it.code.equals(planCode, ignoreCase = true) || it.id.equals(planCode, ignoreCase = true) }
        if (matched != null) return "${matched.name} (${matched.monthlyPriceXof.formatXof()}/mois)"
        return when (planCode.uppercase()) {
            PLAN_5000_CODE, "ESSENTIEL", "STARTER", "5000" -> "Formule Essentiel (5 000 FCFA/mois)"
            else -> "Formule Pro Complet (8 000 FCFA/mois)"
        }
    }
}

fun serverTimestampMap(vararg pairs: Pair<String, Any?>): Map<String, Any> {
    val result = linkedMapOf<String, Any>()
    for ((k, v) in pairs) {
        if (v != null) result[k] = v
    }
    return result
}

fun Timestamp?.toAbidjanFormatted(): String {
    val date = this?.toDate() ?: return "En attente..."
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.FRANCE)
    sdf.timeZone = java.util.TimeZone.getTimeZone("Africa/Abidjan")
    return sdf.format(date)
}

fun Long.formatXof(): String {
    val nf = java.text.NumberFormat.getInstance(java.util.Locale.FRANCE)
    return "${nf.format(this)} FCFA"
}
