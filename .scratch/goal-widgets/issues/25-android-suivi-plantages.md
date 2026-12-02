# 25: Android — qualité avant lancement (plantages, ANR, accessibilité)

**What to build:** Une passe de qualité avant la mise en production pour arriver avec de bons indicateurs dans Android Vitals (taux de plantage < 1,09 %, ANR < 0,47 %), qui influencent la visibilité de l'app sur le Play Store.

**Blocked by:** 17

**Status:** ready-for-agent

## Décision à prendre
- Outil de suivi des plantages : **Android Vitals seul** (aucun SDK, aucune donnée envoyée par l'app, recommandé pour rester cohérent avec « aucune donnée collectée ») ou un SDK (Crashlytics, Sentry) qui obligerait à modifier le formulaire « Sécurité des données ».

- [ ] Fichier de mapping R8 (`mapping.txt`) envoyé avec chaque AAB (ticket 18) pour des traces lisibles dans la Play Console
- [ ] `StrictMode` en debug : aucun accès disque ou réseau sur le thread principal (Room, lecture des préférences, widgets)
- [ ] Rapport de pré-lancement de la Play Console (test automatique sur appareils réels) relu et corrigé
- [ ] Accessibilité : `contentDescription` sur les icônes et graphiques (anneau, barres, points), zones tactiles ≥ 48 dp, contrastes des habillages « Vif » et « Nuit », TalkBack sur l'accueil et les widgets
- [ ] Grandes polices (échelle 200 %, Android 14+) : textes non tronqués dans l'app et les widgets
- [ ] Lint `lintVitalPlayRelease` sans erreur
