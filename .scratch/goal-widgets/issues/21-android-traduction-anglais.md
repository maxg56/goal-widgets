# 21: Android — traduction anglaise

**What to build:** L'app entièrement disponible en anglais (`values-en/` ou `values/` en anglais avec `values-fr/`), fiche du Play Store comprise, pour ne pas limiter l'app aux francophones. Le français reste la langue de référence du projet.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

## Décision à prendre
- Langue par défaut pour les langues non traduites (espagnol, allemand…) : **anglais** recommandé (`values/` en anglais, `values-fr/` en français).

- [ ] Les 269 chaînes de `strings.xml` traduites, pluriels (`<plurals>`) compris
- [ ] Textes calculés dans `:core` (libellés du moteur « dans 12 jours », « depuis 1 an 2 mois », textes des notifications) : ne plus figer le français dans le module pur, passer par des clés/ressources ; le jeu de cas partagé vérifie les valeurs, pas le texte français, ou on ajoute une locale aux cas
- [ ] Formats de date suivant la langue du système (`DateTimeFormatter.ofLocalizedDate`)
- [ ] `resourceConfigurations += listOf("fr", "en")`
- [ ] Choix de langue par app (Android 13+) : `locales_config.xml` + `android:localeConfig`
- [ ] Captures des widgets générées dans les deux langues
- [ ] Fiche du Play Store traduite (ticket 19)
