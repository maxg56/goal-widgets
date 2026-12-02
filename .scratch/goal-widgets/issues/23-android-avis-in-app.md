# 23: Android — demander un avis dans l'app

**What to build:** Après une utilisation réelle, l'app propose de noter l'app via la boîte de dialogue intégrée du Play Store (Play In-App Review API), sans quitter l'app. Uniquement dans la variante `play`.

**Blocked by:** 15

**Status:** ready-for-agent

- [ ] Dépendance `com.google.android.play:review-ktx` en `playImplementation` seulement (la variante `github` reste sans service Google)
- [ ] Moment choisi : au moins 7 jours après l'installation, au moins 2 objectifs ou 1 widget posé, et juste après une action positive (création d'un objectif, jalon atteint) ; jamais au premier lancement
- [ ] Au plus une demande tous les 90 jours (Google limite de toute façon l'affichage)
- [ ] Aucun message avant ou après la boîte de dialogue (règle Google : ne pas orienter la note)
