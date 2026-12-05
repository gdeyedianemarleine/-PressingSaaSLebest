package com.example.core.model

enum class UserRole(
    val labelFr: String,
    val level: Int,
    val shortLabelFr: String = labelFr,
    val missionSummaryFr: String = ""
) {
    SUPER_ADMIN(
        labelFr = "Administrateur général",
        level = 100,
        shortLabelFr = "Super-Admin",
        missionSummaryFr = "Gouvernance SaaS globale, plans, droits RBAC stricts et contrôle multi-pressings."
    ),
    OWNER(
        labelFr = "Propriétaire du pressing",
        level = 95,
        shortLabelFr = "Propriétaire",
        missionSummaryFr = "Pilotage financier, agences, catalogue, marges et supervision complète du pressing."
    ),
    ADMIN(
        labelFr = "Administrateur",
        level = 90,
        shortLabelFr = "Admin",
        missionSummaryFr = "Administration opérationnelle, paramètres, équipes, tarifs et suivi des agences."
    ),
    AGENCY_MANAGER(
        labelFr = "Responsable d'agence",
        level = 80,
        shortLabelFr = "Resp. Agence",
        missionSummaryFr = "Supervision quotidienne de l'agence, délais, équipe, caisse et incidents atelier."
    ),
    ACCOUNTANT(
        labelFr = "Comptable",
        level = 70,
        shortLabelFr = "Comptable",
        missionSummaryFr = "Comptabilité SYSCOHADA, journaux, balance, rapprochement et clôtures mensuelles."
    ),
    AUDITOR(
        labelFr = "Auditeur",
        level = 65,
        shortLabelFr = "Auditeur",
        missionSummaryFr = "Contrôle interne en lecture seule, traçabilité des actions et intégrité comptable."
    ),
    STOCK_MANAGER(
        labelFr = "Gestionnaire de stock",
        level = 60,
        shortLabelFr = "Stock",
        missionSummaryFr = "Consommables, seuils critiques, entrées/sorties, fournisseurs et bons de commande."
    ),
    QUALITY_CONTROLLER(
        labelFr = "Contrôleur qualité",
        level = 55,
        shortLabelFr = "Qualité",
        missionSummaryFr = "Inspection finale des pièces, validation qualité, reprises et gestion des incidents."
    ),
    CASHIER(
        labelFr = "Caissier",
        level = 50,
        shortLabelFr = "Caissier",
        missionSummaryFr = "Encaissements espèces & Mobile Money, ouverture/clôture de caisse et remises contrôlées."
    ),
    RECEPTIONIST(
        labelFr = "Réceptionniste",
        level = 50,
        shortLabelFr = "Réception",
        missionSummaryFr = "Accueil clients, prise de commande, étiquetage, encaissement et retrait comptoir."
    ),
    SORTER(
        labelFr = "Agent de tri",
        level = 40,
        shortLabelFr = "Tri",
        missionSummaryFr = "Réception atelier, contrôle initial des pièces, photos avant et tri par traitement."
    ),
    WASHER(
        labelFr = "Agent de lavage",
        level = 40,
        shortLabelFr = "Lavage",
        missionSummaryFr = "Lavage, nettoyage à sec, séchage, gestion des lots et suivi des machines."
    ),
    PRESSER(
        labelFr = "Agent de repassage",
        level = 40,
        shortLabelFr = "Repassage",
        missionSummaryFr = "Repassage finition, mise sur cintre, emballage et préparation au contrôle qualité."
    ),
    DRIVER(
        labelFr = "Livreur",
        level = 35,
        shortLabelFr = "Livreur",
        missionSummaryFr = "Tournées de collecte et livraison à domicile, preuves de remise et suivi client."
    ),
    CLIENT(
        labelFr = "Client",
        level = 10,
        shortLabelFr = "Client",
        missionSummaryFr = "Suivi personnel de ses commandes, historique, avis qualité et notifications."
    );

    val isEnterpriseWide: Boolean
        get() = this in setOf(SUPER_ADMIN, OWNER, ADMIN, ACCOUNTANT, AUDITOR)

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: RECEPTIONIST
    }
}

enum class AppPermission(
    val labelFr: String,
    val descriptionFr: String,
    val categoryFr: String
) {
    MANAGE_TENANT_SETTINGS(
        "Paramètres entreprise",
        "Modifier les informations légales, devise, TVA et délais du pressing.",
        "Administration & Sécurité"
    ),
    MANAGE_AGENCIES(
        "Gestion des agences",
        "Créer, modifier et activer/suspendre des agences.",
        "Administration & Sécurité"
    ),
    MANAGE_STAFF_RBAC(
        "Équipe & rôles agence",
        "Inviter des employés et attribuer des rôles non Super-Admin.",
        "Administration & Sécurité"
    ),
    MANAGE_CATALOG(
        "Catalogue & tarifs",
        "Créer ou modifier les articles, services et grilles tarifaires.",
        "Catalogue & Clients"
    ),
    CONFIRM_CATALOG(
        "Validation officielle catalogue",
        "Confirmer la grille tarifaire active pour les prises de commandes.",
        "Catalogue & Clients"
    ),
    MANAGE_CUSTOMERS(
        "Gestion clients (CRM)",
        "Créer et mettre à jour les fiches clients particuliers et pro.",
        "Catalogue & Clients"
    ),
    MERGE_CUSTOMERS(
        "Fusion de doublons clients",
        "Fusionner des comptes clients en double.",
        "Catalogue & Clients"
    ),
    CREATE_ORDER(
        "Créer des commandes",
        "Enregistrer des dépôts, ajouter des pièces et générer des tickets.",
        "Commandes & Opérations"
    ),
    CANCEL_ORDER(
        "Annuler une commande",
        "Annuler une commande validée avec motif obligatoire.",
        "Commandes & Opérations"
    ),
    APPLY_HIGH_DISCOUNT(
        "Remises commerciales élevées",
        "Appliquer des remises supérieures au seuil standard comptoir.",
        "Commandes & Opérations"
    ),
    WORKSHOP_TRANSITION(
        "Avancement atelier",
        "Faire progresser les vêtements (Tri, Lavage, Séchage, Repassage, Rangement).",
        "Atelier & Qualité"
    ),
    QUALITY_CONTROL(
        "Validation contrôle qualité",
        "Valider les pièces, déclencher une reprise ou bloquer un incident.",
        "Atelier & Qualité"
    ),
    DELIVER_ORDER(
        "Retrait & livraison client",
        "Remettre les pièces au comptoir ou clôturer une tournée de livraison.",
        "Commandes & Opérations"
    ),
    COLLECT_PAYMENT(
        "Encaisser un paiement",
        "Enregistrer des paiements espèces, Wave, Orange/MTN Money ou banque.",
        "Caisse & Finances"
    ),
    REFUND_PAYMENT(
        "Effectuer un remboursement",
        "Rembourser un paiement confirmé avec traçabilité comptable.",
        "Caisse & Finances"
    ),
    MANAGE_CASH_SESSION(
        "Ouvrir / clôturer la caisse",
        "Gérer les sessions de caisse, entrées/sorties et écarts de clôture.",
        "Caisse & Finances"
    ),
    VIEW_ACCOUNTING(
        "Consulter la comptabilité",
        "Accéder au plan comptable SYSCOHADA, journaux, balance et grand livre.",
        "Caisse & Finances"
    ),
    POST_JOURNAL_ENTRY(
        "Passer des écritures",
        "Saisir des écritures comptables manuelles équilibrées.",
        "Caisse & Finances"
    ),
    CLOSE_ACCOUNTING_PERIOD(
        "Clôturer une période",
        "Verrouiller une période comptable mensuelle ou annuelle.",
        "Caisse & Finances"
    ),
    MANAGE_STOCK(
        "Gérer les stocks & achats",
        "Enregistrer mouvements de stock, fournisseurs et bons de commande.",
        "Stocks & Équipements"
    ),
    MANAGE_MACHINES(
        "Gérer les machines atelier",
        "Mettre à jour l'état des machines, pannes et maintenances.",
        "Stocks & Équipements"
    ),
    VIEW_REPORTS(
        "Rapports & analyses KPI",
        "Consulter les rapports d'activité, marges et performances.",
        "Pilotage & Audit"
    ),
    USE_AI_ASSISTANT(
        "Utiliser l'assistant IA",
        "Accéder aux outils d'analyse intelligente et diagnostics textiles.",
        "Pilotage & Audit"
    ),
    VIEW_AUDIT_LOG(
        "Journal d'audit & sécurité",
        "Consulter l'historique immuable des opérations sensibles.",
        "Pilotage & Audit"
    ),
    MANAGE_SUPER_ADMIN(
        "Console Super-Admin SaaS",
        "Privilège exclusif Super-Admin : abonnements, tenants et politiques RBAC.",
        "Administration & Sécurité"
    );

    companion object {
        fun fromRaw(raw: String?): AppPermission? =
            entries.firstOrNull { it.name == raw }

        val configurableBySuperAdmin: List<AppPermission> =
            entries.filter { it != MANAGE_SUPER_ADMIN }
    }
}

enum class OrderStatus(val labelFr: String) {
    BROUILLON("Brouillon"),
    VALIDEE("Validée"),
    EN_TRAITEMENT("En traitement"),
    PRETE("Prête"),
    PARTIELLEMENT_REMISE("Partiellement remise"),
    REMISE("Remise"),
    ANNULEE("Annulée");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: VALIDEE
    }
}

enum class GarmentStage(val labelFr: String, val stepOrder: Int) {
    RECUE("Reçue", 0),
    TRIEE("Triée", 1),
    LAVAGE("Lavage / Nettoyage", 2),
    SECHAGE("Séchage", 3),
    REPASSAGE("Repassage", 4),
    CONTROLE("Contrôle qualité", 5),
    EMBALLEE("Emballée", 6),
    RANGEE("Rangée", 7),
    REMISE("Remise", 8),
    REPRISE("Reprise", 9),
    INCIDENT("Incident", 10);

    companion object {
        fun fromRaw(raw: String?): GarmentStage =
            entries.firstOrNull { it.name == raw } ?: RECUE

        val standardPipeline = listOf(
            RECUE, TRIEE, LAVAGE, SECHAGE, REPASSAGE, CONTROLE, EMBALLEE, RANGEE, REMISE
        )
    }
}

enum class ServiceType(val labelFr: String) {
    LAVAGE_REPASSAGE("Lavage + Repassage"),
    LAVAGE_SIMPLE("Lavage simple"),
    REPASSAGE("Repassage"),
    NETTOYAGE_A_SEC("Nettoyage à sec"),
    DETACHAGE_SPECIAL("Détachage spécial");

    companion object {
        fun fromRaw(raw: String?): ServiceType =
            entries.firstOrNull { it.name == raw } ?: LAVAGE_REPASSAGE
    }
}

enum class PaymentMethod(val labelFr: String) {
    ESPECES("Espèces"),
    WAVE("Wave"),
    ORANGE_MONEY("Orange Money"),
    MTN_MONEY("MTN Money"),
    BANQUE("Paiement bancaire"),
    MIXTE("Paiement mixte");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: ESPECES
    }
}

enum class PaymentStatus(val labelFr: String) {
    INITIE("Initié"),
    EN_ATTENTE("En attente"),
    CONFIRME("Confirmé"),
    ECHOUE("Échoué"),
    REMBOURSE("Remboursé");

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: CONFIRME
    }
}

enum class PrintProtocol(val labelFr: String) {
    ESC_POS("ESC/POS (Reçus 58/80mm)"),
    TSPL("TSPL (Étiquettes)"),
    ZPL("ZPL (Étiquettes)"),
    PDF("PDF Standard")
}

enum class MachineStatus(val labelFr: String) {
    DISPONIBLE("Disponible"),
    EN_COURS("En cours"),
    MAINTENANCE("Maintenance"),
    PANNE("En panne");

    companion object {
        fun fromRaw(raw: String?): MachineStatus =
            entries.firstOrNull { it.name == raw } ?: DISPONIBLE
    }
}

enum class DeliveryStatus(val labelFr: String) {
    PLANIFIEE("Planifiée"),
    EN_COURS("En cours"),
    LIVREE("Livrée"),
    ECHEC("Échec");

    companion object {
        fun fromRaw(raw: String?): DeliveryStatus =
            entries.firstOrNull { it.name == raw } ?: PLANIFIEE
    }
}

enum class FeatureModule(val code: String, val titleFr: String) {
    M01("M01", "Authentification et sécurité"),
    M02("M02", "Entreprises et agences"),
    M03("M03", "Clients et CRM"),
    M04("M04", "Catalogue et tarification"),
    M05("M05", "Réception et commandes"),
    M06("M06", "Photographies et identification"),
    M07("M07", "Impression thermique et documents"),
    M08("M08", "Production et atelier"),
    M09("M09", "Retrait et livraison"),
    M10("M10", "Caisse et paiements"),
    M11("M11", "Comptabilité SYSCOHADA"),
    M12("M12", "Stocks et fournisseurs"),
    M13("M13", "Personnel et équipements"),
    M14("M14", "Tableaux de bord et rapports"),
    M15("M15", "Notifications et portail client"),
    M16("M16", "IA et automatisation"),
    M17("M17", "Fiabilité et administration technique")
}
