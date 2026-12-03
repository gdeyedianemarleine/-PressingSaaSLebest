# PRESSING PRO MOBILE — Spécification UI/UX

Complément au Master Prompt Google AI Studio du 1 décembre 2026. Inventaire proposé de 170 écrans et vues fonctionnelles (dont certains peuvent être des dialogues ou onglets). Android Kotlin, Jetpack Compose Material 3, Firebase, Room.

## Design system
Bleu nuit #102A43, bleu #2563EB, turquoise #0D9488, fond #F5F7FA, texte #172B4D ; succès #16A34A, alerte #F59E0B, erreur #DC2626. Plus Jakarta Sans/Inter, corps 16 sp, titres 24 sp, cibles tactiles 48 dp minimum, champs 56 dp, marges 16 dp, cartes rayon 16 dp. Contraste AA à vérifier dans les deux thèmes. Ne jamais communiquer un statut par couleur seule.

Navigation : Accueil, Commandes, Nouveau, Atelier, Plus ; destinations filtrées par rôle. Tablette : rail latéral, liste/détail, largeur de formulaire limitée. Smartphone : une colonne, CTA fixe au-dessus des insets clavier. Dialogues pour confirmations, bottom sheets pour choix courts, retour préservant le brouillon. Animations 150–250 ms, désactivables via préférence système.

## Contrat transversal de chaque écran
Routes stables, contrôle serveur du tenant/agence et de chaque permission, chargement skeleton, état vide avec CTA pertinent, erreur avec reprise, état hors ligne explicite, succès accessible, boutons désactivés pendant mutation, validation au champ, confirmation des actions irréversibles. Les listes utilisent pagination et filtres persistants. Les formulaires conservent le brouillon local et demandent confirmation avant abandon. Les montants XOF sont entiers ; aucun paiement confirmé sans preuve réelle. Les données de production démarrent vides (catalogue proposé à valider).

## Inventaire par écran

### 01 — Authentification et sécurité (14 écrans)

Accès indicatif : Tous / administrateur sécurité selon action. Contrôle de permission par action obligatoire.

#### E001 — Démarrage
- Route logique : `screen/001` (à remplacer par route nommée typée).
- Contenu et composants : Logo, version, progression, connexion.
- Actions et CTA : Restaurer session, ouvrir connexion.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E002 — Bienvenue
- Route logique : `screen/002` (à remplacer par route nommée typée).
- Contenu et composants : Présentation, avantages, langue.
- Actions et CTA : Commencer, se connecter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E003 — Connexion
- Route logique : `screen/003` (à remplacer par route nommée typée).
- Contenu et composants : Téléphone ou email, mot de passe, visibilité.
- Actions et CTA : Se connecter, récupérer accès.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E004 — Vérification OTP
- Route logique : `screen/004` (à remplacer par route nommée typée).
- Contenu et composants : Téléphone masqué, code, délai.
- Actions et CTA : Valider, renvoyer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E005 — Mot de passe oublié
- Route logique : `screen/005` (à remplacer par route nommée typée).
- Contenu et composants : Email ou téléphone.
- Actions et CTA : Envoyer demande.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E006 — Réinitialisation
- Route logique : `screen/006` (à remplacer par route nommée typée).
- Contenu et composants : Nouveau mot de passe, confirmation.
- Actions et CTA : Enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E007 — Vérification email
- Route logique : `screen/007` (à remplacer par route nommée typée).
- Contenu et composants : Adresse masquée, état.
- Actions et CTA : Renvoyer, actualiser.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E008 — Biométrie et verrouillage
- Route logique : `screen/008` (à remplacer par route nommée typée).
- Contenu et composants : État biométrique, délai de verrouillage.
- Actions et CTA : Activer, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E009 — Sessions et appareils
- Route logique : `screen/009` (à remplacer par route nommée typée).
- Contenu et composants : Appareils, dernière activité.
- Actions et CTA : Révoquer session.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E010 — Profil utilisateur
- Route logique : `screen/010` (à remplacer par route nommée typée).
- Contenu et composants : Nom, photo, téléphone, langue.
- Actions et CTA : Modifier, enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E011 — Invitation personnel
- Route logique : `screen/011` (à remplacer par route nommée typée).
- Contenu et composants : Email ou téléphone, rôle, agence.
- Actions et CTA : Inviter, annuler invitation.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E012 — Rôles et permissions
- Route logique : `screen/012` (à remplacer par route nommée typée).
- Contenu et composants : Matrice rôle × action × agence.
- Actions et CTA : Attribuer, révoquer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E013 — Journal des accès
- Route logique : `screen/013` (à remplacer par route nommée typée).
- Contenu et composants : Date, utilisateur, événement, résultat.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E014 — Accès refusé
- Route logique : `screen/014` (à remplacer par route nommée typée).
- Contenu et composants : Motif non sensible, destination.
- Actions et CTA : Retour, demander accès.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 02 — Entreprise et agences (10 écrans)

Accès indicatif : Propriétaire / administrateur. Contrôle de permission par action obligatoire.

#### E015 — Création entreprise
- Route logique : `screen/015` (à remplacer par route nommée typée).
- Contenu et composants : Raison sociale, nom commercial, coordonnées.
- Actions et CTA : Créer, continuer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E016 — Identité commerciale
- Route logique : `screen/016` (à remplacer par route nommée typée).
- Contenu et composants : Logo, adresse, contacts, identifiants fiscaux facultatifs.
- Actions et CTA : Importer logo, enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E017 — Liste agences
- Route logique : `screen/017` (à remplacer par route nommée typée).
- Contenu et composants : Nom, responsable, état.
- Actions et CTA : Rechercher, créer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E018 — Fiche agence
- Route logique : `screen/018` (à remplacer par route nommée typée).
- Contenu et composants : Adresse, téléphone, horaires, responsable.
- Actions et CTA : Modifier, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E019 — Horaires et jours fériés
- Route logique : `screen/019` (à remplacer par route nommée typée).
- Contenu et composants : Calendrier, créneaux.
- Actions et CTA : Ajouter exception, sauvegarder.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E020 — Paramètres commerciaux
- Route logique : `screen/020` (à remplacer par route nommée typée).
- Contenu et composants : Devise, taxe, délai, séquence documents.
- Actions et CTA : Valider configuration.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E021 — Transfert inter-agences
- Route logique : `screen/021` (à remplacer par route nommée typée).
- Contenu et composants : Origine, destination, pièces, état.
- Actions et CTA : Expédier, réceptionner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E022 — Abonnement entreprise
- Route logique : `screen/022` (à remplacer par route nommée typée).
- Contenu et composants : Offre, échéance, factures, état.
- Actions et CTA : Changer offre, renouveler.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E023 — Modules actifs
- Route logique : `screen/023` (à remplacer par route nommée typée).
- Contenu et composants : Modules, dépendances, droits.
- Actions et CTA : Activer, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E024 — Export et archivage entreprise
- Route logique : `screen/024` (à remplacer par route nommée typée).
- Contenu et composants : Périmètre, format, confirmation.
- Actions et CTA : Exporter, demander archivage.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 03 — Tableaux de bord par rôle (11 écrans)

Accès indicatif : Rôle correspondant au tableau de bord. Contrôle de permission par action obligatoire.

#### E025 — Accueil propriétaire
- Route logique : `screen/025` (à remplacer par route nommée typée).
- Contenu et composants : Ventes, encaissements, commandes, alertes.
- Actions et CTA : Filtrer période, ouvrir détail.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E026 — Accueil responsable agence
- Route logique : `screen/026` (à remplacer par route nommée typée).
- Contenu et composants : Charge atelier, retards, caisse, personnel.
- Actions et CTA : Affecter, ouvrir commandes.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E027 — Accueil réceptionniste
- Route logique : `screen/027` (à remplacer par route nommée typée).
- Contenu et composants : Recherche client, dépôts, brouillons.
- Actions et CTA : Nouvelle commande, scanner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E028 — Accueil caissier
- Route logique : `screen/028` (à remplacer par route nommée typée).
- Contenu et composants : Session, encaissements, impayés.
- Actions et CTA : Ouvrir caisse, encaisser.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E029 — Accueil atelier
- Route logique : `screen/029` (à remplacer par route nommée typée).
- Contenu et composants : Files, tâches, urgences.
- Actions et CTA : Scanner, commencer tâche.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E030 — Accueil comptable
- Route logique : `screen/030` (à remplacer par route nommée typée).
- Contenu et composants : Journaux, anomalies, clôtures.
- Actions et CTA : Ouvrir écritures, rapprocher.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E031 — Accueil stock
- Route logique : `screen/031` (à remplacer par route nommée typée).
- Contenu et composants : Ruptures, mouvements, achats.
- Actions et CTA : Inventorier, commander.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E032 — Accueil livreur
- Route logique : `screen/032` (à remplacer par route nommée typée).
- Contenu et composants : Tournées, adresses, statuts.
- Actions et CTA : Démarrer, confirmer remise.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E033 — Accueil client
- Route logique : `screen/033` (à remplacer par route nommée typée).
- Contenu et composants : Commandes personnelles, solde, notifications.
- Actions et CTA : Suivre, consulter reçu.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E034 — Accueil auditeur
- Route logique : `screen/034` (à remplacer par route nommée typée).
- Contenu et composants : Périmètre, événements, exports.
- Actions et CTA : Consulter, filtrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E035 — Accueil super-admin
- Route logique : `screen/035` (à remplacer par route nommée typée).
- Contenu et composants : Entreprises, abonnements, incidents.
- Actions et CTA : Ouvrir tenant, gérer incident.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 04 — Clients et CRM (10 écrans)

Accès indicatif : Réceptionniste / administrateur. Contrôle de permission par action obligatoire.

#### E036 — Liste clients
- Route logique : `screen/036` (à remplacer par route nommée typée).
- Contenu et composants : Recherche téléphone/nom, filtres, cartes clients.
- Actions et CTA : Ajouter, ouvrir, rechercher.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E037 — Nouveau client
- Route logique : `screen/037` (à remplacer par route nommée typée).
- Contenu et composants : Nom, téléphone principal/secondaire, adresse, quartier, email facultatif, type, consentement.
- Actions et CTA : Vérifier doublon, enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E038 — Fiche client
- Route logique : `screen/038` (à remplacer par route nommée typée).
- Contenu et composants : Identité, contacts, solde, dernières commandes.
- Actions et CTA : Modifier, appeler, nouvelle commande.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E039 — Modification client
- Route logique : `screen/039` (à remplacer par route nommée typée).
- Contenu et composants : Champs de la fiche, consentements.
- Actions et CTA : Sauvegarder, annuler.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E040 — Doublons clients
- Route logique : `screen/040` (à remplacer par route nommée typée).
- Contenu et composants : Fiches comparées, conflits de champs.
- Actions et CTA : Fusionner avec autorisation.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E041 — Historique commandes client
- Route logique : `screen/041` (à remplacer par route nommée typée).
- Contenu et composants : Date, numéro, état, montant.
- Actions et CTA : Filtrer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E042 — Historique paiements client
- Route logique : `screen/042` (à remplacer par route nommée typée).
- Contenu et composants : Référence, mode, montant, état.
- Actions et CTA : Consulter, télécharger.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E043 — Créances client
- Route logique : `screen/043` (à remplacer par route nommée typée).
- Contenu et composants : Factures, échéances, solde.
- Actions et CTA : Encaisser, relancer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E044 — Fidélité et préférences
- Route logique : `screen/044` (à remplacer par route nommée typée).
- Contenu et composants : Points si activés, préférences, consentements.
- Actions et CTA : Modifier, consulter historique.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E045 — Import et export clients
- Route logique : `screen/045` (à remplacer par route nommée typée).
- Contenu et composants : Fichier, correspondance colonnes, erreurs.
- Actions et CTA : Prévisualiser, importer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 05 — Catalogue et tarification (6 écrans)

Accès indicatif : Administrateur / réceptionniste en lecture. Contrôle de permission par action obligatoire.

#### E046 — Catalogue services
- Route logique : `screen/046` (à remplacer par route nommée typée).
- Contenu et composants : Catégories, recherche, tarif, disponibilité.
- Actions et CTA : Ajouter, modifier, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E047 — Catégories articles
- Route logique : `screen/047` (à remplacer par route nommée typée).
- Contenu et composants : Nom, icône, ordre.
- Actions et CTA : Créer, réordonner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E048 — Fiche service
- Route logique : `screen/048` (à remplacer par route nommée typée).
- Contenu et composants : Nom, unité pièce/kg, prix, traitement, délai.
- Actions et CTA : Enregistrer, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E049 — Grille tarifaire
- Route logique : `screen/049` (à remplacer par route nommée typée).
- Contenu et composants : Article, service, agence, date effet.
- Actions et CTA : Créer version, publier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E050 — Suppléments et remises
- Route logique : `screen/050` (à remplacer par route nommée typée).
- Contenu et composants : Libellé, type, montant, seuil.
- Actions et CTA : Configurer, approuver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E051 — Devis
- Route logique : `screen/051` (à remplacer par route nommée typée).
- Contenu et composants : Client, lignes, durée validité, total.
- Actions et CTA : Calculer, partager, convertir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 06 — Commandes, photos et identification (20 écrans)

Accès indicatif : Réceptionniste / responsable agence. Contrôle de permission par action obligatoire.

#### E052 — Liste commandes
- Route logique : `screen/052` (à remplacer par route nommée typée).
- Contenu et composants : Recherche, statuts, date, agence.
- Actions et CTA : Filtrer, ouvrir, créer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E053 — Choix client commande
- Route logique : `screen/053` (à remplacer par route nommée typée).
- Contenu et composants : Recherche, résultats, nouveau client.
- Actions et CTA : Sélectionner, créer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E054 — Brouillon commande
- Route logique : `screen/054` (à remplacer par route nommée typée).
- Contenu et composants : Client, lignes, nombre pièces, total provisoire.
- Actions et CTA : Ajouter article, sauvegarder.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E055 — Sélection articles
- Route logique : `screen/055` (à remplacer par route nommée typée).
- Contenu et composants : Catégories, recherche, tarifs, quantité.
- Actions et CTA : Ajouter au panier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E056 — Configuration article
- Route logique : `screen/056` (à remplacer par route nommée typée).
- Contenu et composants : Service, quantité, couleur, matière, marque facultative, défauts, accessoires.
- Actions et CTA : Valider ligne.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E057 — Pesée linge
- Route logique : `screen/057` (à remplacer par route nommée typée).
- Contenu et composants : Poids net, tare, tarif/kg, précision.
- Actions et CTA : Calculer, confirmer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E058 — Capture photo
- Route logique : `screen/058` (à remplacer par route nommée typée).
- Contenu et composants : Viseur, flash, angle, consignes.
- Actions et CTA : Photographier, reprendre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E059 — Galerie vêtement
- Route logique : `screen/059` (à remplacer par route nommée typée).
- Contenu et composants : Photos avant/après, date, état transfert.
- Actions et CTA : Agrandir, ajouter, supprimer si autorisé.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E060 — Inspection initiale
- Route logique : `screen/060` (à remplacer par route nommée typée).
- Contenu et composants : Taches, déchirures, accessoires, notes.
- Actions et CTA : Enregistrer défaut, confirmer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E061 — Identification pièce
- Route logique : `screen/061` (à remplacer par route nommée typée).
- Contenu et composants : Code individuel, ligne, rang, photo.
- Actions et CTA : Générer code, scanner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E062 — Récapitulatif commande
- Route logique : `screen/062` (à remplacer par route nommée typée).
- Contenu et composants : Articles, tarifs figés, remises, taxes, livraison, échéance.
- Actions et CTA : Recalculer, confirmer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E063 — Acompte et paiement dépôt
- Route logique : `screen/063` (à remplacer par route nommée typée).
- Contenu et composants : Total, montant reçu, mode, référence.
- Actions et CTA : Encaisser, ignorer acompte.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E064 — Confirmation dépôt
- Route logique : `screen/064` (à remplacer par route nommée typée).
- Contenu et composants : Numéro serveur, état, documents.
- Actions et CTA : Imprimer, partager, ouvrir fiche.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E065 — Détail commande
- Route logique : `screen/065` (à remplacer par route nommée typée).
- Contenu et composants : Client, pièces, timeline, paiement, documents.
- Actions et CTA : Action selon statut, imprimer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E066 — Modification commande
- Route logique : `screen/066` (à remplacer par route nommée typée).
- Contenu et composants : Lignes modifiables, justification, impact.
- Actions et CTA : Soumettre, approuver si nécessaire.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E067 — Annulation commande
- Route logique : `screen/067` (à remplacer par route nommée typée).
- Contenu et composants : Motif, pièces, remboursements associés.
- Actions et CTA : Demander, confirmer avec droit.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E068 — Brouillons enregistrés
- Route logique : `screen/068` (à remplacer par route nommée typée).
- Contenu et composants : Date, client, état synchronisation.
- Actions et CTA : Reprendre, abandonner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E069 — Commandes urgentes et retards
- Route logique : `screen/069` (à remplacer par route nommée typée).
- Contenu et composants : Échéances, priorité, étape bloquante.
- Actions et CTA : Affecter, replanifier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E070 — Scanner universel
- Route logique : `screen/070` (à remplacer par route nommée typée).
- Contenu et composants : Viseur, saisie manuelle.
- Actions et CTA : Scanner QR/code-barres, ouvrir fiche.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E071 — Fiche individuelle vêtement
- Route logique : `screen/071` (à remplacer par route nommée typée).
- Contenu et composants : Code, photos, traitement, historique.
- Actions et CTA : Changer étape autorisée, réimprimer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 07 — Impression et documents (9 écrans)

Accès indicatif : Réceptionniste / administrateur matériel. Contrôle de permission par action obligatoire.

#### E072 — Imprimantes
- Route logique : `screen/072` (à remplacer par route nommée typée).
- Contenu et composants : Appareils, connexion, profil, état.
- Actions et CTA : Découvrir, sélectionner, tester.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E073 — Configuration imprimante
- Route logique : `screen/073` (à remplacer par route nommée typée).
- Contenu et composants : Bluetooth/USB/Wi-Fi, protocole, largeur, encodage.
- Actions et CTA : Connecter, enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E074 — Test impression
- Route logique : `screen/074` (à remplacer par route nommée typée).
- Contenu et composants : Modèle test, caractères, QR.
- Actions et CTA : Imprimer test, confirmer lisibilité.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E075 — Aperçu reçu
- Route logique : `screen/075` (à remplacer par route nommée typée).
- Contenu et composants : Logo, client, lignes, total, acompte, solde, QR.
- Actions et CTA : Imprimer, partager PDF.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E076 — Aperçu facture
- Route logique : `screen/076` (à remplacer par route nommée typée).
- Contenu et composants : Numéro, mentions, lignes, taxes, total.
- Actions et CTA : Générer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E077 — Aperçu étiquette
- Route logique : `screen/077` (à remplacer par route nommée typée).
- Contenu et composants : Code pièce, QR, service, rang, format.
- Actions et CTA : Imprimer, ajuster format.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E078 — Impression en lot
- Route logique : `screen/078` (à remplacer par route nommée typée).
- Contenu et composants : Pièces sélectionnées, quantité, imprimante.
- Actions et CTA : Lancer lot, reprendre échec.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E079 — File d'impression
- Route logique : `screen/079` (à remplacer par route nommée typée).
- Contenu et composants : Travaux, tentatives, erreurs.
- Actions et CTA : Réessayer, annuler travail.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E080 — Historique documents
- Route logique : `screen/080` (à remplacer par route nommée typée).
- Contenu et composants : Type, numéro, date, auteur.
- Actions et CTA : Consulter, réimprimer duplicata.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 08 — Atelier et production (13 écrans)

Accès indicatif : Agents atelier / contrôleur qualité. Contrôle de permission par action obligatoire.

#### E081 — Kanban atelier
- Route logique : `screen/081` (à remplacer par route nommée typée).
- Contenu et composants : Colonnes par étape, pièces, urgences.
- Actions et CTA : Filtrer, déplacer avec validation.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E082 — File de tri
- Route logique : `screen/082` (à remplacer par route nommée typée).
- Contenu et composants : Pièces reçues, type, contraintes.
- Actions et CTA : Scanner, affecter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E083 — Lots lavage
- Route logique : `screen/083` (à remplacer par route nommée typée).
- Contenu et composants : Composition, capacité, programme.
- Actions et CTA : Créer lot, lancer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E084 — Fiche lavage
- Route logique : `screen/084` (à remplacer par route nommée typée).
- Contenu et composants : Pièces, programme validé, opérateur, heure.
- Actions et CTA : Démarrer, terminer, signaler incident.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E085 — Nettoyage à sec
- Route logique : `screen/085` (à remplacer par route nommée typée).
- Contenu et composants : Pièces compatibles, consignes, état.
- Actions et CTA : Affecter, confirmer traitement.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E086 — Séchage
- Route logique : `screen/086` (à remplacer par route nommée typée).
- Contenu et composants : Lot, durée prévue, consignes.
- Actions et CTA : Démarrer, terminer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E087 — Repassage
- Route logique : `screen/087` (à remplacer par route nommée typée).
- Contenu et composants : Pièces, matière, consignes, priorité.
- Actions et CTA : Prendre tâche, terminer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E088 — Contrôle qualité
- Route logique : `screen/088` (à remplacer par route nommée typée).
- Contenu et composants : Photos, checklist, défauts, résultat.
- Actions et CTA : Accepter, refuser, créer reprise.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E089 — Reprise traitement
- Route logique : `screen/089` (à remplacer par route nommée typée).
- Contenu et composants : Motif, étape cible, responsable.
- Actions et CTA : Affecter, clôturer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E090 — Emballage
- Route logique : `screen/090` (à remplacer par route nommée typée).
- Contenu et composants : Pièces validées, nombre, emballage.
- Actions et CTA : Scanner, confirmer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E091 — Rangement
- Route logique : `screen/091` (à remplacer par route nommée typée).
- Contenu et composants : Emplacement, rayon, casier, pièces.
- Actions et CTA : Affecter emplacement, déplacer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E092 — Incidents atelier
- Route logique : `screen/092` (à remplacer par route nommée typée).
- Contenu et composants : Type, pièce, gravité, photos.
- Actions et CTA : Déclarer, résoudre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E093 — Planning atelier
- Route logique : `screen/093` (à remplacer par route nommée typée).
- Contenu et composants : Employés, tâches, charge, échéance.
- Actions et CTA : Réaffecter, planifier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 09 — Retrait et livraison (8 écrans)

Accès indicatif : Réceptionniste / livreur. Contrôle de permission par action obligatoire.

#### E094 — Prêts à retirer
- Route logique : `screen/094` (à remplacer par route nommée typée).
- Contenu et composants : Commandes prêtes, date, solde.
- Actions et CTA : Notifier, ouvrir retrait.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E095 — Retrait comptoir
- Route logique : `screen/095` (à remplacer par route nommée typée).
- Contenu et composants : QR commande, identité, pièces, solde.
- Actions et CTA : Vérifier, encaisser, remettre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E096 — Retrait partiel
- Route logique : `screen/096` (à remplacer par route nommée typée).
- Contenu et composants : Pièces prêtes, sélection, solde selon règle.
- Actions et CTA : Confirmer remise partielle.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E097 — Preuve de remise
- Route logique : `screen/097` (à remplacer par route nommée typée).
- Contenu et composants : Signature ou preuve autorisée, date, agent.
- Actions et CTA : Enregistrer, clôturer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E098 — Demandes livraison
- Route logique : `screen/098` (à remplacer par route nommée typée).
- Contenu et composants : Adresse, contact, créneau, frais.
- Actions et CTA : Accepter, affecter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E099 — Tournées livraison
- Route logique : `screen/099` (à remplacer par route nommée typée).
- Contenu et composants : Arrêts, livreur, état.
- Actions et CTA : Réordonner, démarrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E100 — Détail livraison
- Route logique : `screen/100` (à remplacer par route nommée typée).
- Contenu et composants : Adresse, pièces, contact, solde.
- Actions et CTA : Appeler, confirmer, signaler échec.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E101 — Échec livraison
- Route logique : `screen/101` (à remplacer par route nommée typée).
- Contenu et composants : Motif, preuve, créneau suivant.
- Actions et CTA : Replanifier, retourner agence.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 10 — Caisse et paiements (10 écrans)

Accès indicatif : Caissier / responsable autorisé. Contrôle de permission par action obligatoire.

#### E102 — Ouverture caisse
- Route logique : `screen/102` (à remplacer par route nommée typée).
- Contenu et composants : Agence, caisse, fond initial.
- Actions et CTA : Ouvrir session.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E103 — Caisse active
- Route logique : `screen/103` (à remplacer par route nommée typée).
- Contenu et composants : Solde théorique, mouvements, session.
- Actions et CTA : Encaisser, sortir fonds.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E104 — Encaissement
- Route logique : `screen/104` (à remplacer par route nommée typée).
- Contenu et composants : Facture, montant, mode, référence.
- Actions et CTA : Confirmer paiement réel.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E105 — Paiement mixte
- Route logique : `screen/105` (à remplacer par route nommée typée).
- Contenu et composants : Modes, montants partiels, reste.
- Actions et CTA : Valider ventilation.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E106 — Paiement Mobile Money
- Route logique : `screen/106` (à remplacer par route nommée typée).
- Contenu et composants : Fournisseur, référence, état serveur.
- Actions et CTA : Initier, vérifier statut.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E107 — Historique transactions
- Route logique : `screen/107` (à remplacer par route nommée typée).
- Contenu et composants : Date, référence, mode, état.
- Actions et CTA : Filtrer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E108 — Remboursement
- Route logique : `screen/108` (à remplacer par route nommée typée).
- Contenu et composants : Paiement original, motif, montant.
- Actions et CTA : Demander, approuver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E109 — Entrées et sorties caisse
- Route logique : `screen/109` (à remplacer par route nommée typée).
- Contenu et composants : Type, montant, motif, justificatif.
- Actions et CTA : Enregistrer mouvement.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E110 — Clôture caisse
- Route logique : `screen/110` (à remplacer par route nommée typée).
- Contenu et composants : Comptage réel, solde théorique, écart.
- Actions et CTA : Justifier, clôturer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E111 — Rapprochement paiements
- Route logique : `screen/111` (à remplacer par route nommée typée).
- Contenu et composants : Transactions internes et fournisseur.
- Actions et CTA : Associer, signaler anomalie.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 11 — Comptabilité (13 écrans)

Accès indicatif : Comptable / propriétaire autorisé. Contrôle de permission par action obligatoire.

#### E112 — Plan comptable
- Route logique : `screen/112` (à remplacer par route nommée typée).
- Contenu et composants : Comptes, classe, libellé, état.
- Actions et CTA : Créer, modifier si autorisé.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E113 — Journaux comptables
- Route logique : `screen/113` (à remplacer par route nommée typée).
- Contenu et composants : Type, période, total débit/crédit.
- Actions et CTA : Filtrer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E114 — Saisie écriture
- Route logique : `screen/114` (à remplacer par route nommée typée).
- Contenu et composants : Date, pièce, lignes débit/crédit.
- Actions et CTA : Contrôler équilibre, comptabiliser.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E115 — Détail écriture
- Route logique : `screen/115` (à remplacer par route nommée typée).
- Contenu et composants : Référence, comptes, auteur, justificatif.
- Actions et CTA : Consulter, contrepasser.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E116 — Grand livre
- Route logique : `screen/116` (à remplacer par route nommée typée).
- Contenu et composants : Compte, période, mouvements, solde.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E117 — Balance générale
- Route logique : `screen/117` (à remplacer par route nommée typée).
- Contenu et composants : Comptes, débit, crédit, solde.
- Actions et CTA : Générer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E118 — Créances et dettes
- Route logique : `screen/118` (à remplacer par route nommée typée).
- Contenu et composants : Tiers, échéances, solde.
- Actions et CTA : Filtrer, rapprocher.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E119 — Charges et dépenses
- Route logique : `screen/119` (à remplacer par route nommée typée).
- Contenu et composants : Catégorie, montant, date, justificatif.
- Actions et CTA : Enregistrer, approuver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E120 — Immobilisations
- Route logique : `screen/120` (à remplacer par route nommée typée).
- Contenu et composants : Équipement, valeur, date, durée.
- Actions et CTA : Enregistrer, calculer amortissement.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E121 — Bilan
- Route logique : `screen/121` (à remplacer par route nommée typée).
- Contenu et composants : Actif, passif, période.
- Actions et CTA : Générer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E122 — Compte de résultat
- Route logique : `screen/122` (à remplacer par route nommée typée).
- Contenu et composants : Produits, charges, résultat.
- Actions et CTA : Générer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E123 — Clôture comptable
- Route logique : `screen/123` (à remplacer par route nommée typée).
- Contenu et composants : Période, contrôles, anomalies.
- Actions et CTA : Valider, clôturer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E124 — Fiscalité et exports
- Route logique : `screen/124` (à remplacer par route nommée typée).
- Contenu et composants : Taxes configurées, période, documents.
- Actions et CTA : Calculer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 12 — Stocks et achats (8 écrans)

Accès indicatif : Gestionnaire stock. Contrôle de permission par action obligatoire.

#### E125 — Stock consommables
- Route logique : `screen/125` (à remplacer par route nommée typée).
- Contenu et composants : Produit, quantité, unité, seuil.
- Actions et CTA : Rechercher, ouvrir fiche.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E126 — Fiche produit stock
- Route logique : `screen/126` (à remplacer par route nommée typée).
- Contenu et composants : Nom, unité, coût, seuil, fournisseur.
- Actions et CTA : Modifier, consulter mouvements.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E127 — Mouvement stock
- Route logique : `screen/127` (à remplacer par route nommée typée).
- Contenu et composants : Entrée/sortie, quantité, motif, lot.
- Actions et CTA : Enregistrer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E128 — Inventaire
- Route logique : `screen/128` (à remplacer par route nommée typée).
- Contenu et composants : Quantité théorique, réelle, écart.
- Actions et CTA : Compter, ajuster avec droit.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E129 — Fournisseurs
- Route logique : `screen/129` (à remplacer par route nommée typée).
- Contenu et composants : Contacts, produits, dettes.
- Actions et CTA : Créer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E130 — Commande fournisseur
- Route logique : `screen/130` (à remplacer par route nommée typée).
- Contenu et composants : Lignes, quantité, prix, livraison.
- Actions et CTA : Soumettre, approuver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E131 — Réception achat
- Route logique : `screen/131` (à remplacer par route nommée typée).
- Contenu et composants : Commande, quantité reçue, écart.
- Actions et CTA : Confirmer, générer mouvement.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E132 — Alertes stock
- Route logique : `screen/132` (à remplacer par route nommée typée).
- Contenu et composants : Ruptures, seuils, péremption si applicable.
- Actions et CTA : Créer demande achat.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 13 — Personnel et équipements (7 écrans)

Accès indicatif : Responsable agence / administrateur. Contrôle de permission par action obligatoire.

#### E133 — Liste personnel
- Route logique : `screen/133` (à remplacer par route nommée typée).
- Contenu et composants : Nom, rôle, agence, statut.
- Actions et CTA : Inviter, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E134 — Fiche employé
- Route logique : `screen/134` (à remplacer par route nommée typée).
- Contenu et composants : Identité professionnelle, rôle, affectation.
- Actions et CTA : Modifier, désactiver accès.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E135 — Planning personnel
- Route logique : `screen/135` (à remplacer par route nommée typée).
- Contenu et composants : Créneaux, agents, absences.
- Actions et CTA : Affecter, modifier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E136 — Pointage
- Route logique : `screen/136` (à remplacer par route nommée typée).
- Contenu et composants : Employé, heure, agence.
- Actions et CTA : Pointer entrée/sortie.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E137 — Performance équipe
- Route logique : `screen/137` (à remplacer par route nommée typée).
- Contenu et composants : Tâches, qualité, délais.
- Actions et CTA : Filtrer, consulter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E138 — Équipements
- Route logique : `screen/138` (à remplacer par route nommée typée).
- Contenu et composants : Machine, état, agence.
- Actions et CTA : Ajouter, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E139 — Maintenance
- Route logique : `screen/139` (à remplacer par route nommée typée).
- Contenu et composants : Machine, échéance, incident.
- Actions et CTA : Planifier, clôturer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 14 — Rapports (5 écrans)

Accès indicatif : Propriétaire / responsable / comptable selon rapport. Contrôle de permission par action obligatoire.

#### E140 — Rapports ventes
- Route logique : `screen/140` (à remplacer par route nommée typée).
- Contenu et composants : Période, services, chiffre d’affaires.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E141 — Rapports production
- Route logique : `screen/141` (à remplacer par route nommée typée).
- Contenu et composants : Volumes, délais, reprises.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E142 — Rapports clients
- Route logique : `screen/142` (à remplacer par route nommée typée).
- Contenu et composants : Récurrence, créances, fidélité.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E143 — Rentabilité
- Route logique : `screen/143` (à remplacer par route nommée typée).
- Contenu et composants : Recettes, coûts affectés, marge.
- Actions et CTA : Comparer périodes, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E144 — Rapports multi-agences
- Route logique : `screen/144` (à remplacer par route nommée typée).
- Contenu et composants : Agences, indicateurs, période.
- Actions et CTA : Comparer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 15 — Notifications et portail client (8 écrans)

Accès indicatif : Client pour ses données / personnel autorisé. Contrôle de permission par action obligatoire.

#### E145 — Notifications
- Route logique : `screen/145` (à remplacer par route nommée typée).
- Contenu et composants : Messages, état lu, catégorie.
- Actions et CTA : Ouvrir, marquer lu.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E146 — Préférences notifications
- Route logique : `screen/146` (à remplacer par route nommée typée).
- Contenu et composants : Canaux, consentements, catégories.
- Actions et CTA : Activer, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E147 — Modèles messages
- Route logique : `screen/147` (à remplacer par route nommée typée).
- Contenu et composants : Événement, texte, variables.
- Actions et CTA : Prévisualiser, sauvegarder.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E148 — Historique envois
- Route logique : `screen/148` (à remplacer par route nommée typée).
- Contenu et composants : Canal, destinataire masqué, état.
- Actions et CTA : Filtrer, réessayer si autorisé.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E149 — Portail client commandes
- Route logique : `screen/149` (à remplacer par route nommée typée).
- Contenu et composants : Commandes personnelles, statuts, échéances.
- Actions et CTA : Ouvrir détail, suivre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E150 — Portail client détail
- Route logique : `screen/150` (à remplacer par route nommée typée).
- Contenu et composants : Pièces, étapes, reçu, solde.
- Actions et CTA : Télécharger, contacter pressing.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E151 — Portail client paiement
- Route logique : `screen/151` (à remplacer par route nommée typée).
- Contenu et composants : Solde, méthode, état.
- Actions et CTA : Initier paiement réel.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E152 — Réclamation client
- Route logique : `screen/152` (à remplacer par route nommée typée).
- Contenu et composants : Commande, motif, message, photo facultative.
- Actions et CTA : Envoyer, suivre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 16 — Intelligence artificielle (5 écrans)

Accès indicatif : Personnel autorisé selon usage. Contrôle de permission par action obligatoire.

#### E153 — Assistant IA
- Route logique : `screen/153` (à remplacer par route nommée typée).
- Contenu et composants : Question, contexte autorisé, réponse sourcée interne.
- Actions et CTA : Demander, vérifier suggestion.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E154 — Reconnaissance vêtement
- Route logique : `screen/154` (à remplacer par route nommée typée).
- Contenu et composants : Photo, catégories suggérées, confiance.
- Actions et CTA : Accepter, corriger, rejeter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E155 — Analyse anomalies
- Route logique : `screen/155` (à remplacer par route nommée typée).
- Contenu et composants : Alertes, éléments justificatifs, période.
- Actions et CTA : Examiner, classer.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E156 — Prévisions et recommandations
- Route logique : `screen/156` (à remplacer par route nommée typée).
- Contenu et composants : Charge, stock, hypothèses, disponibilité données.
- Actions et CTA : Consulter, accepter action séparément.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E157 — Paramètres IA
- Route logique : `screen/157` (à remplacer par route nommée typée).
- Contenu et composants : Consentements, usages, limites.
- Actions et CTA : Activer, désactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.


### 17 — Super-administration et fiabilité (13 écrans)

Accès indicatif : Super-admin pour SaaS ; utilisateur pour paramètres personnels. Contrôle de permission par action obligatoire.

#### E158 — Entreprises SaaS
- Route logique : `screen/158` (à remplacer par route nommée typée).
- Contenu et composants : Nom, statut, abonnement, date.
- Actions et CTA : Filtrer, ouvrir.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E159 — Détail entreprise SaaS
- Route logique : `screen/159` (à remplacer par route nommée typée).
- Contenu et composants : Métadonnées, modules, état technique.
- Actions et CTA : Suspendre selon procédure, réactiver.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E160 — Plans SaaS
- Route logique : `screen/160` (à remplacer par route nommée typée).
- Contenu et composants : Prix, limites, modules, version.
- Actions et CTA : Créer version, publier.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E161 — Facturation SaaS
- Route logique : `screen/161` (à remplacer par route nommée typée).
- Contenu et composants : Factures abonnement, échéances, paiements.
- Actions et CTA : Consulter, rapprocher.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E162 — Incidents techniques
- Route logique : `screen/162` (à remplacer par route nommée typée).
- Contenu et composants : Service, gravité, état, identifiant.
- Actions et CTA : Affecter, résoudre.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E163 — Audit global
- Route logique : `screen/163` (à remplacer par route nommée typée).
- Contenu et composants : Événements autorisés, acteur, tenant.
- Actions et CTA : Filtrer, exporter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E164 — Synchronisation
- Route logique : `screen/164` (à remplacer par route nommée typée).
- Contenu et composants : Dernier succès, file locale, erreurs.
- Actions et CTA : Synchroniser, résoudre conflit.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E165 — Résolution conflits
- Route logique : `screen/165` (à remplacer par route nommée typée).
- Contenu et composants : Version locale/serveur, champs, auteur.
- Actions et CTA : Choisir selon droits, abandonner.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E166 — Paramètres application
- Route logique : `screen/166` (à remplacer par route nommée typée).
- Contenu et composants : Langue, thème, accessibilité, agence.
- Actions et CTA : Modifier, sauvegarder.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E167 — Sauvegardes et restauration
- Route logique : `screen/167` (à remplacer par route nommée typée).
- Contenu et composants : Date, périmètre, état, procédure.
- Actions et CTA : Demander export, lancer restauration autorisée.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E168 — Confidentialité et données
- Route logique : `screen/168` (à remplacer par route nommée typée).
- Contenu et composants : Consentements, conservation, demandes.
- Actions et CTA : Exporter données autorisées, demander suppression.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E169 — Aide et support
- Route logique : `screen/169` (à remplacer par route nommée typée).
- Contenu et composants : FAQ, contact, tickets.
- Actions et CTA : Créer ticket, consulter.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

#### E170 — Erreur et maintenance
- Route logique : `screen/170` (à remplacer par route nommée typée).
- Contenu et composants : Message clair, identifiant incident, état connexion.
- Actions et CTA : Réessayer, retourner accueil.
- Recette : vérifier affichage des données autorisées, chaque action indiquée, erreur réseau, refus de permission et conservation de l’état après rotation.

## Parcours et règles spécifiques
- Dépôt : choix client → brouillon → articles → photos/inspection → identification → récapitulatif → acompte → confirmation → impression. Chaque pièce physique a son identifiant ; les tarifs sont figés à validation. Une panne imprimante ne recrée jamais une commande.
- Atelier : scan → tri → traitement adapté → contrôle qualité → emballage → rangement → prêt. Une reprise renvoie vers l’étape autorisée avec motif.
- Retrait : scan → vérification des pièces → solde → preuve de remise. Ne pas marquer livré avant preuve ; exceptions de crédit autorisées et auditées.
- Finance : ouverture → mouvements → rapprochement → comptage → clôture. Écritures équilibrées, immuables après validation, correction par contrepassation.
- Hors ligne : brouillons et photos en file locale, badge en attente ; pas de confirmation fictive de paiement ni numéro définitif inventé. Conflits financiers traités serveur.
- Imprimantes : profils 58/80 mm ESC/POS et étiquettes selon SDK/TSPL/ZPL réellement supportés ; test matériel indispensable. Étiquettes résistantes au procédé ou identifiant fixé hors cycle selon équipement.

## Consigne Google AI Studio
Implémenter chaque écran avec sa route, son ViewModel, états UI, permissions, repository réel, validations, interactions et tests Compose. Relier les 318 fonctionnalités du cahier initial aux identifiants E dans une matrice de traçabilité ; ne pas considérer cette matrice comme déjà réalisée. Ne supprimer aucune fonctionnalité antérieure. Tester sur téléphone et tablette, avec données de test isolées, puis valider Firebase, imprimante réelle, paiements et comptabilité avant publication.
