# 24: Android — mises à jour proposées via le Play Store

**What to build:** Dans la variante `play`, l'app signale qu'une nouvelle version est disponible sur le Play Store et propose de l'installer (Play In-App Updates, mode « flexible »), en remplacement de l'updater GitHub.

**Blocked by:** 15

**Status:** ready-for-agent

- [ ] Dépendance `com.google.android.play:app-update-ktx` en `playImplementation`
- [ ] Vérification au retour au premier plan, comme l'updater GitHub ; mode flexible (téléchargement en arrière-plan, pastille « Redémarrer pour mettre à jour »)
- [ ] Mode immédiat réservé aux versions marquées prioritaires (`inAppUpdatePriority` ≥ 4 envoyé par le workflow du ticket 18)
- [ ] Même pastille discrète que la mise à jour GitHub (`UpdateUi`), aucune popup forcée
- [ ] Testé avec le partage interne d'apps (internal app sharing) du Play Store
