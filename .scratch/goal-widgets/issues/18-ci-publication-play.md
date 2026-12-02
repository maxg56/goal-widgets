# 18: CI — publication automatique sur le Play Store (piste de test)

**What to build:** Un workflow GitHub Actions `android-play.yml`, déclenché à la main ou par un tag `v*`, qui lance les tests, construit l'AAB `playRelease` signé (ticket 16) et l'envoie sur une piste du Play Store (`internal` par défaut) avec les notes de version.

**Blocked by:** 15, 16, 19 (l'app doit exister dans la Play Console, et le tout premier AAB doit être envoyé à la main)

**Status:** ready-for-agent

- [ ] Compte de service Google Cloud avec accès limité à l'app dans la Play Console ; clé JSON dans le secret `PLAY_SERVICE_ACCOUNT_JSON`
- [ ] Envoi via l'API Google Play Developer (action `r0adkll/upload-google-play` épinglée par SHA, ou Gradle Play Publisher)
- [ ] Choix de la piste en entrée du workflow : `internal` / `alpha` (test fermé) / `production`, avec `status: draft` pour la production
- [ ] Notes de version en français (et en anglais si le ticket 21 est fait) lues depuis `android/app/src/play/whatsnew/`
- [ ] Le keystore et la clé JSON sont supprimés en fin de job (`if: always()`)
- [ ] Le workflow `android-release.yml` (GitHub) reste inchangé et ne construit que la variante `github`
