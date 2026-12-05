package com.example.core.navigation

import com.example.core.model.AppPermission
import com.example.core.model.FeatureModule

enum class ScreenGroup(val number: Int, val code: String, val titleFr: String) {
    G01_AUTH(1, "01", "Authentification et sécurité"),
    G02_COMPANY(2, "02", "Entreprise et agences"),
    G03_DASHBOARDS(3, "03", "Tableaux de bord par rôle"),
    G04_CUSTOMERS(4, "04", "Clients et CRM"),
    G05_CATALOG(5, "05", "Catalogue et tarification"),
    G06_ORDERS(6, "06", "Commandes, photos et identification"),
    G07_PRINTING(7, "07", "Impression et documents"),
    G08_WORKSHOP(8, "08", "Atelier et production"),
    G09_DELIVERY(9, "09", "Retrait et livraison"),
    G10_CASH(10, "10", "Caisse et paiements"),
    G11_ACCOUNTING(11, "11", "Comptabilité SYSCOHADA"),
    G12_INVENTORY(12, "12", "Stocks et achats"),
    G13_STAFF(13, "13", "Personnel et équipements"),
    G14_REPORTS(14, "14", "Rapports"),
    G15_PORTAL(15, "15", "Notifications et portail client"),
    G16_AI(16, "16", "Intelligence artificielle"),
    G17_ADMIN(17, "17", "Administration et fiabilité")
}

enum class ScreenId(
    val code: String,
    val namedRoute: String,
    val titleFr: String,
    val group: ScreenGroup,
    val module: FeatureModule,
    val requiredPermission: AppPermission? = null
) {
    // 01 — Authentification et sécurité (E001-E014)
    E001("E001", "auth_splash", "Démarrage", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E002("E002", "auth_welcome", "Bienvenue", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E003("E003", "auth_login", "Connexion", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E004("E004", "auth_otp", "Vérification OTP", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E005("E005", "auth_forgot_password", "Mot de passe oublié", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E006("E006", "auth_reset_password", "Réinitialisation", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E007("E007", "auth_verify_email", "Vérification email", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E008("E008", "auth_biometric_lock", "Biométrie et verrouillage", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E009("E009", "auth_sessions", "Sessions et appareils", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E010("E010", "auth_profile", "Profil utilisateur", ScreenGroup.G01_AUTH, FeatureModule.M01),
    E011("E011", "auth_staff_invite", "Invitation personnel", ScreenGroup.G01_AUTH, FeatureModule.M01, AppPermission.MANAGE_STAFF_RBAC),
    E012("E012", "auth_roles_permissions", "Rôles et permissions", ScreenGroup.G01_AUTH, FeatureModule.M01, AppPermission.MANAGE_STAFF_RBAC),
    E013("E013", "auth_access_log", "Journal des accès", ScreenGroup.G01_AUTH, FeatureModule.M01, AppPermission.VIEW_AUDIT_LOG),
    E014("E014", "auth_access_denied", "Accès refusé", ScreenGroup.G01_AUTH, FeatureModule.M01),

    // 02 — Entreprise et agences (E015-E024)
    E015("E015", "company_create", "Création entreprise", ScreenGroup.G02_COMPANY, FeatureModule.M02),
    E016("E016", "company_identity", "Identité commerciale", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_TENANT_SETTINGS),
    E017("E017", "company_agencies", "Liste agences", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_AGENCIES),
    E018("E018", "company_agency_detail", "Fiche agence", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_AGENCIES),
    E019("E019", "company_hours_holidays", "Horaires et jours fériés", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_AGENCIES),
    E020("E020", "company_commercial_params", "Paramètres commerciaux", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_TENANT_SETTINGS),
    E021("E021", "company_inter_agency_transfer", "Transfert inter-agences", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.WORKSHOP_TRANSITION),
    E022("E022", "company_subscription", "Abonnement entreprise", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_TENANT_SETTINGS),
    E023("E023", "company_active_modules", "Modules actifs", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_TENANT_SETTINGS),
    E024("E024", "company_export_archive", "Export et archivage entreprise", ScreenGroup.G02_COMPANY, FeatureModule.M02, AppPermission.MANAGE_TENANT_SETTINGS),

    // 03 — Tableaux de bord par rôle (E025-E035)
    E025("E025", "dash_owner", "Accueil propriétaire", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E026("E026", "dash_agency_manager", "Accueil responsable agence", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E027("E027", "dash_receptionist", "Accueil réceptionniste", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E028("E028", "dash_cashier", "Accueil caissier", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E029("E029", "dash_workshop", "Accueil atelier", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E030("E030", "dash_accountant", "Accueil comptable", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E031("E031", "dash_stock", "Accueil stock", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E032("E032", "dash_driver", "Accueil livreur", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E033("E033", "dash_client", "Accueil client", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E034("E034", "dash_auditor", "Accueil auditeur", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14),
    E035("E035", "dash_super_admin", "Accueil administration", ScreenGroup.G03_DASHBOARDS, FeatureModule.M14, AppPermission.MANAGE_SUPER_ADMIN),

    // 04 — Clients et CRM (E036-E045)
    E036("E036", "customers_list", "Liste clients", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E037("E037", "customers_new", "Nouveau client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E038("E038", "customers_detail", "Fiche client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E039("E039", "customers_edit", "Modification client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E040("E040", "customers_duplicates", "Doublons clients", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MERGE_CUSTOMERS),
    E041("E041", "customers_order_history", "Historique commandes client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E042("E042", "customers_payment_history", "Historique paiements client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E043("E043", "customers_receivables", "Créances client", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.COLLECT_PAYMENT),
    E044("E044", "customers_loyalty_prefs", "Fidélité et préférences", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),
    E045("E045", "customers_import_export", "Import et export clients", ScreenGroup.G04_CUSTOMERS, FeatureModule.M03, AppPermission.MANAGE_CUSTOMERS),

    // 05 — Catalogue et tarification (E046-E051)
    E046("E046", "catalog_services", "Catalogue services", ScreenGroup.G05_CATALOG, FeatureModule.M04),
    E047("E047", "catalog_categories", "Catégories articles", ScreenGroup.G05_CATALOG, FeatureModule.M04),
    E048("E048", "catalog_service_detail", "Fiche service", ScreenGroup.G05_CATALOG, FeatureModule.M04),
    E049("E049", "catalog_pricing_grid", "Grille tarifaire", ScreenGroup.G05_CATALOG, FeatureModule.M04),
    E050("E050", "catalog_supplements_discounts", "Suppléments et remises", ScreenGroup.G05_CATALOG, FeatureModule.M04),
    E051("E051", "catalog_quotes", "Devis", ScreenGroup.G05_CATALOG, FeatureModule.M04, AppPermission.CREATE_ORDER),

    // 06 — Commandes, photos et identification (E052-E071)
    E052("E052", "orders_list", "Liste commandes", ScreenGroup.G06_ORDERS, FeatureModule.M05),
    E053("E053", "orders_pick_customer", "Choix client commande", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E054("E054", "orders_draft", "Comptoir • Nouvelle commande", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E055("E055", "orders_select_articles", "Sélection articles", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E056("E056", "orders_config_article", "Configuration article", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E057("E057", "orders_weighing", "Pesée linge", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E058("E058", "orders_photo_capture", "Capture photo", ScreenGroup.G06_ORDERS, FeatureModule.M06, AppPermission.CREATE_ORDER),
    E059("E059", "orders_garment_gallery", "Galerie vêtement", ScreenGroup.G06_ORDERS, FeatureModule.M06),
    E060("E060", "orders_initial_inspection", "Inspection initiale", ScreenGroup.G06_ORDERS, FeatureModule.M06, AppPermission.CREATE_ORDER),
    E061("E061", "orders_piece_identification", "Identification pièce", ScreenGroup.G06_ORDERS, FeatureModule.M06),
    E062("E062", "orders_summary", "Récapitulatif commande", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E063("E063", "orders_deposit_payment", "Acompte et paiement dépôt", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E064("E064", "orders_confirmation", "Confirmation dépôt", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E065("E065", "orders_detail", "Détail commande", ScreenGroup.G06_ORDERS, FeatureModule.M05),
    E066("E066", "orders_edit", "Modification commande", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E067("E067", "orders_cancel", "Annulation commande", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CANCEL_ORDER),
    E068("E068", "orders_saved_drafts", "Brouillons enregistrés", ScreenGroup.G06_ORDERS, FeatureModule.M05, AppPermission.CREATE_ORDER),
    E069("E069", "orders_urgent_overdue", "Commandes urgentes et retards", ScreenGroup.G06_ORDERS, FeatureModule.M05),
    E070("E070", "orders_universal_scanner", "Scanner universel", ScreenGroup.G06_ORDERS, FeatureModule.M06),
    E071("E071", "orders_garment_sheet", "Fiche individuelle vêtement", ScreenGroup.G06_ORDERS, FeatureModule.M06),

    // 07 — Impression et documents (E072-E080)
    E072("E072", "printers_list", "Imprimantes", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E073("E073", "printers_config", "Configuration imprimante", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E074("E074", "printers_test", "Test impression", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E075("E075", "printers_preview_receipt", "Aperçu reçu", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E076("E076", "printers_preview_invoice", "Aperçu facture", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E077("E077", "printers_preview_label", "Aperçu étiquette", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E078("E078", "printers_batch", "Impression en lot", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E079("E079", "printers_queue", "File d'impression", ScreenGroup.G07_PRINTING, FeatureModule.M07),
    E080("E080", "printers_history", "Historique documents", ScreenGroup.G07_PRINTING, FeatureModule.M07),

    // 08 — Atelier et production (E081-E093)
    E081("E081", "workshop_kanban", "Kanban atelier", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E082("E082", "workshop_sorting", "File de tri", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E083("E083", "workshop_wash_batches", "Lots lavage", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E084("E084", "workshop_wash_sheet", "Fiche lavage", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E085("E085", "workshop_dry_clean", "Nettoyage à sec", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E086("E086", "workshop_drying", "Séchage", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E087("E087", "workshop_pressing", "Repassage", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E088("E088", "workshop_qc", "Contrôle qualité", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.QUALITY_CONTROL),
    E089("E089", "workshop_rework", "Reprise traitement", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.QUALITY_CONTROL),
    E090("E090", "workshop_packing", "Emballage", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E091("E091", "workshop_racking", "Rangement", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E092("E092", "workshop_incidents", "Incidents atelier", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),
    E093("E093", "workshop_planning", "Planning atelier", ScreenGroup.G08_WORKSHOP, FeatureModule.M08, AppPermission.WORKSHOP_TRANSITION),

    // 09 — Retrait et livraison (E094-E101)
    E094("E094", "delivery_ready_pickup", "Prêts à retirer", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E095("E095", "delivery_counter_pickup", "Retrait comptoir", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E096("E096", "delivery_partial_pickup", "Retrait partiel", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E097("E097", "delivery_handover_proof", "Preuve de remise", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E098("E098", "delivery_requests", "Demandes livraison", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E099("E099", "delivery_routes", "Tournées livraison", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E100("E100", "delivery_detail", "Détail livraison", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),
    E101("E101", "delivery_failure", "Échec livraison", ScreenGroup.G09_DELIVERY, FeatureModule.M09, AppPermission.DELIVER_ORDER),

    // 10 — Caisse et paiements (E102-E111)
    E102("E102", "cash_open_session", "Ouverture caisse", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.MANAGE_CASH_SESSION),
    E103("E103", "cash_active_session", "Caisse active", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.MANAGE_CASH_SESSION),
    E104("E104", "cash_collect", "Encaissement", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.COLLECT_PAYMENT),
    E105("E105", "cash_split_payment", "Paiement mixte", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.COLLECT_PAYMENT),
    E106("E106", "cash_mobile_money", "Paiement Mobile Money", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.COLLECT_PAYMENT),
    E107("E107", "cash_transactions", "Historique transactions", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.COLLECT_PAYMENT),
    E108("E108", "cash_refund", "Remboursement", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.REFUND_PAYMENT),
    E109("E109", "cash_in_out", "Entrées et sorties caisse", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.MANAGE_CASH_SESSION),
    E110("E110", "cash_close_session", "Clôture caisse", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.MANAGE_CASH_SESSION),
    E111("E111", "cash_reconciliation", "Rapprochement paiements", ScreenGroup.G10_CASH, FeatureModule.M10, AppPermission.VIEW_ACCOUNTING),

    // 11 — Comptabilité SYSCOHADA (E112-E124)
    E112("E112", "acct_chart", "Plan comptable", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E113("E113", "acct_journals", "Journaux comptables", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E114("E114", "acct_new_entry", "Saisie écriture", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.POST_JOURNAL_ENTRY),
    E115("E115", "acct_entry_detail", "Détail écriture", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E116("E116", "acct_general_ledger", "Grand livre", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E117("E117", "acct_trial_balance", "Balance générale", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E118("E118", "acct_ar_ap", "Créances et dettes", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E119("E119", "acct_expenses", "Charges et dépenses", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.POST_JOURNAL_ENTRY),
    E120("E120", "acct_fixed_assets", "Immobilisations", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E121("E121", "acct_balance_sheet", "Bilan", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E122("E122", "acct_income_statement", "Compte de résultat", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),
    E123("E123", "acct_period_close", "Clôture comptable", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.CLOSE_ACCOUNTING_PERIOD),
    E124("E124", "acct_tax_exports", "Fiscalité et exports", ScreenGroup.G11_ACCOUNTING, FeatureModule.M11, AppPermission.VIEW_ACCOUNTING),

    // 12 — Stocks et achats (E125-E132)
    E125("E125", "stock_consumables", "Stock consommables", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E126("E126", "stock_product_detail", "Fiche produit stock", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E127("E127", "stock_movement", "Mouvement stock", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E128("E128", "stock_inventory_count", "Inventaire", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E129("E129", "stock_suppliers", "Fournisseurs", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E130("E130", "stock_purchase_order", "Commande fournisseur", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E131("E131", "stock_purchase_receipt", "Réception achat", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),
    E132("E132", "stock_alerts", "Alertes stock", ScreenGroup.G12_INVENTORY, FeatureModule.M12, AppPermission.MANAGE_STOCK),

    // 13 — Personnel et équipements (E133-E139)
    E133("E133", "staff_list", "Liste personnel", ScreenGroup.G13_STAFF, FeatureModule.M13, AppPermission.MANAGE_STAFF_RBAC),
    E134("E134", "staff_detail", "Fiche employé", ScreenGroup.G13_STAFF, FeatureModule.M13, AppPermission.MANAGE_STAFF_RBAC),
    E135("E135", "staff_schedule", "Planning personnel", ScreenGroup.G13_STAFF, FeatureModule.M13),
    E136("E136", "staff_attendance", "Pointage", ScreenGroup.G13_STAFF, FeatureModule.M13),
    E137("E137", "staff_performance", "Performance équipe", ScreenGroup.G13_STAFF, FeatureModule.M13, AppPermission.VIEW_REPORTS),
    E138("E138", "staff_equipment", "Équipements", ScreenGroup.G13_STAFF, FeatureModule.M13, AppPermission.MANAGE_MACHINES),
    E139("E139", "staff_maintenance", "Maintenance", ScreenGroup.G13_STAFF, FeatureModule.M13, AppPermission.MANAGE_MACHINES),

    // 14 — Rapports (E140-E144)
    E140("E140", "reports_sales", "Rapports ventes", ScreenGroup.G14_REPORTS, FeatureModule.M14, AppPermission.VIEW_REPORTS),
    E141("E141", "reports_production", "Rapports production", ScreenGroup.G14_REPORTS, FeatureModule.M14, AppPermission.VIEW_REPORTS),
    E142("E142", "reports_customers", "Rapports clients", ScreenGroup.G14_REPORTS, FeatureModule.M14, AppPermission.VIEW_REPORTS),
    E143("E143", "reports_profitability", "Rentabilité", ScreenGroup.G14_REPORTS, FeatureModule.M14, AppPermission.VIEW_REPORTS),
    E144("E144", "reports_multi_agency", "Rapports multi-agences", ScreenGroup.G14_REPORTS, FeatureModule.M14, AppPermission.VIEW_REPORTS),

    // 15 — Notifications et portail client (E145-E152)
    E145("E145", "portal_notifications", "Notifications", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E146("E146", "portal_notif_prefs", "Préférences notifications", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E147("E147", "portal_msg_templates", "Modèles messages", ScreenGroup.G15_PORTAL, FeatureModule.M15, AppPermission.MANAGE_TENANT_SETTINGS),
    E148("E148", "portal_send_history", "Historique envois", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E149("E149", "portal_client_orders", "Portail client commandes", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E150("E150", "portal_client_detail", "Portail client détail", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E151("E151", "portal_client_payment", "Portail client paiement", ScreenGroup.G15_PORTAL, FeatureModule.M15),
    E152("E152", "portal_client_claim", "Réclamation client", ScreenGroup.G15_PORTAL, FeatureModule.M15),

    // 16 — Intelligence artificielle (E153-E157)
    E153("E153", "ai_assistant", "Assistant IA", ScreenGroup.G16_AI, FeatureModule.M16, AppPermission.USE_AI_ASSISTANT),
    E154("E154", "ai_garment_recognition", "Reconnaissance vêtement", ScreenGroup.G16_AI, FeatureModule.M16, AppPermission.USE_AI_ASSISTANT),
    E155("E155", "ai_anomaly_analysis", "Analyse anomalies", ScreenGroup.G16_AI, FeatureModule.M16, AppPermission.USE_AI_ASSISTANT),
    E156("E156", "ai_forecasts", "Prévisions et recommandations", ScreenGroup.G16_AI, FeatureModule.M16, AppPermission.USE_AI_ASSISTANT),
    E157("E157", "ai_settings", "Paramètres IA", ScreenGroup.G16_AI, FeatureModule.M16, AppPermission.MANAGE_TENANT_SETTINGS),

    // 17 — Super-administration et fiabilité (E158-E170)
    E158("E158", "admin_saas_tenants", "Entreprises", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_SUPER_ADMIN),
    E159("E159", "admin_saas_tenant_detail", "Détail entreprise", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_SUPER_ADMIN),
    E160("E160", "admin_saas_plans", "Offres et abonnements", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_SUPER_ADMIN),
    E161("E161", "admin_saas_billing", "Facturation", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_SUPER_ADMIN),
    E162("E162", "admin_tech_incidents", "Incidents techniques", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_SUPER_ADMIN),
    E163("E163", "admin_global_audit", "Audit global", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.VIEW_AUDIT_LOG),
    E164("E164", "admin_sync_queue", "Synchronisation", ScreenGroup.G17_ADMIN, FeatureModule.M17),
    E165("E165", "admin_conflict_resolution", "Résolution conflits", ScreenGroup.G17_ADMIN, FeatureModule.M17),
    E166("E166", "admin_app_settings", "Paramètres application", ScreenGroup.G17_ADMIN, FeatureModule.M17),
    E167("E167", "admin_backups_restore", "Sauvegardes et restauration", ScreenGroup.G17_ADMIN, FeatureModule.M17, AppPermission.MANAGE_TENANT_SETTINGS),
    E168("E168", "admin_privacy_data", "Confidentialité et données", ScreenGroup.G17_ADMIN, FeatureModule.M17),
    E169("E169", "admin_help_support", "Aide et support", ScreenGroup.G17_ADMIN, FeatureModule.M17),
    E170("E170", "admin_error_maintenance", "Erreur et maintenance", ScreenGroup.G17_ADMIN, FeatureModule.M17);

    companion object {
        fun fromCode(code: String?): ScreenId? = entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
        fun fromNamedRoute(route: String?): ScreenId? = entries.firstOrNull { it.namedRoute == route }
        fun byGroup(group: ScreenGroup): List<ScreenId> = entries.filter { it.group == group }
    }
}
