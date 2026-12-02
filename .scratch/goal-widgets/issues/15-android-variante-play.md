# 15: Android — variante « play » sans mise à jour automatique

**What to build:** Une variante de build `play` (product flavor) destinée au Play Store, à côté de la variante `github` actuelle. La variante `play` ne contient ni l'updater GitHub (`update/AppUpdater.kt`, `UpdateUi.kt`, `UpdateInstallReceiver`) ni les permissions `REQUEST_INSTALL_PACKAGES`, `UPDATE_PACKAGES_WITHOUT_USER_ACTION` et `INTERNET`. Google interdit qu'une app distribuée par le Play Store se mette à jour par un autre canal (règle « Abus des appareils et des réseaux ») ; ces permissions entraînent un rejet.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

## Décision à prendre
- Garder la diffusion GitHub (deux variantes) **ou** passer au Play Store seul (on supprime alors l'updater). Par défaut : deux variantes.

- [ ] `flavorDimensions("distribution")` : `github` (`AUTO_UPDATE = true`, comportement actuel) et `play` (`AUTO_UPDATE = false`)
- [ ] Code de l'updater déplacé dans `src/github/` ; stub sans effet dans `src/play/` (même principe que `NotificationDebug` debug/release)
- [ ] Permissions d'installation et `INTERNET` déclarées uniquement dans `src/github/AndroidManifest.xml`
- [ ] La ligne « Version x · Rechercher une mise à jour » est masquée dans la variante `play` (la version reste affichée)
- [ ] La variante `preview` continue de fonctionner (CI preview inchangée côté utilisateur)
- [ ] Vérification : `aapt dump permissions` sur le build `playRelease` → aucune des trois permissions ; aucune classe `update.*` dans le dex
- [ ] `dependenciesInfo` réactivé pour la variante `play` (Google s'en sert pour signaler les SDK vulnérables)
