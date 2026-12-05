package com.example

import com.example.core.accounting.JournalLineInput
import com.example.core.accounting.SyscohadaEngine
import com.example.core.design.CatalogVisuals
import com.example.core.design.GarmentGalleryCategory
import com.example.core.design.GarmentGalleryRegistry
import com.example.core.model.Account
import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule
import com.example.core.model.FeatureRegistry
import com.example.core.model.JournalEntry
import com.example.core.model.Membership
import com.example.core.model.Order
import com.example.core.model.OrderStatus
import com.example.core.model.RoleAccessPolicy
import com.example.core.model.Tenant
import com.example.core.model.UserRole
import com.example.core.navigation.PressingRoutes
import com.example.core.navigation.ScreenGroup
import com.example.core.navigation.ScreenId
import com.example.core.network.OrderLineDraftInput
import com.example.core.security.RbacGuard
import com.example.ui.PressingCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PressingBusinessLogicTest {

    @Test
    fun `order totals calculate 3x200 + 2x250 = 1100 FCFA with 500 acompte leaving 600`() {
        val lines = listOf(
            OrderLineDraftInput(
                catalogItemId = "cat_tshirt",
                articleName = "T-shirt",
                serviceType = "LAVAGE_REPASSAGE",
                quantity = 3L,
                unitPriceXof = 200L,
                supplementsXof = 0L
            ),
            OrderLineDraftInput(
                catalogItemId = "cat_jeans",
                articleName = "Jeans",
                serviceType = "LAVAGE_REPASSAGE",
                quantity = 2L,
                unitPriceXof = 250L,
                supplementsXof = 0L
            )
        )
        val totals = PressingCalculations.calculateOrderTotals(
            lines = lines,
            discountXof = 0L,
            taxRatePercent = 0.0,
            deliveryFeeXof = 0L,
            paidXof = 500L
        )
        assertEquals(1100L, totals.subtotalXof)
        assertEquals(1100L, totals.totalXof)
        assertEquals(500L, totals.paidXof)
        assertEquals(600L, totals.balanceXof)
        assertEquals(5L, totals.itemCount)
    }

    @Test
    fun `dashboard KPIs start strictly at zero when there are no orders`() {
        val kpis = PressingCalculations.computeDashboardKpis(emptyList(), emptyList(), nowMs = 1_700_000_000_000L)
        assertEquals(0L, kpis.todayRevenueXof)
        assertEquals(0, kpis.todayOrdersCount)
        assertEquals(0, kpis.inTreatmentCount)
        assertEquals(0, kpis.readyCount)
        assertEquals(0, kpis.overdueCount)
    }

    @Test
    fun `dashboard KPIs compute real counts from orders`() {
        val now = 1_700_000_000_000L
        val orders = listOf(
            Order(id = "1", number = "PP-0001", status = OrderStatus.VALIDEE.name, totalXof = 1100L, paidXof = 500L, promisedAtEpochMs = now - 60_000L),
            Order(id = "2", number = "PP-0002", status = OrderStatus.PRETE.name, totalXof = 2500L, paidXof = 2500L, promisedAtEpochMs = now + 3_600_000L),
            Order(id = "3", number = "PP-0003", status = OrderStatus.ANNULEE.name, totalXof = 5000L, paidXof = 0L)
        )
        val kpis = PressingCalculations.computeDashboardKpis(orders, emptyList(), nowMs = now)
        assertEquals(3600L, kpis.todayRevenueXof)
        assertEquals(2, kpis.todayOrdersCount)
        assertEquals(1, kpis.inTreatmentCount)
        assertEquals(1, kpis.readyCount)
        assertEquals(1, kpis.overdueCount)
    }

    @Test
    fun `syscohada double entry validates balance and computes statements`() {
        val saleLines = SyscohadaEngine.buildSaleRecognitionLines(
            totalXof = 1100L,
            taxXof = 0L,
            paidXof = 500L,
            paymentMethodCode = "ESPECES"
        )
        val (debit, credit) = SyscohadaEngine.buildBalancedEntryLines(saleLines)
        assertEquals(1100L, debit)
        assertEquals(1100L, credit)

        val accounts = SyscohadaEngine.defaultAccounts.map {
            Account(code = it.code, label = it.label, accountType = it.type)
        }
        val entry = JournalEntry(
            id = "je_1",
            journalType = "VENTES",
            status = "VALIDE",
            totalDebitXof = debit,
            totalCreditXof = credit,
            linesSummary = SyscohadaEngine.formatLinesSummary(saleLines)
        )
        val tb = SyscohadaEngine.computeTrialBalance(accounts, listOf(entry))
        val fs = SyscohadaEngine.computeFinancialStatements(tb)
        assertEquals(1100L, fs.totalRevenueXof)
        assertEquals(500L, fs.cashTreasuryXof)
        assertEquals(600L, fs.customerReceivablesXof)

        val reversed = SyscohadaEngine.buildReversalLines(entry)
        val (rd, rc) = SyscohadaEngine.buildBalancedEntryLines(reversed)
        assertEquals(1100L, rd)
        assertEquals(1100L, rc)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `syscohada rejects unbalanced journal entry`() {
        SyscohadaEngine.buildBalancedEntryLines(
            listOf(
                JournalLineInput("571", "Caisse", debitXof = 1000L),
                JournalLineInput("706", "Ventes", creditXof = 900L)
            )
        )
    }

    @Test
    fun `rbac enforces all 15 roles and feature registry covers all 318 features`() {
        assertEquals(15, UserRole.entries.size)
        assertTrue(RbacGuard.hasPermission(UserRole.OWNER, AppPermission.MANAGE_TENANT_SETTINGS))
        assertFalse(RbacGuard.hasPermission(UserRole.RECEPTIONIST, AppPermission.CANCEL_ORDER))
        assertFalse(RbacGuard.hasPermission(UserRole.CLIENT, AppPermission.CREATE_ORDER))
        assertTrue(RbacGuard.hasPermission(UserRole.ACCOUNTANT, AppPermission.POST_JOURNAL_ENTRY))
        assertEquals(10, RbacGuard.maxDiscountPercent(UserRole.RECEPTIONIST))
        assertEquals(50, RbacGuard.maxDiscountPercent(UserRole.OWNER))

        assertEquals(17, FeatureModule.entries.size)
        assertEquals(318, FeatureRegistry.allFeatures.size)
        assertEquals("F001", FeatureRegistry.allFeatures.first().code)
        assertEquals("F318", FeatureRegistry.allFeatures.last().code)
        assertEquals(318, FeatureRegistry.allFeatures.map { it.code }.distinct().size)
    }

    @Test
    fun `multi-agency membership and order helpers enforce tenant and agency boundaries`() {
        val activeTenant = Tenant(id = "ten_1", name = "Pressing Étoile", status = "ACTIVE")
        val suspendedTenant = Tenant(id = "ten_2", name = "Ancien Pressing", status = "SUSPENDED")
        assertTrue(activeTenant.canOperate())
        assertFalse(suspendedTenant.canOperate())

        val ownerMembership = Membership(
            tenantId = "ten_1",
            uid = "u_owner",
            roleId = UserRole.OWNER.name,
            agencyIds = listOf("ag_cocody"),
            active = true
        )
        assertTrue(ownerMembership.hasAgencyAccess("ag_cocody"))
        assertTrue(ownerMembership.hasAgencyAccess("ag_plateau"))

        val cashierMembership = Membership(
            tenantId = "ten_1",
            uid = "u_cash",
            roleId = UserRole.CASHIER.name,
            agencyIds = listOf("ag_cocody"),
            active = true
        )
        assertTrue(cashierMembership.hasAgencyAccess("ag_cocody"))
        assertFalse(cashierMembership.hasAgencyAccess("ag_plateau"))

        val revokedMembership = cashierMembership.copy(active = false)
        assertFalse(revokedMembership.hasAgencyAccess("ag_cocody"))

        val readyOrder = Order(id = "ord_1", status = OrderStatus.PRETE.name, totalXof = 1000L, paidXof = 1000L, balanceXof = 0L)
        val partialOrder = Order(id = "ord_2", status = OrderStatus.EN_TRAITEMENT.name, totalXof = 1000L, paidXof = 500L, balanceXof = 500L)
        assertTrue(readyOrder.isReadyForPickup())
        assertTrue(readyOrder.isSettled())
        assertFalse(partialOrder.isReadyForPickup())
        assertFalse(partialOrder.isSettled())
    }

    @Test
    fun `all 170 screens and 318 features are uniquely registered and traceable`() {
        assertEquals(17, ScreenGroup.entries.size)
        assertEquals(170, ScreenId.entries.size)
        assertEquals("E001", ScreenId.entries.first().code)
        assertEquals("E170", ScreenId.entries.last().code)
        assertEquals(170, ScreenId.entries.map { it.code }.distinct().size)
        assertEquals(170, ScreenId.entries.map { it.namedRoute }.distinct().size)

        FeatureRegistry.allFeatures.forEach { feature ->
            assertTrue("Feature ${feature.code} must link at least one screen", feature.screenIds.isNotEmpty())
            assertTrue(feature.primaryScreenId in ScreenId.entries)
        }

        // Every role resolves to a valid dedicated dashboard screen E025-E035
        UserRole.entries.forEach { role ->
            val dash = PressingRoutes.dashboardScreenForRole(role)
            assertEquals(ScreenGroup.G03_DASHBOARDS, dash.group)
        }
    }

    @Test
    fun `catalog visuals map garment categories to valid studio drawable resources`() {
        val samplePairs = listOf(
            "Chemise" to "Hauts",
            "Pantalon" to "Bas",
            "Costume 2 pièces" to "Costumes",
            "Robe de soirée" to "Robes",
            "Boubou brodé" to "Tenues traditionnelles",
            "Couette" to "Linge de maison"
        )
        val mapped = samplePairs.map { (name, category) ->
            CatalogVisuals.drawableForGarment(name, category)
        }
        assertTrue(mapped.all { it != 0 })
        // Distinct categories map to multiple distinct studio photos
        assertTrue(mapped.distinct().size >= 5)
    }

    @Test
    fun `super-admin role policies strictly override permissions, modules, discounts, suspension, and dashboard isolation`() {
        val defaultRec = RbacGuard.defaultPolicyFor(UserRole.RECEPTIONIST)
        val restrictedRec = defaultRec.copy(
            permissions = defaultRec.permissions.filterNot { it == AppPermission.CREATE_ORDER.name },
            allowedModules = defaultRec.allowedModules.filterNot { it == FeatureModule.M10.code },
            maxDiscountPercent = 3L,
            strictDashboardIsolation = true
        )
        val customPolicies = mapOf(UserRole.RECEPTIONIST to restrictedRec)

        // Revoked permission & module are strictly blocked
        assertFalse(RbacGuard.hasPermission(UserRole.RECEPTIONIST, AppPermission.CREATE_ORDER, customPolicies))
        assertTrue(RbacGuard.hasPermission(UserRole.RECEPTIONIST, AppPermission.MANAGE_CUSTOMERS, customPolicies))
        assertFalse(RbacGuard.hasModuleAccess(UserRole.RECEPTIONIST, FeatureModule.M10.code, customPolicies))
        assertEquals(3, RbacGuard.maxDiscountPercent(UserRole.RECEPTIONIST, customPolicies))

        // Screen route gate honors revoked permission & strict dashboard isolation
        assertFalse(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E055, customPolicies))
        assertTrue(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E027, customPolicies))
        assertFalse(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E025, customPolicies))
        assertFalse(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E030, customPolicies))
        assertFalse(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E035, customPolicies))

        // Suspending a role revokes all permissions and blocks operational screens
        val suspendedPolicies = mapOf(UserRole.RECEPTIONIST to defaultRec.copy(enabled = false))
        assertFalse(RbacGuard.isRoleEnabled(UserRole.RECEPTIONIST, suspendedPolicies))
        assertFalse(RbacGuard.hasPermission(UserRole.RECEPTIONIST, AppPermission.MANAGE_CUSTOMERS, suspendedPolicies))
        assertFalse(PressingRoutes.isAuthorizedForScreen(UserRole.RECEPTIONIST, ScreenId.E027, suspendedPolicies))

        // SUPER_ADMIN remains immutable even if a restrictive policy were passed
        val attemptedSuperRestriction = mapOf(
            UserRole.SUPER_ADMIN to RoleAccessPolicy(
                roleId = UserRole.SUPER_ADMIN.name,
                enabled = false,
                permissions = emptyList(),
                allowedModules = emptyList(),
                maxDiscountPercent = 0L
            )
        )
        assertTrue(RbacGuard.isRoleEnabled(UserRole.SUPER_ADMIN, attemptedSuperRestriction))
        assertTrue(RbacGuard.hasPermission(UserRole.SUPER_ADMIN, AppPermission.MANAGE_SUPER_ADMIN, attemptedSuperRestriction))
        assertTrue(PressingRoutes.isAuthorizedForScreen(UserRole.SUPER_ADMIN, ScreenId.E035, attemptedSuperRestriction))

        // Non-Super-Admin roles can never assign SUPER_ADMIN; only SUPER_ADMIN can
        assertFalse(UserRole.SUPER_ADMIN in RbacGuard.assignableRolesFor(UserRole.OWNER))
        assertFalse(UserRole.SUPER_ADMIN in RbacGuard.assignableRolesFor(UserRole.ADMIN))
        assertFalse(UserRole.OWNER in RbacGuard.assignableRolesFor(UserRole.ADMIN))
        assertTrue(UserRole.SUPER_ADMIN in RbacGuard.assignableRolesFor(UserRole.SUPER_ADMIN))
        assertFalse(RbacGuard.hasPermission(UserRole.OWNER, AppPermission.MANAGE_SUPER_ADMIN, customPolicies))
    }

    @Test
    fun `built-in garment gallery provides 216 unique models across 12 categories with search and smart match`() {
        assertTrue(GarmentGalleryRegistry.allAssets.size >= 200)
        assertEquals(216, GarmentGalleryRegistry.allAssets.size)
        assertEquals(12, GarmentGalleryCategory.entries.size)
        assertEquals(216, GarmentGalleryRegistry.allAssets.map { it.id }.distinct().size)

        // Every category has 18 distinct garment models
        GarmentGalleryCategory.entries.forEach { cat ->
            val inCat = GarmentGalleryRegistry.byCategory(cat)
            assertEquals("Category ${cat.labelFr} should have 18 items", 18, inCat.size)
            assertTrue(inCat.all { it.suggestedWashPriceXof > 0L && it.labelFr.isNotBlank() })
        }

        // Lookup by ID and keyword search
        val boubou = GarmentGalleryRegistry.byId("trad_boubou_blanc_or")
        assertTrue(boubou != null && boubou.category == GarmentGalleryCategory.TRADITIONNEL)

        val boubouMatches = GarmentGalleryRegistry.search("boubou")
        assertTrue(boubouMatches.any { it.id == "trad_boubou_blanc_or" })

        val couetteMatches = GarmentGalleryRegistry.search("couette", GarmentGalleryCategory.MAISON)
        assertTrue(couetteMatches.isNotEmpty())

        // Smart match resolves natural French garment names into matching gallery models
        assertEquals(GarmentGalleryCategory.TRADITIONNEL, GarmentGalleryRegistry.smartMatch("Boubou brodé", "Traditionnel").category)
        assertEquals(GarmentGalleryCategory.COSTUMES, GarmentGalleryRegistry.smartMatch("Costume 3 pièces", "Costumes").category)
    }
}


