# 16: Android — clé d'envoi, Play App Signing et bundle AAB

**What to build:** Une chaîne de build qui produit un **Android App Bundle (AAB)** signé avec une vraie **clé d'envoi** (upload key), compatible avec Play App Signing. Aujourd'hui, la release est un APK signé avec la clé de debug de l'appareil, que le Play Store refuse.

**Blocked by:** 15

**Status:** ready-for-agent

## Points d'attention
- Les personnes qui ont installé l'APK GitHub (clé de debug) ne pourront pas installer la version Play par-dessus : signatures différentes. Parcours prévu : *Exporter* dans l'ancienne app → désinstaller → installer depuis le Play Store → *Importer*. L'export contient déjà toutes les données (séries, « chaque année », archivage, réglages de notification) : rien n'est perdu.
- La clé d'envoi n'est **jamais** commitée ; elle va dans les secrets GitHub (`PLAY_UPLOAD_KEYSTORE_BASE64`, `PLAY_UPLOAD_STORE_PASSWORD`, `PLAY_UPLOAD_KEY_ALIAS`, `PLAY_UPLOAD_KEY_PASSWORD`) et dans un coffre personnel (perte = procédure de réinitialisation auprès de Google).

- [ ] Génération de la clé d'envoi (`keytool`, RSA 4096, validité ≥ 25 ans), procédure documentée dans le README (sans aucun secret)
- [ ] `signingConfigs` : config `upload` lue depuis les variables d'environnement, utilisée par `playRelease`
- [ ] `./gradlew bundlePlayRelease` produit `app-play-release.aab`
- [ ] `versionCode` strictement croissant et indépendant du numéro d'exécution de la CI GitHub (ex. propriété `-PversionCode` fournie par le workflow Play, ou tag)
- [ ] `versionName` lisible pour les utilisateurs (ex. `1.4.0`), sans le SHA du commit
- [ ] Vérification locale : `bundletool build-apks` + installation sur émulateur
