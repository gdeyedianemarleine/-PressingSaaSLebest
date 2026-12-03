package com.example.core.model

enum class UserRole(val labelFr: String, val level: Int) {
    SUPER_ADMIN("Administrateur général", 100),
    OWNER("Propriétaire du pressing", 95),
    ADMIN("Administrateur", 90),
    AGENCY_MANAGER("Responsable d'agence", 80),
    ACCOUNTANT("Comptable", 70),
    AUDITOR("Auditeur", 65),
    STOCK_MANAGER("Gestionnaire de stock", 60),
    QUALITY_CONTROLLER("Contrôleur qualité", 55),
    CASHIER("Caissier", 50),
    RECEPTIONIST("Réceptionniste", 50),
    SORTER("Agent de tri", 40),
    WASHER("Agent de lavage", 40),
    PRESSER("Agent de repassage", 40),
    DRIVER("Livreur", 35),
    CLIENT("Client", 10);

    val isEnterpriseWide: Boolean
        get() = this in setOf(SUPER_ADMIN, OWNER, ADMIN, ACCOUNTANT, AUDITOR)

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: RECEPTIONIST
    }
}

enum class AppPermission {
    MANAGE_TENANT_SETTINGS,
    MANAGE_AGENCIES,
    MANAGE_STAFF_RBAC,
    MANAGE_CATALOG,
    CONFIRM_CATALOG,
    MANAGE_CUSTOMERS,
    MERGE_CUSTOMERS,
    CREATE_ORDER,
    CANCEL_ORDER,
    APPLY_HIGH_DISCOUNT,
    WORKSHOP_TRANSITION,
    QUALITY_CONTROL,
    DELIVER_ORDER,
    COLLECT_PAYMENT,
    REFUND_PAYMENT,
    MANAGE_CASH_SESSION,
    VIEW_ACCOUNTING,
    POST_JOURNAL_ENTRY,
    CLOSE_ACCOUNTING_PERIOD,
    MANAGE_STOCK,
    MANAGE_MACHINES,
    VIEW_REPORTS,
    USE_AI_ASSISTANT,
    VIEW_AUDIT_LOG,
    MANAGE_SUPER_ADMIN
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
