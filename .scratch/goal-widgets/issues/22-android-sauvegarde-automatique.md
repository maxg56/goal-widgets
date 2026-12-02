# 22: Android — sauvegarde et restauration automatiques

**What to build:** Les objectifs sont restaurés automatiquement lors de l'installation sur un nouveau téléphone (sauvegarde Google du système) et lors d'un transfert d'appareil, sans export manuel. `allowBackup="true"` est déjà actif mais sans règles : on précise ce qui est sauvegardé.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] `res/xml/backup_rules.xml` (Android ≤ 11) et `res/xml/data_extraction_rules.xml` (Android 12+) : base Room et préférences (notifications, tri, unité des graphiques) incluses ; caches (`cache/shared/`, APK de mise à jour) exclus
- [ ] Au premier lancement après une restauration : reprogrammer les notifications et redessiner les widgets (`GoalWidgetsApplication.onGoalsChanged()`) ; les widgets ne sont pas restaurés par Android, ils devront être reposés
- [ ] Vérification : `adb shell bmgr backupnow app.goalwidgets` puis `bmgr restore` sur émulateur
- [ ] Politique de confidentialité (ticket 19) : mentionner la sauvegarde chiffrée du système
