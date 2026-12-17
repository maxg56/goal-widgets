# Publier Goal Widgets sur le Play Store

Ce guide va de zéro à la mise en production. Les étapes marquées 👤 se font à la main (Play Console,
GitHub) ; tout le reste est déjà dans le dépôt.

| Quoi | Où |
|---|---|
| Fiche du store (titres, descriptions, icône, bannière, captures) | `android/app/src/main/play/` |
| Notes de version | `android/app/src/main/play/release-notes/<langue>/default.txt` |
| Politique de confidentialité | `docs/privacy-policy.md` |
| Build + envoi automatique | `.github/workflows/android-play.yml` |

## 1. 👤 Clé d'envoi (une seule fois)

Le Play Store signe l'app avec sa propre clé (Play App Signing). Nous ne gérons que la **clé d'envoi**,
qui prouve que l'AAB vient de nous.

```bash
keytool -genkeypair -v -keystore goal-widgets-upload.jks -alias upload \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 goal-widgets-upload.jks > upload.b64   # contenu du secret PLAY_UPLOAD_KEYSTORE_BASE64
```

- **Ne jamais commiter** ce fichier. Le garder avec ses mots de passe dans un gestionnaire de mots
  de passe. En cas de perte : Play Console → Intégrité de l'app → « Demander la réinitialisation de
  la clé d'importation ».
- Secrets GitHub (Settings → Secrets and variables → Actions) : `PLAY_UPLOAD_KEYSTORE_BASE64`,
  `PLAY_UPLOAD_STORE_PASSWORD`, `PLAY_UPLOAD_KEY_ALIAS` (`upload`), `PLAY_UPLOAD_KEY_PASSWORD`.

## 2. 👤 Politique de confidentialité en ligne

La Play Console exige une URL publique. Le plus simple : GitHub Pages.

1. Settings → Pages → *Deploy from a branch* → `main` / `/docs`.
2. URL obtenue : `https://maxg56.github.io/goal-widgets/privacy-policy` (vérifier qu'elle s'ouvre).

## 3. 👤 Créer l'app dans la Play Console

1. *Créer une application* : nom « Goal Widgets », langue par défaut **français (fr-FR)**, application,
   gratuite.
2. *Configurer l'application* (tableau de bord), réponses pour cette app :
   - **Politique de confidentialité** : l'URL de l'étape 2.
   - **Accès à l'application** : toutes les fonctionnalités sont accessibles sans restriction.
   - **Annonces** : non, l'app ne contient pas de publicité.
   - **Classification du contenu** : questionnaire IARC, catégorie « Utilitaire / productivité »,
     réponses « non » partout (pas de violence, pas d'échanges entre utilisateurs, pas d'achats).
   - **Public cible** : 13 ans et plus (éviter 12 ans et moins, qui impose la règle « Familles »).
   - **Sécurité des données** : *Aucune donnée collectée ni partagée*. L'app n'a pas la permission
     Internet ; la sauvegarde Android est gérée par le système (déclarée comme telle dans la politique).
   - **Application gouvernementale / financière / santé** : non.
3. Catégorie : **Productivité**. Coordonnées : une adresse e-mail de contact (obligatoire, publique).

## 4. Premier AAB (à la main)

L'API du Play Store ne peut pas envoyer le tout premier build d'une app.

1. 👤 Actions → **Android Play** → *Run workflow* avec `upload` décoché.
2. Télécharger l'artefact `.aab` de l'exécution.
3. 👤 Play Console → Tester → **Tests internes** → Créer une release → déposer l'AAB → accepter Play
   App Signing → enregistrer et publier auprès des testeurs internes.

## 5. 👤 Compte de service (envoi automatique)

1. Google Cloud Console : créer un projet, activer **Google Play Android Developer API**, créer un
   compte de service et une clé JSON.
2. Play Console → Utilisateurs et autorisations → inviter l'e-mail du compte de service, **pour cette
   app uniquement**, avec « Publier des versions sur les pistes de test » et « Gérer les versions de
   production ».
3. Secret GitHub `PLAY_SERVICE_ACCOUNT_JSON` = contenu du fichier JSON. Supprimer le fichier local.

Ensuite :

- `git tag v1.0.0 && git push origin v1.0.0` → tests, AAB, envoi sur la piste **internal** ;
- ou Actions → Android Play → *Run workflow* : piste (`internal` / `alpha` / `beta` / `production`),
  statut (`draft` tant que l'app n'a jamais été publiée, `completed` ensuite), envoi de la fiche.

La fiche (`app/src/main/play/`) part avec l'option *listing*. Pour reprendre dans le dépôt des textes
modifiés dans la console : `./gradlew bootstrapListing`.

## 6. 👤 Test fermé obligatoire (compte personnel récent)

Les comptes développeur **personnels créés après novembre 2023** doivent faire un test fermé avec
**au moins 12 testeurs inscrits pendant 14 jours d'affilée** avant de pouvoir demander l'accès à la
production.

1. Tester → **Tests fermés** (piste `alpha`) → liste de testeurs par e-mail ou Google Group.
2. Envoyer le lien d'inscription. Les testeurs doivent **rester inscrits** les 14 jours (prévoir
   15–20 personnes : certaines se désinscrivent) et utiliser l'app : Google regarde l'engagement.
3. Publier régulièrement des mises à jour pendant le test (workflow, piste `alpha`) et noter les
   retours : Google les demande dans le formulaire d'accès à la production.
4. Après 14 jours : Tableau de bord → **Demander l'accès à la production**.

## 7. 👤 Mise en production

1. Workflow avec `track: production`, `status: draft`, puis dans la console : déploiement progressif
   (20 % → 50 % → 100 %) en surveillant **Android Vitals** (plantages < 1,09 %, ANR < 0,47 %).
2. Les mises à jour suivantes : nouveau tag `vX.Y.Z` (piste internal) puis *Promouvoir* dans la
   console, ou workflow direct sur `production` avec `status: completed`.

## Anciennes installations depuis GitHub

Les APK publiés auparavant sur GitHub étaient signés avec une autre clé : le Play Store ne peut pas
les mettre à jour. Parcours à indiquer aux personnes concernées :

1. Dans l'ancienne app : ⋮ → **Exporter** (tout est inclus : séries, « chaque année », archives,
   réglages de notification).
2. Désinstaller l'ancienne app, installer celle du Play Store.
3. ⋮ → **Importer** le fichier, puis reposer les widgets.

## Captures d'écran

Les captures de `phone-screenshots/` sont des rendus des widgets (`WidgetScreenshots`, Robolectric)
mis en page en 1080 × 1920. Pour les refaire : récupérer `widget-screenshots.zip` d'une pré-release
`preview-*` (sous-dossiers `en/` et `fr/`) et remplacer les images en gardant ce format (2 à 8
captures, PNG ou JPEG, 16:9 ou 9:16). Une fiche sans captures propres reprend celles de la langue
par défaut (fr-FR) : ajouter `listings/en-US/graphics/phone-screenshots/` à partir de `en/`.
