# 17: Android — viser Android 16 (API 36) et mettre à jour les dépendances

**What to build:** Passer `compileSdk` et `targetSdk` à 36, comme l'exige Google pour publier une nouvelle app (date limite à vérifier dans la Play Console au moment de publier), et mettre à jour la chaîne de build et les bibliothèques. L'app doit se comporter exactement comme avant sur Android 8 → 16.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] `compileSdk = 36`, `targetSdk = 36` ; `minSdk` inchangé (26)
- [ ] AGP, Kotlin, KSP, Compose BOM, Room, Glance, Lifecycle, Activity, WorkManager en versions stables récentes (`libs.versions.toml`)
- [ ] Bord à bord (edge-to-edge) obligatoire en API 36 : vérifier tous les écrans (accueil, détail, formulaire, frise, aperçu d'un objectif partagé, configuration des widgets) — rien sous la barre d'état ni sous la barre de navigation
- [ ] Retour prédictif (predictive back) : navigation et boîtes de dialogue correctes
- [ ] Changements de comportement Android 16 relus (alarmes, notifications, widgets) ; les alarmes `setWindow` restent sans permission d'alarme exacte
- [ ] `./gradlew test` et les captures de widgets (`-Pscreenshots`) passent ; essai manuel sur émulateur API 26 et API 36
