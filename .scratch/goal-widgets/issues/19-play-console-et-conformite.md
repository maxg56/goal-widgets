# 19: Play Console — fiche, politique de confidentialité et conformité

**What to build:** Tout ce que demande la Play Console en dehors du code pour publier l'app : politique de confidentialité en ligne, formulaire « Sécurité des données », classification du contenu, public cible, fiche du Play Store et test fermé obligatoire.

**Blocked by:** None (peut commencer en parallèle du code)

**Status:** ready-for-human (démarches dans la Play Console)

## Décisions à prendre
- Type de compte développeur (personnel ou organisation) et date de création. Un compte **personnel créé après novembre 2023** doit faire un **test fermé avec au moins 12 testeurs pendant 14 jours d'affilée** avant de pouvoir passer en production.
- Nom affiché sur le Play Store, identifiant `app.goalwidgets` (définitif une fois publié : vérifier qu'il est libre).

## Conformité
- [ ] Politique de confidentialité hébergée (GitHub Pages par exemple) : aucune donnée collectée ni envoyée, tout est stocké sur l'appareil, pas de compte, pas de publicité, export uniquement à l'initiative de l'utilisateur ; contact
- [ ] Formulaire « Sécurité des données » : aucune donnée collectée ni partagée (valable une fois `INTERNET` retiré de la variante `play`, ticket 15)
- [ ] Questionnaire de classification du contenu (IARC)
- [ ] Public cible : 13 ans et plus (pour éviter les exigences de la règle « Familles »)
- [ ] Déclaration des publicités : aucune ; catégorie « Productivité »

## Fiche du Play Store
- [ ] Icône 512 × 512 (PNG 32 bits) dérivée de `ic_launcher_foreground`
- [ ] Bannière (feature graphic) 1024 × 500
- [ ] 4 à 8 captures de téléphone : accueil, détail, widgets (réutiliser `WidgetScreenshots`), formulaire, notifications
- [ ] Titre (30 caractères), description courte (80), description longue (4000), en français (+ anglais avec le ticket 21)

## Mise en ligne
- [ ] Envoi manuel du premier AAB sur la piste de test interne
- [ ] Test fermé : liste ou Google Group d'au moins 12 testeurs, 14 jours (si compte personnel)
- [ ] Demande d'accès à la production, puis déploiement progressif (20 % → 100 %)
