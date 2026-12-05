package com.example.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.LocalAppPreferences
import com.example.core.database.LocalAppSettingsState
import com.example.core.database.LocalPhotoEntity
import com.example.core.database.OrderDraftEntity
import com.example.core.database.SyncOperationEntity
import com.example.core.model.Account
import com.example.core.model.Agency
import com.example.core.model.AiLog
import com.example.core.model.AppPermission
import com.example.core.model.AuditEvent
import com.example.core.model.CashMovement
import com.example.core.model.CashSession
import com.example.core.model.CatalogItem
import com.example.core.model.Customer
import com.example.core.model.Delivery
import com.example.core.model.Employee
import com.example.core.model.Garment
import com.example.core.model.JournalEntry
import com.example.core.model.Machine
import com.example.core.model.Membership
import com.example.core.model.NotificationRecord
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.Payment
import com.example.core.model.PrintJob
import com.example.core.model.PurchaseOrder
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.SaasPlanDefaults
import com.example.core.model.SaasSubscriptionPlan
import com.example.core.model.StockItem
import com.example.core.model.StockMovement
import com.example.core.model.Supplier
import com.example.core.model.Tenant
import com.example.core.model.TenantLink
import com.example.core.model.UserProfile
import com.example.core.model.UserRole
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.ScreenId
import com.example.core.network.AiAssistantRepository
import com.example.core.network.ExtendedOperationsRepository
import com.example.core.network.GarmentAiSuggestion
import com.example.core.network.OperationsRepository
import com.example.core.network.PressingRepository
import com.example.core.network.RepoResource
import com.example.core.network.SaasAdminRepository
import com.example.core.security.RbacGuard
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AiUiState {
    data object Idle : AiUiState()
    data object Loading : AiUiState()
    data class Streaming(val text: String) : AiUiState()
    data class Success(val text: String) : AiUiState()
    data class GarmentSuggested(val suggestion: GarmentAiSuggestion) : AiUiState()
    data class Error(val message: String) : AiUiState()
}

data class CoreTenantBundle(
    val tenant: Tenant? = null,
    val agencies: List<Agency> = emptyList(),
    val memberships: List<Membership> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val catalogItems: List<CatalogItem> = emptyList()
)

data class OrdersWorkshopBundle(
    val orders: List<Order> = emptyList(),
    val orderLines: List<OrderLine> = emptyList(),
    val garments: List<Garment> = emptyList(),
    val drafts: List<OrderDraftEntity> = emptyList(),
    val syncOps: List<SyncOperationEntity> = emptyList(),
    val localPhotos: List<LocalPhotoEntity> = emptyList()
)

data class FinanceBundle(
    val payments: List<Payment> = emptyList(),
    val cashSessions: List<CashSession> = emptyList(),
    val cashMovements: List<CashMovement> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList()
)

data class OperationsBundle(
    val stockItems: List<StockItem> = emptyList(),
    val stockMovements: List<StockMovement> = emptyList(),
    val suppliers: List<Supplier> = emptyList(),
    val purchaseOrders: List<PurchaseOrder> = emptyList(),
    val employees: List<Employee> = emptyList(),
    val machines: List<Machine> = emptyList(),
    val deliveries: List<Delivery> = emptyList(),
    val printJobs: List<PrintJob> = emptyList(),
    val notifications: List<NotificationRecord> = emptyList(),
    val aiLogs: List<AiLog> = emptyList(),
    val auditEvents: List<AuditEvent> = emptyList()
)

data class SaasAdminBundle(
    val plans: List<SaasSubscriptionPlan> = SaasPlanDefaults.defaultPlans(),
    val allTenants: List<Tenant> = emptyList(),
    val rolePolicies: Map<UserRole, RoleAccessPolicy> = RbacGuard.defaultPolicies()
)

data class PressingAppUiState(
    val isLoadingProfile: Boolean = true,
    val uid: String = "",
    val profile: UserProfile? = null,
    val tenantLinks: List<TenantLink> = emptyList(),
    val activeTenantId: String = "",
    val activeAgencyId: String = "",
    val currentRole: UserRole = UserRole.OWNER,
    val isPlatformSuperAdmin: Boolean = false,
    val activeMembership: Membership? = null,
    val core: CoreTenantBundle = CoreTenantBundle(),
    val workflow: OrdersWorkshopBundle = OrdersWorkshopBundle(),
    val finance: FinanceBundle = FinanceBundle(),
    val ops: OperationsBundle = OperationsBundle(),
    val saasAdmin: SaasAdminBundle = SaasAdminBundle(),
    val kpis: DashboardKpis = DashboardKpis(),
    val errorMessage: String? = null
) {
    val accessibleAgencies: List<Agency>
        get() {
            val mem = activeMembership ?: return core.agencies
            val filtered = core.agencies.filter { mem.hasAgencyAccess(it.id) }
            return filtered.ifEmpty { core.agencies }
        }

    val activeAgency: Agency?
        get() = accessibleAgencies.firstOrNull { it.id == activeAgencyId } ?: accessibleAgencies.firstOrNull()

    val openCashSession: CashSession?
        get() = finance.cashSessions.firstOrNull { it.status == "OUVERTE" }

    val memberUids: List<String>
        get() = (core.tenant?.memberUids ?: listOf(uid)).ifEmpty { listOf(uid) }

    val activeRolePolicy: RoleAccessPolicy
        get() = RbacGuard.resolvePolicy(currentRole, saasAdmin.rolePolicies)

    val maxDiscountPercent: Int
        get() = RbacGuard.maxDiscountPercent(currentRole, saasAdmin.rolePolicies)

    val effectiveTenantModules: List<String>
        get() {
            if (currentRole == UserRole.SUPER_ADMIN || isPlatformSuperAdmin) return emptyList()
            val tenant = core.tenant ?: return emptyList()
            val plan = saasAdmin.plans.firstOrNull {
                it.code.equals(tenant.subscriptionPlan, ignoreCase = true) ||
                    it.id.equals(tenant.subscriptionPlan, ignoreCase = true)
            }
            val tenantMods = tenant.enabledModules
            val planMods = plan?.enabledFeatures.orEmpty()
            return when {
                tenantMods.isNotEmpty() && planMods.isNotEmpty() -> tenantMods.filter { it in planMods }
                tenantMods.isNotEmpty() -> tenantMods
                planMods.isNotEmpty() -> planMods
                else -> emptyList()
            }
        }

    fun can(permission: AppPermission): Boolean =
        RbacGuard.hasPermission(currentRole, permission, saasAdmin.rolePolicies)

    fun canAccessScreen(screenId: ScreenId): Boolean =
        PressingRoutes.isAuthorizedForScreen(
            role = currentRole,
            screenId = screenId,
            rolePolicies = saasAdmin.rolePolicies,
            enabledTenantModules = effectiveTenantModules
        )

    fun isModuleEnabled(moduleCode: String): Boolean {
        if (currentRole == UserRole.SUPER_ADMIN || isPlatformSuperAdmin) return true
        if (!RbacGuard.hasModuleAccess(currentRole, moduleCode, saasAdmin.rolePolicies)) return false
        val tenant = core.tenant ?: return true
        val tenantModules = tenant.enabledModules
        if (tenantModules.isNotEmpty() && moduleCode !in tenantModules) return false
        val plan = saasAdmin.plans.firstOrNull {
            it.code.equals(tenant.subscriptionPlan, ignoreCase = true) ||
                it.id.equals(tenant.subscriptionPlan, ignoreCase = true)
        }
        return plan == null || plan.enabledFeatures.isEmpty() || moduleCode in plan.enabledFeatures
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PressingViewModel(
    internal val uid: String,
    internal val userDisplayName: String,
    internal val userEmail: String,
    val pressingRepo: PressingRepository,
    val opsRepo: OperationsRepository,
    val extRepo: ExtendedOperationsRepository,
    val saasRepo: SaasAdminRepository,
    val localPrefs: LocalAppPreferences,
    private val aiRepo: AiAssistantRepository
) : ViewModel() {

    internal val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    internal val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _localPinUnlocked = MutableStateFlow(true)
    val localPinUnlocked: StateFlow<Boolean> = _localPinUnlocked.asStateFlow()

    val localSettings: StateFlow<LocalAppSettingsState> = localPrefs.state

    private val _printerHost = MutableStateFlow(localPrefs.state.value.printerHost)
    val printerHost: StateFlow<String> = _printerHost.asStateFlow()

    private val _printerPort = MutableStateFlow(localPrefs.state.value.printerPort)
    val printerPort: StateFlow<Int> = _printerPort.asStateFlow()

    private val _paperWidthMm = MutableStateFlow(localPrefs.state.value.paperWidthMm)
    val paperWidthMm: StateFlow<Int> = _paperWidthMm.asStateFlow()

    private val _bluetoothPrinterMac = MutableStateFlow(localPrefs.state.value.bluetoothPrinterMac)
    val bluetoothPrinterMac: StateFlow<String> = _bluetoothPrinterMac.asStateFlow()

    private val _bluetoothPrinterName = MutableStateFlow(localPrefs.state.value.bluetoothPrinterName)
    val bluetoothPrinterName: StateFlow<String> = _bluetoothPrinterName.asStateFlow()

    private val isDefaultSuperAdmin: Boolean = RbacGuard.isDefaultSuperAdminEmail(userEmail)

    init {
        viewModelScope.launch {
            pressingRepo.ensureUserProfile(uid, userDisplayName, userEmail)
            if (isDefaultSuperAdmin) {
                saasRepo.seedDefaultPlansIfMissing(uid)
                saasRepo.seedDefaultRolePoliciesIfMissing(uid)
            }
        }
    }

    private val profileFlow = pressingRepo.observeUserProfile(uid)
    private val linksFlow = pressingRepo.observeTenantLinks(uid)
    private val saasPlansFlow = saasRepo.observeSaasPlans()
    private val rolePoliciesFlow = saasRepo.observeRolePolicies()
    private val superAdminTenantsFlow: Flow<RepoResource<List<Tenant>>> =
        if (isDefaultSuperAdmin) saasRepo.observeAllTenantsForSuperAdmin()
        else flowOf(RepoResource.Success(emptyList()))

    private val saasAdminBundleFlow: Flow<SaasAdminBundle> = combine(
        saasPlansFlow,
        superAdminTenantsFlow,
        rolePoliciesFlow
    ) { plansRes, tenantsRes, policiesRes ->
        val remotePlans = (plansRes as? RepoResource.Success)?.data.orEmpty()
        val effectivePlans = if (remotePlans.isNotEmpty()) remotePlans else SaasPlanDefaults.defaultPlans()
        val effectivePolicies = (policiesRes as? RepoResource.Success)?.data ?: RbacGuard.defaultPolicies()
        SaasAdminBundle(
            plans = effectivePlans,
            allTenants = (tenantsRes as? RepoResource.Success)?.data.orEmpty(),
            rolePolicies = effectivePolicies
        )
    }

    private val activeTenantIdFlow: Flow<String> = combine(
        profileFlow,
        linksFlow,
        saasAdminBundleFlow
    ) { profRes, linksRes, saasBundle ->
        val prof = (profRes as? RepoResource.Success)?.data
        val links = (linksRes as? RepoResource.Success)?.data.orEmpty()
        val chosen = prof?.activeTenantId?.takeIf { it.isNotBlank() }
        chosen
            ?: links.firstOrNull { it.active }?.tenantId
            ?: if (isDefaultSuperAdmin) {
                saasBundle.allTenants.firstOrNull { it.canOperate() }?.id
                    ?: saasBundle.allTenants.firstOrNull()?.id
                    ?: ""
            } else ""
    }

    private val coreBundleFlow: Flow<CoreTenantBundle> = activeTenantIdFlow.flatMapLatest { tenantId ->
        if (tenantId.isBlank()) {
            flowOf(CoreTenantBundle())
        } else {
            combine(
                pressingRepo.observeTenant(tenantId),
                pressingRepo.observeAgencies(tenantId, uid, isDefaultSuperAdmin),
                pressingRepo.observeMemberships(tenantId, uid, isDefaultSuperAdmin),
                pressingRepo.observeCustomers(tenantId, uid, isDefaultSuperAdmin),
                pressingRepo.observeCatalogItems(tenantId, uid, isDefaultSuperAdmin)
            ) { t, ag, mem, cust, cat ->
                CoreTenantBundle(
                    tenant = (t as? RepoResource.Success)?.data,
                    agencies = (ag as? RepoResource.Success)?.data.orEmpty(),
                    memberships = (mem as? RepoResource.Success)?.data.orEmpty(),
                    customers = (cust as? RepoResource.Success)?.data.orEmpty(),
                    catalogItems = (cat as? RepoResource.Success)?.data.orEmpty()
                )
            }
        }
    }

    private val workflowBundleFlow: Flow<OrdersWorkshopBundle> = activeTenantIdFlow.flatMapLatest { tenantId ->
        if (tenantId.isBlank()) {
            flowOf(OrdersWorkshopBundle())
        } else {
            val remoteFlow = combine(
                pressingRepo.observeOrders(tenantId, uid, isDefaultSuperAdmin),
                pressingRepo.observeOrderLines(tenantId, uid, isDefaultSuperAdmin),
                pressingRepo.observeGarments(tenantId, uid, isDefaultSuperAdmin)
            ) { o, ol, g ->
                Triple(
                    (o as? RepoResource.Success)?.data.orEmpty(),
                    (ol as? RepoResource.Success)?.data.orEmpty(),
                    (g as? RepoResource.Success)?.data.orEmpty()
                )
            }
            val localFlow = combine(
                pressingRepo.observeLocalDrafts(tenantId),
                pressingRepo.observeSyncOperations(tenantId),
                pressingRepo.observeLocalPhotos(tenantId)
            ) { d, s, p -> Triple(d, s, p) }

            combine(remoteFlow, localFlow) { r, l ->
                OrdersWorkshopBundle(
                    orders = r.first,
                    orderLines = r.second,
                    garments = r.third,
                    drafts = l.first,
                    syncOps = l.second,
                    localPhotos = l.third
                )
            }
        }
    }

    private val financeBundleFlow: Flow<FinanceBundle> = activeTenantIdFlow.flatMapLatest { tenantId ->
        if (tenantId.isBlank()) {
            flowOf(FinanceBundle())
        } else {
            combine(
                opsRepo.observePayments(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeCashSessions(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeCashMovements(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeAccounts(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeJournalEntries(tenantId, uid, isDefaultSuperAdmin)
            ) { p, cs, cm, acc, je ->
                FinanceBundle(
                    payments = (p as? RepoResource.Success)?.data.orEmpty(),
                    cashSessions = (cs as? RepoResource.Success)?.data.orEmpty(),
                    cashMovements = (cm as? RepoResource.Success)?.data.orEmpty(),
                    accounts = (acc as? RepoResource.Success)?.data.orEmpty(),
                    journalEntries = (je as? RepoResource.Success)?.data.orEmpty()
                )
            }
        }
    }

    private val opsBundleFlow: Flow<OperationsBundle> = activeTenantIdFlow.flatMapLatest { tenantId ->
        if (tenantId.isBlank()) {
            flowOf(OperationsBundle())
        } else {
            val invFlow = combine(
                opsRepo.observeStockItems(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeStockMovements(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeSuppliers(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observePurchaseOrders(tenantId, uid, isDefaultSuperAdmin)
            ) { si, sm, sup, po ->
                listOf(
                    (si as? RepoResource.Success)?.data.orEmpty(),
                    (sm as? RepoResource.Success)?.data.orEmpty(),
                    (sup as? RepoResource.Success)?.data.orEmpty(),
                    (po as? RepoResource.Success)?.data.orEmpty()
                )
            }
            val hrDelFlow = combine(
                opsRepo.observeEmployees(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeMachines(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeDeliveries(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observePrintJobs(tenantId, uid, isDefaultSuperAdmin)
            ) { e, m, d, pj ->
                listOf(
                    (e as? RepoResource.Success)?.data.orEmpty(),
                    (m as? RepoResource.Success)?.data.orEmpty(),
                    (d as? RepoResource.Success)?.data.orEmpty(),
                    (pj as? RepoResource.Success)?.data.orEmpty()
                )
            }
            val logsFlow = combine(
                opsRepo.observeNotifications(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeAiLogs(tenantId, uid, isDefaultSuperAdmin),
                opsRepo.observeAuditEvents(tenantId, uid, isDefaultSuperAdmin)
            ) { n, ai, aud ->
                Triple(
                    (n as? RepoResource.Success)?.data.orEmpty(),
                    (ai as? RepoResource.Success)?.data.orEmpty(),
                    (aud as? RepoResource.Success)?.data.orEmpty()
                )
            }
            @Suppress("UNCHECKED_CAST")
            combine(invFlow, hrDelFlow, logsFlow) { inv, hrDel, logs ->
                OperationsBundle(
                    stockItems = inv[0] as List<StockItem>,
                    stockMovements = inv[1] as List<StockMovement>,
                    suppliers = inv[2] as List<Supplier>,
                    purchaseOrders = inv[3] as List<PurchaseOrder>,
                    employees = hrDel[0] as List<Employee>,
                    machines = hrDel[1] as List<Machine>,
                    deliveries = hrDel[2] as List<Delivery>,
                    printJobs = hrDel[3] as List<PrintJob>,
                    notifications = logs.first,
                    aiLogs = logs.second,
                    auditEvents = logs.third
                )
            }
        }
    }

    val uiState: StateFlow<PressingAppUiState> = combine(
        combine(profileFlow, linksFlow, saasAdminBundleFlow) { p, l, saas -> Triple(p, l, saas) },
        coreBundleFlow,
        workflowBundleFlow,
        financeBundleFlow,
        opsBundleFlow
    ) { (profRes, linksRes, saasBundle), core, workflow, finance, ops ->
        val isLoading = profRes is RepoResource.Loading || linksRes is RepoResource.Loading
        val prof = (profRes as? RepoResource.Success)?.data
        val links = (linksRes as? RepoResource.Success)?.data.orEmpty()
        val tenantId = prof?.activeTenantId?.takeIf { it.isNotBlank() }
            ?: links.firstOrNull { it.active }?.tenantId
            ?: if (isDefaultSuperAdmin) {
                saasBundle.allTenants.firstOrNull { it.canOperate() }?.id
                    ?: saasBundle.allTenants.firstOrNull()?.id
                    ?: ""
            } else ""
        val myMembership = core.memberships.firstOrNull { it.uid == uid }
        val accessible = if (isDefaultSuperAdmin) {
            core.agencies
        } else if (myMembership != null) {
            core.agencies.filter { myMembership.hasAgencyAccess(it.id) }.ifEmpty { core.agencies }
        } else {
            core.agencies
        }
        val preferredAgency = prof?.activeAgencyId?.takeIf { prefId ->
            prefId.isNotBlank() && (accessible.isEmpty() || accessible.any { it.id == prefId })
        }
        val agencyId = preferredAgency ?: accessible.firstOrNull()?.id ?: ""
        val platformSuperAdmin = isDefaultSuperAdmin || RbacGuard.isDefaultSuperAdminEmail(prof?.email)
        val role = if (platformSuperAdmin) {
            UserRole.SUPER_ADMIN
        } else {
            UserRole.fromRaw(
                myMembership?.roleId ?: links.firstOrNull { it.tenantId == tenantId }?.roleId ?: UserRole.OWNER.name
            )
        }
        val kpis = PressingCalculations.computeDashboardKpis(workflow.orders, workflow.garments)
        val err = (profRes as? RepoResource.Error)?.message ?: (linksRes as? RepoResource.Error)?.message
        PressingAppUiState(
            isLoadingProfile = isLoading,
            uid = uid,
            profile = prof,
            tenantLinks = links,
            activeTenantId = tenantId,
            activeAgencyId = agencyId,
            currentRole = role,
            isPlatformSuperAdmin = platformSuperAdmin,
            activeMembership = myMembership,
            core = core,
            workflow = workflow,
            finance = finance,
            ops = ops,
            saasAdmin = saasBundle,
            kpis = kpis,
            errorMessage = err
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        PressingAppUiState(
            uid = uid,
            currentRole = if (isDefaultSuperAdmin) UserRole.SUPER_ADMIN else UserRole.OWNER,
            isPlatformSuperAdmin = isDefaultSuperAdmin
        )
    )

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun setPinUnlocked(unlocked: Boolean) {
        _localPinUnlocked.value = unlocked
    }

    fun updatePrinterConfig(
        host: String,
        port: Int,
        paperWidthMm: Int,
        bluetoothMac: String = _bluetoothPrinterMac.value,
        bluetoothName: String = _bluetoothPrinterName.value
    ) {
        val cleanHost = host.trim()
        val safePort = port.coerceIn(1, 65535)
        val safeWidth = if (paperWidthMm == 80) 80 else 58
        val cleanMac = bluetoothMac.trim()
        val cleanName = bluetoothName.trim()
        localPrefs.savePrinterConfig(cleanHost, safePort, safeWidth, cleanMac, cleanName)
        _printerHost.value = cleanHost
        _printerPort.value = safePort
        _paperWidthMm.value = safeWidth
        _bluetoothPrinterMac.value = cleanMac
        _bluetoothPrinterName.value = cleanName
        val btLabel = if (cleanName.isNotBlank()) " • BT $cleanName" else ""
        showFeedback("Configuration imprimante enregistrée (${safeWidth} mm$btLabel)")
    }

    fun selectBluetoothPrinter(macAddress: String, deviceName: String) {
        updatePrinterConfig(
            host = _printerHost.value,
            port = _printerPort.value,
            paperWidthMm = _paperWidthMm.value,
            bluetoothMac = macAddress,
            bluetoothName = deviceName
        )
    }

    fun switchActiveTenant(tenantId: String) {
        val link = uiState.value.tenantLinks.firstOrNull { it.tenantId == tenantId }
        val firstAgency = link?.agencyIds?.firstOrNull() ?: ""
        launchWrite("Entreprise active changée") {
            pressingRepo.updateUserPreferences(
                uid = uid,
                activeTenantId = tenantId,
                activeAgencyId = firstAgency
            )
        }
    }

    internal fun requirePermission(permission: AppPermission): Boolean {
        val st = uiState.value
        if (st.can(permission)) return true
        _feedbackMessage.value = "Action bloquée : permission « ${permission.labelFr} » non autorisée pour ${st.currentRole.labelFr}"
        return false
    }

    internal fun requireDiscountWithinLimit(subtotalXof: Long, discountXof: Long): Boolean {
        if (discountXof <= 0L) return true
        val st = uiState.value
        val maxPct = st.maxDiscountPercent
        val maxAllowed = (subtotalXof.coerceAtLeast(0L) * maxPct) / 100L
        if (discountXof > maxAllowed) {
            _feedbackMessage.value = "Remise refusée : plafond Super-Admin pour ${st.currentRole.shortLabelFr} limité à $maxPct% ($maxAllowed FCFA max)."
            return false
        }
        return true
    }

    internal fun launchProtectedWrite(
        requiredPermission: AppPermission,
        successMsg: String? = null,
        block: suspend (PressingAppUiState) -> Result<*>
    ) {
        if (!requirePermission(requiredPermission)) return
        launchWrite(successMsg, block)
    }

    internal fun launchWrite(successMsg: String? = null, block: suspend (PressingAppUiState) -> Result<*>) {
        viewModelScope.launch {
            _busy.value = true
            val state = uiState.value
            val result = block(state)
            _busy.value = false
            result.onSuccess {
                if (successMsg != null) _feedbackMessage.value = successMsg
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Erreur lors de l'opération"
            }
        }
    }

    fun analyzeGarmentPhotoWithAi(bitmap: Bitmap, hint: String) {
        if (!requirePermission(AppPermission.USE_AI_ASSISTANT)) {
            _aiState.value = AiUiState.Error("Accès IA désactivé pour votre rôle par le Super-Admin.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            val st = uiState.value
            val result = aiRepo.analyzeGarmentPhoto(bitmap, hint)
            result.onSuccess { sug ->
                _aiState.value = AiUiState.GarmentSuggested(sug)
                opsRepo.logAiInteraction(
                    tenantId = st.activeTenantId,
                    agencyId = st.activeAgencyId,
                    uid = uid,
                    memberUids = st.memberUids,
                    featureCode = "F283-F287",
                    promptSummary = "Analyse photo vêtement ($hint)".ifBlank { "Analyse photo vêtement" },
                    responseSummary = "${sug.suggestedCategory} | ${sug.suggestedColor} | ${sug.suggestedMaterial} | ${sug.possibleDefects}",
                    humanValidated = false
                )
            }.onFailure { err ->
                _aiState.value = AiUiState.Error(err.localizedMessage ?: "Erreur lors de l'analyse")
            }
        }
    }

    fun askAiAssistant(prompt: String, featureCode: String = "F290") {
        if (!requirePermission(AppPermission.USE_AI_ASSISTANT)) {
            _aiState.value = AiUiState.Error("Accès IA désactivé pour votre rôle par le Super-Admin.")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            val st = uiState.value
            val contextSummary = buildString {
                appendLine("Entreprise: ${st.core.tenant?.name ?: "Non configurée"}, Devise: FCFA (XOF)")
                appendLine("Agences: ${st.accessibleAgencies.size}, Clients: ${st.core.customers.size}")
                appendLine("Commandes totales: ${st.workflow.orders.size}, CA du jour: ${st.kpis.todayRevenueXof} FCFA")
                appendLine("En traitement: ${st.kpis.inTreatmentCount}, Prêtes: ${st.kpis.readyCount}, En retard: ${st.kpis.overdueCount}")
                val lowStock = st.ops.stockItems.filter { it.quantity <= it.minThreshold }
                appendLine("Stocks critiques (${lowStock.size}): ${lowStock.joinToString { "${it.name} (${it.quantity} ${it.unit})" }}")
                appendLine("Écritures comptables: ${st.finance.journalEntries.size}, Paiements: ${st.finance.payments.size}")
            }
            var finalReply = ""
            try {
                aiRepo.streamAssistantReply(prompt, contextSummary).collect { partial ->
                    finalReply = partial
                    _aiState.value = AiUiState.Streaming(partial)
                }
                _aiState.value = AiUiState.Success(finalReply)
                if (st.activeTenantId.isNotBlank()) {
                    opsRepo.logAiInteraction(
                        tenantId = st.activeTenantId,
                        agencyId = st.activeAgencyId,
                        uid = uid,
                        memberUids = st.memberUids,
                        featureCode = featureCode,
                        promptSummary = prompt.take(350),
                        responseSummary = finalReply.take(1900),
                        humanValidated = false
                    )
                }
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Erreur lors de l'analyse IA")
            }
        }
    }

    fun scanLabelImageWithAi(
        bitmap: Bitmap,
        onDetected: (code: String, note: String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!requirePermission(AppPermission.USE_AI_ASSISTANT)) {
            onError("Accès IA désactivé pour votre rôle par le Super-Admin.")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val result = aiRepo.extractCodeFromLabelImage(bitmap)
            _busy.value = false
            result.onSuccess { (code, note) ->
                onDetected(code, note)
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Code illisible sur la photo.")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiUiState.Idle
    }
}
