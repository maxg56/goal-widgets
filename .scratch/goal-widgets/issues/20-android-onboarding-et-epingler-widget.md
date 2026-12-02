# 20: Android — premier lancement guidé et « Ajouter à l'écran d'accueil »

**What to build:** Au premier lancement, un court parcours (2 ou 3 écrans, possible de passer) explique l'idée de l'app et invite à créer un premier objectif. Ensuite, depuis le détail d'un objectif (et à la fin de la création), un bouton **« Ajouter à l'écran d'accueil »** propose de poser directement un widget de cet objectif, sans passer par le sélecteur de widgets du lanceur. Le cœur de l'app, ce sont les widgets, et aujourd'hui rien n'explique comment en poser un.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [ ] Parcours affiché une seule fois (préférence `onboardingDone`), bouton « Passer » ; jamais affiché si des objectifs existent déjà (mise à jour d'une installation existante)
- [ ] Bouton « Ajouter à l'écran d'accueil » visible seulement si `AppWidgetManager.isRequestPinAppWidgetSupported()` (Android 8+, lanceur compatible)
- [ ] `requestPinAppWidget` pour le widget « Objectif », avec un callback `PendingIntent` qui enregistre l'`id` de l'objectif dans l'état Glance du nouveau widget (même résultat que l'écran de configuration, habillage « Doux » par défaut)
- [ ] Choix du format au moment de l'ajout : « Objectif » ou « Grille »
- [ ] Lanceur non compatible : courte explication (« Appui long sur l'écran d'accueil → Widgets → Goal Widgets »)
- [ ] Chaînes dans `strings.xml`
