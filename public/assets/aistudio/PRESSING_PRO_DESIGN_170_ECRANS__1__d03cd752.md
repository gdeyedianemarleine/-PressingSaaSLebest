# PRESSING PRO — Design UI/UX des 170 écrans

Document de conception visuelle complémentaire aux deux cahiers existants. Les identifiants sont conservés. Les maquettes HTML associées sont des prototypes statiques à navigation de consultation, pas un logiciel métier.

## Design system commun
- Couleurs : #102A43, #2563EB, #0D9488, #F5F7FA, #172B4D.
- Inter / Plus Jakarta Sans, corps 16 sp, titres 24 sp, boutons 56 dp, cibles 48 dp.
- Smartphone : 1 colonne, barre inférieure selon rôle ; tablette : rail et liste/détail ; large écran : sidebar et grille.
- Champs avec libellé permanent, erreurs inline, focus visible, clavier adapté, zones sûres et lecteur d’écran.
- Transitions 150–250 ms avec réduction de mouvement ; aucun statut par couleur seule.
- Les actions financières et destructives exigent contrôle serveur, confirmation et journal. Les données réelles sont chargées selon tenant, agence et permission.

## E001 — Démarrage
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Logo : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Version : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Progression : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Connexion : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Restaurer session ; ouvrir connexion. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E002 — Bienvenue
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Présentation : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Avantages : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Langue : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Commencer ; se connecter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E003 — Connexion
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Téléphone ou email : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mot de passe : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Visibilité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Se connecter ; récupérer accès. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E005, E015, E025.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E004 — Vérification OTP
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Téléphone masqué : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Code : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Délai : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Valider ; renvoyer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E025.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E005 — Mot de passe oublié
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Email ou téléphone : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Envoyer demande. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E006.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E006 — Réinitialisation
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Nouveau mot de passe : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Confirmation : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E007 — Vérification email
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Adresse masquée : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Renvoyer ; actualiser. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E008 — Biométrie et verrouillage
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- État biométrique : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Délai de verrouillage : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Activer ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E009 — Sessions et appareils
Module : Authentification et sécurité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Appareils : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Dernière activité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Révoquer session. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E010 — Profil utilisateur
Module : Authentification et sécurité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Nom : champ ou sélecteur avec libellé persistant et valeur validée.
- Photo : champ ou sélecteur avec libellé persistant et valeur validée.
- Téléphone : champ ou sélecteur avec libellé persistant et valeur validée.
- Langue : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Modifier ; enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E011 — Invitation personnel
Module : Authentification et sécurité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Email ou téléphone : champ ou sélecteur avec libellé persistant et valeur validée.
- Rôle : champ ou sélecteur avec libellé persistant et valeur validée.
- Agence : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Inviter ; annuler invitation. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E012 — Rôles et permissions
Module : Authentification et sécurité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Matrice rôle × action × agence : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Attribuer ; révoquer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E013 — Journal des accès
Module : Authentification et sécurité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Utilisateur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Événement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Résultat : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E014 — Accès refusé
Module : Authentification et sécurité

**Disposition :** Logo centré, titre, explication courte, bloc de saisie et CTA bas de page.

**Composants dans l’ordre :**
- Motif non sensible : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Destination : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Retour ; demander accès. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E015 — Création entreprise
Module : Entreprise et agences

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Raison sociale : champ ou sélecteur avec libellé persistant et valeur validée.
- Nom commercial : champ ou sélecteur avec libellé persistant et valeur validée.
- Coordonnées : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Créer ; continuer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E016, E017, E025.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E016 — Identité commerciale
Module : Entreprise et agences

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Logo : champ ou sélecteur avec libellé persistant et valeur validée.
- Adresse : champ ou sélecteur avec libellé persistant et valeur validée.
- Contacts : champ ou sélecteur avec libellé persistant et valeur validée.
- Identifiants fiscaux facultatifs : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Importer logo ; enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E017 — Liste agences
Module : Entreprise et agences

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Responsable : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Rechercher ; créer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E018 — Fiche agence
Module : Entreprise et agences

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Adresse : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Téléphone : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Horaires : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Responsable : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Modifier ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E019 — Horaires et jours fériés
Module : Entreprise et agences

**Disposition :** Sélecteur de période, agenda par jour, détail des créneaux.

**Composants dans l’ordre :**
- Calendrier : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Créneaux : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ajouter exception ; sauvegarder. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E020 — Paramètres commerciaux
Module : Entreprise et agences

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Devise : champ ou sélecteur avec libellé persistant et valeur validée.
- Taxe : champ ou sélecteur avec libellé persistant et valeur validée.
- Délai : champ ou sélecteur avec libellé persistant et valeur validée.
- Séquence documents : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Valider configuration. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E021 — Transfert inter-agences
Module : Entreprise et agences

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Origine : champ ou sélecteur avec libellé persistant et valeur validée.
- Destination : champ ou sélecteur avec libellé persistant et valeur validée.
- Pièces : champ ou sélecteur avec libellé persistant et valeur validée.
- État : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Expédier ; réceptionner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E022 — Abonnement entreprise
Module : Entreprise et agences

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Offre : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéance : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Factures : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Changer offre ; renouveler. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E023 — Modules actifs
Module : Entreprise et agences

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Modules : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Dépendances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Droits : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Activer ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E024 — Export et archivage entreprise
Module : Entreprise et agences

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Périmètre : champ ou sélecteur avec libellé persistant et valeur validée.
- Format : champ ou sélecteur avec libellé persistant et valeur validée.
- Confirmation : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Exporter ; demander archivage. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E025 — Accueil propriétaire
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Ventes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Encaissements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Commandes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Alertes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer période ; ouvrir détail. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E052, E054, E103, E140.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E026 — Accueil responsable agence
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Charge atelier : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Retards : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Caisse : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Personnel : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter ; ouvrir commandes. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E081, E093, E069.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E027 — Accueil réceptionniste
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Recherche client : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Dépôts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Brouillons : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Nouvelle commande ; scanner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E053, E054, E070.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E028 — Accueil caissier
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Session : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Encaissements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Impayés : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ouvrir caisse ; encaisser. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E102, E104, E110.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E029 — Accueil atelier
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Files : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tâches : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Urgences : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Scanner ; commencer tâche. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E081, E082, E070.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E030 — Accueil comptable
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Journaux : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Anomalies : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Clôtures : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ouvrir écritures ; rapprocher. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E113, E114, E117.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E031 — Accueil stock
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Ruptures : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mouvements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Achats : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Inventorier ; commander. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E125, E128, E130.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E032 — Accueil livreur
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Tournées : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Adresses : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Statuts : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Démarrer ; confirmer remise. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E099, E100.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E033 — Accueil client
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Commandes personnelles : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Notifications : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Suivre ; consulter reçu. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E149, E150.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E034 — Accueil auditeur
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Périmètre : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Événements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Exports : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; filtrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E013, E163.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E035 — Accueil super-admin
Module : Tableaux de bord par rôle

**Disposition :** En-tête agence, période, cartes KPI, raccourcis et liste des alertes.

**Composants dans l’ordre :**
- Entreprises : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Abonnements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Incidents : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ouvrir tenant ; gérer incident. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E158, E161, E162.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E036 — Liste clients
Module : Clients et CRM

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Recherche téléphone/nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Filtres : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Cartes clients : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ajouter ; ouvrir ; rechercher. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E037, E038.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E037 — Nouveau client
Module : Clients et CRM

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Nom : champ ou sélecteur avec libellé persistant et valeur validée.
- Téléphone principal/secondaire : champ ou sélecteur avec libellé persistant et valeur validée.
- Adresse : champ ou sélecteur avec libellé persistant et valeur validée.
- Quartier : champ ou sélecteur avec libellé persistant et valeur validée.
- Email facultatif : champ ou sélecteur avec libellé persistant et valeur validée.
- Type : champ ou sélecteur avec libellé persistant et valeur validée.
- Consentement : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Vérifier doublon ; enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E038, E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E038 — Fiche client
Module : Clients et CRM

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Identité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contacts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Dernières commandes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Modifier ; appeler ; nouvelle commande. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E039, E041, E042, E043, E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E039 — Modification client
Module : Clients et CRM

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Champs de la fiche : champ ou sélecteur avec libellé persistant et valeur validée.
- Consentements : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Sauvegarder ; annuler. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E040 — Doublons clients
Module : Clients et CRM

**Disposition :** Deux panneaux comparés champ par champ, différences et validation explicite.

**Composants dans l’ordre :**
- Fiches comparées : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Conflits de champs : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Fusionner avec autorisation. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E041 — Historique commandes client
Module : Clients et CRM

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Numéro : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montant : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E042 — Historique paiements client
Module : Clients et CRM

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mode : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montant : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; télécharger. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E043 — Créances client
Module : Clients et CRM

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Factures : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Encaisser ; relancer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E044 — Fidélité et préférences
Module : Clients et CRM

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Points si activés : champ ou sélecteur avec libellé persistant et valeur validée.
- Préférences : champ ou sélecteur avec libellé persistant et valeur validée.
- Consentements : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Modifier ; consulter historique. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E045 — Import et export clients
Module : Clients et CRM

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Fichier : champ ou sélecteur avec libellé persistant et valeur validée.
- Correspondance colonnes : champ ou sélecteur avec libellé persistant et valeur validée.
- Erreurs : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Prévisualiser ; importer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E046 — Catalogue services
Module : Catalogue et tarification

**Disposition :** Recherche, catégories horizontales, grille d’articles, action persistante.

**Composants dans l’ordre :**
- Catégories : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Recherche : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tarif : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Disponibilité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ajouter ; modifier ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E048, E049.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E047 — Catégories articles
Module : Catalogue et tarification

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Icône : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Ordre : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Créer ; réordonner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E048 — Fiche service
Module : Catalogue et tarification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Nom : champ ou sélecteur avec libellé persistant et valeur validée.
- Unité pièce/kg : champ ou sélecteur avec libellé persistant et valeur validée.
- Prix : champ ou sélecteur avec libellé persistant et valeur validée.
- Traitement : champ ou sélecteur avec libellé persistant et valeur validée.
- Délai : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Enregistrer ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E049 — Grille tarifaire
Module : Catalogue et tarification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Article : champ ou sélecteur avec libellé persistant et valeur validée.
- Service : champ ou sélecteur avec libellé persistant et valeur validée.
- Agence : champ ou sélecteur avec libellé persistant et valeur validée.
- Date effet : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Créer version ; publier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E050 — Suppléments et remises
Module : Catalogue et tarification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Libellé : champ ou sélecteur avec libellé persistant et valeur validée.
- Type : champ ou sélecteur avec libellé persistant et valeur validée.
- Montant : champ ou sélecteur avec libellé persistant et valeur validée.
- Seuil : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Configurer ; approuver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E051 — Devis
Module : Catalogue et tarification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Client : champ ou sélecteur avec libellé persistant et valeur validée.
- Lignes : champ ou sélecteur avec libellé persistant et valeur validée.
- Durée validité : champ ou sélecteur avec libellé persistant et valeur validée.
- Total : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Calculer ; partager ; convertir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E052 — Liste commandes
Module : Commandes, photos et identification

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Recherche : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Statuts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Agence : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; ouvrir ; créer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E053, E065, E069.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E053 — Choix client commande
Module : Commandes, photos et identification

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Recherche : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Résultats : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Nouveau client : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Sélectionner ; créer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E037, E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E054 — Brouillon commande
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Client : champ ou sélecteur avec libellé persistant et valeur validée.
- Lignes : champ ou sélecteur avec libellé persistant et valeur validée.
- Nombre pièces : champ ou sélecteur avec libellé persistant et valeur validée.
- Total provisoire : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Ajouter article ; sauvegarder. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E055, E056, E058, E062.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E055 — Sélection articles
Module : Commandes, photos et identification

**Disposition :** Recherche, catégories horizontales, grille d’articles, action persistante.

**Composants dans l’ordre :**
- Catégories : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Recherche : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tarifs : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Quantité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ajouter au panier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E056, E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E056 — Configuration article
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Service : champ ou sélecteur avec libellé persistant et valeur validée.
- Quantité : champ ou sélecteur avec libellé persistant et valeur validée.
- Couleur : champ ou sélecteur avec libellé persistant et valeur validée.
- Matière : champ ou sélecteur avec libellé persistant et valeur validée.
- Marque facultative : champ ou sélecteur avec libellé persistant et valeur validée.
- Défauts : champ ou sélecteur avec libellé persistant et valeur validée.
- Accessoires : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Valider ligne. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E058, E060, E061, E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E057 — Pesée linge
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Poids net : champ ou sélecteur avec libellé persistant et valeur validée.
- Tare : champ ou sélecteur avec libellé persistant et valeur validée.
- Tarif/kg : champ ou sélecteur avec libellé persistant et valeur validée.
- Précision : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Calculer ; confirmer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E054.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E058 — Capture photo
Module : Commandes, photos et identification

**Disposition :** Viseur plein écran, cadre de guidage, commandes capture et alternative manuelle.

**Composants dans l’ordre :**
- Viseur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Flash : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Angle : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Consignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Photographier ; reprendre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E059, E060.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E059 — Galerie vêtement
Module : Commandes, photos et identification

**Disposition :** Grille de photos, aperçu agrandi, métadonnées et état de transfert.

**Composants dans l’ordre :**
- Photos avant/après : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État transfert : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Agrandir ; ajouter ; supprimer si autorisé. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E058, E060.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E060 — Inspection initiale
Module : Commandes, photos et identification

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Taches : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Déchirures : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Accessoires : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Notes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Enregistrer défaut ; confirmer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E061, E062.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E061 — Identification pièce
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Code individuel : champ ou sélecteur avec libellé persistant et valeur validée.
- Ligne : champ ou sélecteur avec libellé persistant et valeur validée.
- Rang : champ ou sélecteur avec libellé persistant et valeur validée.
- Photo : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Générer code ; scanner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E077, E062.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E062 — Récapitulatif commande
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Articles : champ ou sélecteur avec libellé persistant et valeur validée.
- Tarifs figés : champ ou sélecteur avec libellé persistant et valeur validée.
- Remises : champ ou sélecteur avec libellé persistant et valeur validée.
- Taxes : champ ou sélecteur avec libellé persistant et valeur validée.
- Livraison : champ ou sélecteur avec libellé persistant et valeur validée.
- Échéance : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Recalculer ; confirmer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E063.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E063 — Acompte et paiement dépôt
Module : Commandes, photos et identification

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Total : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montant reçu : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mode : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Encaisser ; ignorer acompte. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E064, E106.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E064 — Confirmation dépôt
Module : Commandes, photos et identification

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Numéro serveur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Documents : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Imprimer ; partager ; ouvrir fiche. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E065, E075, E077.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E065 — Détail commande
Module : Commandes, photos et identification

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Client : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Timeline : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Paiement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Documents : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Action selon statut ; imprimer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E066, E067, E071, E075, E095.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E066 — Modification commande
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Lignes modifiables : champ ou sélecteur avec libellé persistant et valeur validée.
- Justification : champ ou sélecteur avec libellé persistant et valeur validée.
- Impact : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Soumettre ; approuver si nécessaire. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E067 — Annulation commande
Module : Commandes, photos et identification

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Pièces : champ ou sélecteur avec libellé persistant et valeur validée.
- Remboursements associés : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Demander ; confirmer avec droit. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E068 — Brouillons enregistrés
Module : Commandes, photos et identification

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Client : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État synchronisation : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Reprendre ; abandonner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E069 — Commandes urgentes et retards
Module : Commandes, photos et identification

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Échéances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Priorité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Étape bloquante : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter ; replanifier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E070 — Scanner universel
Module : Commandes, photos et identification

**Disposition :** Viseur plein écran, cadre de guidage, commandes capture et alternative manuelle.

**Composants dans l’ordre :**
- Viseur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Saisie manuelle : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Scanner QR/code-barres ; ouvrir fiche. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E071, E065.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E071 — Fiche individuelle vêtement
Module : Commandes, photos et identification

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Code : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Photos : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Traitement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Historique : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Changer étape autorisée ; réimprimer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E077, E081.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E072 — Imprimantes
Module : Impression et documents

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Appareils : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Connexion : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Profil : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Découvrir ; sélectionner ; tester. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E073, E074.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E073 — Configuration imprimante
Module : Impression et documents

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Bluetooth/usb/wi-fi : champ ou sélecteur avec libellé persistant et valeur validée.
- Protocole : champ ou sélecteur avec libellé persistant et valeur validée.
- Largeur : champ ou sélecteur avec libellé persistant et valeur validée.
- Encodage : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Connecter ; enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E074 — Test impression
Module : Impression et documents

**Disposition :** Aperçu papier centré, options de format, CTA impression ou export.

**Composants dans l’ordre :**
- Modèle test : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Caractères : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Qr : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Imprimer test ; confirmer lisibilité. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E075 — Aperçu reçu
Module : Impression et documents

**Disposition :** Aperçu papier centré, options de format, CTA impression ou export.

**Composants dans l’ordre :**
- Logo : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Client : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Lignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Total : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Acompte : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Qr : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Imprimer ; partager PDF. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E072, E079.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E076 — Aperçu facture
Module : Impression et documents

**Disposition :** Aperçu papier centré, options de format, CTA impression ou export.

**Composants dans l’ordre :**
- Numéro : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mentions : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Lignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Taxes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Total : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Générer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E077 — Aperçu étiquette
Module : Impression et documents

**Disposition :** Aperçu papier centré, options de format, CTA impression ou export.

**Composants dans l’ordre :**
- Code pièce : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Qr : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Service : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Rang : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Format : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Imprimer ; ajuster format. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E072, E078.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E078 — Impression en lot
Module : Impression et documents

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Pièces sélectionnées : champ ou sélecteur avec libellé persistant et valeur validée.
- Quantité : champ ou sélecteur avec libellé persistant et valeur validée.
- Imprimante : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Lancer lot ; reprendre échec. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E079 — File d'impression
Module : Impression et documents

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Travaux : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tentatives : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Erreurs : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Réessayer ; annuler travail. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E080 — Historique documents
Module : Impression et documents

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Type : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Numéro : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Auteur : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; réimprimer duplicata. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E081 — Kanban atelier
Module : Atelier et production

**Disposition :** Filtres supérieurs, colonnes horizontales par étape, cartes de pièces.

**Composants dans l’ordre :**
- Colonnes par étape : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Urgences : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; déplacer avec validation. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E082, E083, E084, E085, E086, E087, E088, E089, E090, E091, E094.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E082 — File de tri
Module : Atelier et production

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Pièces reçues : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Type : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contraintes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Scanner ; affecter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E083 — Lots lavage
Module : Atelier et production

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Composition : champ ou sélecteur avec libellé persistant et valeur validée.
- Capacité : champ ou sélecteur avec libellé persistant et valeur validée.
- Programme : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Créer lot ; lancer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E084 — Fiche lavage
Module : Atelier et production

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Programme validé : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Opérateur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Heure : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Démarrer ; terminer ; signaler incident. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E085 — Nettoyage à sec
Module : Atelier et production

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Pièces compatibles : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Consignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter ; confirmer traitement. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E086 — Séchage
Module : Atelier et production

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Lot : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Durée prévue : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Consignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Démarrer ; terminer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E087 — Repassage
Module : Atelier et production

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Matière : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Consignes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Priorité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Prendre tâche ; terminer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E088 — Contrôle qualité
Module : Atelier et production

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Photos : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Checklist : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Défauts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Résultat : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Accepter ; refuser ; créer reprise. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E089, E090.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E089 — Reprise traitement
Module : Atelier et production

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Étape cible : champ ou sélecteur avec libellé persistant et valeur validée.
- Responsable : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Affecter ; clôturer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E090 — Emballage
Module : Atelier et production

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Pièces validées : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Nombre : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Emballage : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Scanner ; confirmer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E091 — Rangement
Module : Atelier et production

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Emplacement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Rayon : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Casier : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter emplacement ; déplacer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E092 — Incidents atelier
Module : Atelier et production

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Type : champ ou sélecteur avec libellé persistant et valeur validée.
- Pièce : champ ou sélecteur avec libellé persistant et valeur validée.
- Gravité : champ ou sélecteur avec libellé persistant et valeur validée.
- Photos : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Déclarer ; résoudre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E093 — Planning atelier
Module : Atelier et production

**Disposition :** Sélecteur de période, agenda par jour, détail des créneaux.

**Composants dans l’ordre :**
- Employés : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tâches : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Charge : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéance : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Réaffecter ; planifier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E094 — Prêts à retirer
Module : Retrait et livraison

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Commandes prêtes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Notifier ; ouvrir retrait. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E095, E098.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E095 — Retrait comptoir
Module : Retrait et livraison

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Qr commande : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Identité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Vérifier ; encaisser ; remettre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E104, E096, E097.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E096 — Retrait partiel
Module : Retrait et livraison

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Pièces prêtes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Sélection : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde selon règle : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Confirmer remise partielle. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E097 — Preuve de remise
Module : Retrait et livraison

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Signature ou preuve autorisée : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Agent : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Enregistrer ; clôturer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E098 — Demandes livraison
Module : Retrait et livraison

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Adresse : champ ou sélecteur avec libellé persistant et valeur validée.
- Contact : champ ou sélecteur avec libellé persistant et valeur validée.
- Créneau : champ ou sélecteur avec libellé persistant et valeur validée.
- Frais : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Accepter ; affecter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E099 — Tournées livraison
Module : Retrait et livraison

**Disposition :** Sélecteur de période, agenda par jour, détail des créneaux.

**Composants dans l’ordre :**
- Arrêts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Livreur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Réordonner ; démarrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E100 — Détail livraison
Module : Retrait et livraison

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Adresse : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contact : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Appeler ; confirmer ; signaler échec. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E101 — Échec livraison
Module : Retrait et livraison

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Preuve : champ ou sélecteur avec libellé persistant et valeur validée.
- Créneau suivant : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Replanifier ; retourner agence. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E102 — Ouverture caisse
Module : Caisse et paiements

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Agence : champ ou sélecteur avec libellé persistant et valeur validée.
- Caisse : champ ou sélecteur avec libellé persistant et valeur validée.
- Fond initial : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Ouvrir session. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E103 — Caisse active
Module : Caisse et paiements

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Solde théorique : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mouvements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Session : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Encaisser ; sortir fonds. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E104 — Encaissement
Module : Caisse et paiements

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Facture : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montant : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mode : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Confirmer paiement réel. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E105, E106, E107.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E105 — Paiement mixte
Module : Caisse et paiements

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Modes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montants partiels : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Reste : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Valider ventilation. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E106 — Paiement Mobile Money
Module : Caisse et paiements

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Fournisseur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État serveur : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Initier ; vérifier statut. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E107.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E107 — Historique transactions
Module : Caisse et paiements

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mode : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E108 — Remboursement
Module : Caisse et paiements

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Paiement original : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Motif : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Montant : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Demander ; approuver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E109 — Entrées et sorties caisse
Module : Caisse et paiements

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Type : champ ou sélecteur avec libellé persistant et valeur validée.
- Montant : champ ou sélecteur avec libellé persistant et valeur validée.
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Justificatif : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Enregistrer mouvement. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E110 — Clôture caisse
Module : Caisse et paiements

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Comptage réel : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde théorique : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Écart : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Justifier ; clôturer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E111.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E111 — Rapprochement paiements
Module : Caisse et paiements

**Disposition :** Deux panneaux comparés champ par champ, différences et validation explicite.

**Composants dans l’ordre :**
- Transactions internes et fournisseur : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Associer ; signaler anomalie. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E112 — Plan comptable
Module : Comptabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Comptes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Classe : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Libellé : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Créer ; modifier si autorisé. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E113 — Journaux comptables
Module : Comptabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Type : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Total débit/crédit : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E114 — Saisie écriture
Module : Comptabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Date : champ ou sélecteur avec libellé persistant et valeur validée.
- Pièce : champ ou sélecteur avec libellé persistant et valeur validée.
- Lignes débit/crédit : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Contrôler équilibre ; comptabiliser. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E115 — Détail écriture
Module : Comptabilité

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Référence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Comptes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Auteur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Justificatif : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; contrepasser. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E116 — Grand livre
Module : Comptabilité

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Compte : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Mouvements : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E117 — Balance générale
Module : Comptabilité

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Comptes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Débit : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Crédit : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Générer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E118 — Créances et dettes
Module : Comptabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Tiers : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; rapprocher. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E119 — Charges et dépenses
Module : Comptabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Catégorie : champ ou sélecteur avec libellé persistant et valeur validée.
- Montant : champ ou sélecteur avec libellé persistant et valeur validée.
- Date : champ ou sélecteur avec libellé persistant et valeur validée.
- Justificatif : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Enregistrer ; approuver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E120 — Immobilisations
Module : Comptabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Équipement : champ ou sélecteur avec libellé persistant et valeur validée.
- Valeur : champ ou sélecteur avec libellé persistant et valeur validée.
- Date : champ ou sélecteur avec libellé persistant et valeur validée.
- Durée : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Enregistrer ; calculer amortissement. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E121 — Bilan
Module : Comptabilité

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Actif : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Passif : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Générer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E122 — Compte de résultat
Module : Comptabilité

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Produits : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Charges : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Résultat : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Générer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E123 — Clôture comptable
Module : Comptabilité

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contrôles : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Anomalies : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Valider ; clôturer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E124 — Fiscalité et exports
Module : Comptabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Taxes configurées : champ ou sélecteur avec libellé persistant et valeur validée.
- Période : champ ou sélecteur avec libellé persistant et valeur validée.
- Documents : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Calculer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E125 — Stock consommables
Module : Stocks et achats

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Produit : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Quantité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Unité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Seuil : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Rechercher ; ouvrir fiche. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E126 — Fiche produit stock
Module : Stocks et achats

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Unité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Coût : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Seuil : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Fournisseur : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Modifier ; consulter mouvements. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E127 — Mouvement stock
Module : Stocks et achats

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Entrée/sortie : champ ou sélecteur avec libellé persistant et valeur validée.
- Quantité : champ ou sélecteur avec libellé persistant et valeur validée.
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Lot : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Enregistrer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E128 — Inventaire
Module : Stocks et achats

**Disposition :** Progression, liste de contrôles avec cases, commentaires et confirmation.

**Composants dans l’ordre :**
- Quantité théorique : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Réelle : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Écart : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Compter ; ajuster avec droit. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E129 — Fournisseurs
Module : Stocks et achats

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Contacts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Produits : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Dettes : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Créer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E130 — Commande fournisseur
Module : Stocks et achats

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Lignes : champ ou sélecteur avec libellé persistant et valeur validée.
- Quantité : champ ou sélecteur avec libellé persistant et valeur validée.
- Prix : champ ou sélecteur avec libellé persistant et valeur validée.
- Livraison : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Soumettre ; approuver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E131 — Réception achat
Module : Stocks et achats

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Commande : champ ou sélecteur avec libellé persistant et valeur validée.
- Quantité reçue : champ ou sélecteur avec libellé persistant et valeur validée.
- Écart : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Confirmer ; générer mouvement. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E132 — Alertes stock
Module : Stocks et achats

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Ruptures : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Seuils : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Péremption si applicable : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Créer demande achat. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E133 — Liste personnel
Module : Personnel et équipements

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Rôle : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Agence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Statut : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Inviter ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E134 — Fiche employé
Module : Personnel et équipements

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Identité professionnelle : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Rôle : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Affectation : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Modifier ; désactiver accès. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E135 — Planning personnel
Module : Personnel et équipements

**Disposition :** Sélecteur de période, agenda par jour, détail des créneaux.

**Composants dans l’ordre :**
- Créneaux : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Agents : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Absences : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter ; modifier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E136 — Pointage
Module : Personnel et équipements

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Employé : champ ou sélecteur avec libellé persistant et valeur validée.
- Heure : champ ou sélecteur avec libellé persistant et valeur validée.
- Agence : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Pointer entrée/sortie. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E137 — Performance équipe
Module : Personnel et équipements

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Tâches : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Qualité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Délais : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; consulter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E138 — Équipements
Module : Personnel et équipements

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Machine : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Agence : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ajouter ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E139 — Maintenance
Module : Personnel et équipements

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Machine : champ ou sélecteur avec libellé persistant et valeur validée.
- Échéance : champ ou sélecteur avec libellé persistant et valeur validée.
- Incident : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Planifier ; clôturer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E140 — Rapports ventes
Module : Rapports

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Services : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Chiffre d’affaires : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E141 — Rapports production
Module : Rapports

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Volumes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Délais : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Reprises : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E142 — Rapports clients
Module : Rapports

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Récurrence : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Créances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Fidélité : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E143 — Rentabilité
Module : Rapports

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Recettes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Coûts affectés : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Marge : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Comparer périodes ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E144 — Rapports multi-agences
Module : Rapports

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Agences : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Indicateurs : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Comparer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E145 — Notifications
Module : Notifications et portail client

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Messages : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État lu : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Catégorie : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ouvrir ; marquer lu. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E146 — Préférences notifications
Module : Notifications et portail client

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Canaux : champ ou sélecteur avec libellé persistant et valeur validée.
- Consentements : champ ou sélecteur avec libellé persistant et valeur validée.
- Catégories : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Activer ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E147 — Modèles messages
Module : Notifications et portail client

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Événement : champ ou sélecteur avec libellé persistant et valeur validée.
- Texte : champ ou sélecteur avec libellé persistant et valeur validée.
- Variables : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Prévisualiser ; sauvegarder. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E148 — Historique envois
Module : Notifications et portail client

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Canal : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Destinataire masqué : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; réessayer si autorisé. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E149 — Portail client commandes
Module : Notifications et portail client

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Commandes personnelles : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Statuts : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéances : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Ouvrir détail ; suivre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** E150, E151, E152.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E150 — Portail client détail
Module : Notifications et portail client

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Pièces : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Étapes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Reçu : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Télécharger ; contacter pressing. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E151 — Portail client paiement
Module : Notifications et portail client

**Disposition :** Montant en tête, moyens de paiement, référence, récapitulatif et confirmation.

**Composants dans l’ordre :**
- Solde : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Méthode : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Initier paiement réel. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E152 — Réclamation client
Module : Notifications et portail client

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Commande : champ ou sélecteur avec libellé persistant et valeur validée.
- Motif : champ ou sélecteur avec libellé persistant et valeur validée.
- Message : champ ou sélecteur avec libellé persistant et valeur validée.
- Photo facultative : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Envoyer ; suivre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E153 — Assistant IA
Module : Intelligence artificielle

**Disposition :** Zone de conversation, contexte visible, champ de question et validation humaine.

**Composants dans l’ordre :**
- Question : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contexte autorisé : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Réponse sourcée interne : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Demander ; vérifier suggestion. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E154 — Reconnaissance vêtement
Module : Intelligence artificielle

**Disposition :** Grille de photos, aperçu agrandi, métadonnées et état de transfert.

**Composants dans l’ordre :**
- Photo : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Catégories suggérées : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Confiance : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Accepter ; corriger ; rejeter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E155 — Analyse anomalies
Module : Intelligence artificielle

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Alertes : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Éléments justificatifs : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Période : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Examiner ; classer. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E156 — Prévisions et recommandations
Module : Intelligence artificielle

**Disposition :** Période, indicateurs, graphique sans données inventées, tableau et export.

**Composants dans l’ordre :**
- Charge : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Stock : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Hypothèses : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Disponibilité données : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; accepter action séparément. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E157 — Paramètres IA
Module : Intelligence artificielle

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Consentements : champ ou sélecteur avec libellé persistant et valeur validée.
- Usages : champ ou sélecteur avec libellé persistant et valeur validée.
- Limites : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Activer ; désactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E158 — Entreprises SaaS
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Nom : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Statut : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Abonnement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Date : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; ouvrir. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E159 — Détail entreprise SaaS
Module : Super-administration et fiabilité

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Métadonnées : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Modules : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État technique : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Suspendre selon procédure ; réactiver. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E160 — Plans SaaS
Module : Super-administration et fiabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Prix : champ ou sélecteur avec libellé persistant et valeur validée.
- Limites : champ ou sélecteur avec libellé persistant et valeur validée.
- Modules : champ ou sélecteur avec libellé persistant et valeur validée.
- Version : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Créer version ; publier. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E161 — Facturation SaaS
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Factures abonnement : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Échéances : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Paiements : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Consulter ; rapprocher. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E162 — Incidents techniques
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Service : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Gravité : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Identifiant : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Affecter ; résoudre. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E163 — Audit global
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Événements autorisés : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Acteur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tenant : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Filtrer ; exporter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E164 — Synchronisation
Module : Super-administration et fiabilité

**Disposition :** Carte de synthèse, sections d’information, historique, actions contextuelles.

**Composants dans l’ordre :**
- Dernier succès : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- File locale : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Erreurs : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Synchroniser ; résoudre conflit. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E165 — Résolution conflits
Module : Super-administration et fiabilité

**Disposition :** Deux panneaux comparés champ par champ, différences et validation explicite.

**Composants dans l’ordre :**
- Version locale/serveur : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Champs : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Auteur : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Choisir selon droits ; abandonner. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E166 — Paramètres application
Module : Super-administration et fiabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Langue : champ ou sélecteur avec libellé persistant et valeur validée.
- Thème : champ ou sélecteur avec libellé persistant et valeur validée.
- Accessibilité : champ ou sélecteur avec libellé persistant et valeur validée.
- Agence : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Modifier ; sauvegarder. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E167 — Sauvegardes et restauration
Module : Super-administration et fiabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Date : champ ou sélecteur avec libellé persistant et valeur validée.
- Périmètre : champ ou sélecteur avec libellé persistant et valeur validée.
- État : champ ou sélecteur avec libellé persistant et valeur validée.
- Procédure : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Demander export ; lancer restauration autorisée. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E168 — Confidentialité et données
Module : Super-administration et fiabilité

**Disposition :** Sections de champs étiquetés, validations inline, bouton principal fixe.

**Composants dans l’ordre :**
- Consentements : champ ou sélecteur avec libellé persistant et valeur validée.
- Conservation : champ ou sélecteur avec libellé persistant et valeur validée.
- Demandes : champ ou sélecteur avec libellé persistant et valeur validée.

**Actions :** Exporter données autorisées ; demander suppression. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Préserver le brouillon, afficher les erreurs au champ et bloquer l’envoi invalide.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E169 — Aide et support
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Faq : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Contact : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Tickets : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Créer ticket ; consulter. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.

## E170 — Erreur et maintenance
Module : Super-administration et fiabilité

**Disposition :** Recherche et filtres, lignes ou cartes avec métadonnées, pagination et action principale.

**Composants dans l’ordre :**
- Message clair : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- Identifiant incident : zone dédiée, valeur issue du service autorisé ou état non renseigné.
- État connexion : zone dédiée, valeur issue du service autorisé ou état non renseigné.

**Actions :** Réessayer ; retourner accueil. Le bouton principal est visible, les actions secondaires sont regroupées en menu si nécessaire.

**Navigation de référence :** retour vers le module parent et conservation du contexte.

**États :** chargement par skeleton, contenu réel, état vide explicite, erreur avec reprise, accès interdit, hors ligne avec actions limitées. Ne jamais présenter une valeur absente comme un résultat confirmé.

**Recette UI :** vérifier texte à 200 %, navigation clavier/lecteur d’écran, rotation, thème sombre, contrôle des permissions et comportement des actions sur réseau indisponible.