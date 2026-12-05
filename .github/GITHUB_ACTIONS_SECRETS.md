# Configuration des Secrets GitHub Actions

Ne committez **jamais** le fichier `*-firebase-adminsdk-*.json` ni votre keystore `.jks` dans le dépôt Git.
Ajoutez-les uniquement dans **GitHub → Settings → Secrets and variables → Actions → New repository secret**.

## Secrets requis

| Nom du secret | Contenu à coller | Utilisé par |
|---|---|---|
| `GOOGLE_SERVICES_JSON` | Contenu complet du fichier `google-services.json` | `notify.yml`, `android-ci.yml` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | Contenu complet d'une **nouvelle** clé privée JSON Firebase Admin SDK (compte de service `firebase-adminsdk-fbsvc@...`) | `notify.yml` (FCM v1), `firebase-rules.yml` |

## Secrets optionnels (pour signer un APK Release)

Si ces 3 secrets ne sont pas renseignés, `notify.yml` compile et publie automatiquement un APK **Debug** signé avec `debug.keystore.base64`.

| Nom du secret | Contenu |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | Sortie de `base64 -w 0 my-upload-key.jks` |
| `STORE_PASSWORD` | Mot de passe du keystore |
| `KEY_PASSWORD` | Mot de passe de la clé `upload` |

## Rotation de la clé Firebase Admin SDK (Important)

Si une clé privée `firebase-adminsdk` a été partagée dans un chat ou un dossier temporaire :
1. Ouvrez **Firebase Console → Paramètres du projet → Comptes de service** (ou **Google Cloud IAM → Comptes de service → Clés**).
2. Supprimez l'ancienne clé compromise (`d30dd210d1...`).
3. Cliquez sur **Générer une nouvelle clé privée** et collez le JSON généré uniquement dans le secret GitHub `FIREBASE_SERVICE_ACCOUNT_JSON`.
