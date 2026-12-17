# Goal Widgets

Suivre des dates qui comptent depuis l'écran d'accueil du téléphone : **combien de jours avant** un examen ou
un voyage, **depuis combien de temps** un arrêt ou un début de projet.

Deux applications natives, Android (Kotlin, Jetpack Compose) et iOS (Swift, SwiftUI), sans compte : les objectifs
restent sur le téléphone.

| Plateforme | Version minimale | État |
|---|---|---|
| Android | Android 8.0 | APK signé publié à chaque version |
| iOS | iOS 17 | À compiler soi-même ; code écrit sans Xcode, **pas encore vérifié** |

**Sommaire** : [Installer](#installer-android) · [Fonctionnalités](#fonctionnalités) ·
[Développer](#développer) · [Contribuer](#contribuer) · [Publication](#publication-android) ·
[Documentation](#documentation)

## Installer (Android)

1. Télécharger l'APK de la [dernière version](https://github.com/maxg56/goal-widgets/releases/latest).
2. L'ouvrir sur le téléphone et autoriser l'installation depuis cette source.

L'app cherche ensuite ses mises à jour elle-même, uniquement quand elle est ouverte.

> **Samsung** : le « Bloqueur automatique » empêche l'installation hors Play Store. Il doit rester désactivé pour
> que l'app se mette à jour.

Pour iOS, voir [Développer → iOS](#ios).

## Fonctionnalités

| | Android | iOS |
|---|:---:|:---:|
| Compte à rebours (jours restants, % du chemin) et compteur « depuis » | ✅ | ✅ |
| Compteurs « série » : remise à zéro, record, historique | ✅ | ✅ |
| Graphiques : points, anneau, arcs, barres, frise | ✅ | ✅ |
| Widgets « Objectif » et « Grille » | ✅ | ✅ |
| Widget sur l'écran verrouillé | – | ✅ |
| Widget « Liste » et styles Doux / Vif / Nuit | ✅ | – |
| Notifications de jalons (mois, années, approche de la date) | ✅ | ✅ |
| Jalons personnalisables par objectif, résumé hebdomadaire | ✅ | – |
| Export, import et partage d'un objectif en fichier | ✅ | ✅ |
| Répétition annuelle, archives, partage en image | ✅ | – |

## Développer

```
android/            Projet Gradle
  app/              Application Compose : UI, stockage, widgets, notifications
  core/             Kotlin pur, sans dépendance Android : moteur + planificateur
ios/
  project.yml       Définition du projet Xcode (XcodeGen)
  GoalWidgets/      Application SwiftUI
  GoalWidgetsWidget/ Extension WidgetKit
  GoalCore/         Package Swift pur : moteur + planificateur
shared-cases/       Cas de test partagés (JSON), rejoués par JUnit et XCTest
docs/               Format d'export
```

### Android

Prérequis : JDK 17 et SDK Android (plateforme 35), avec `ANDROID_HOME` défini ou `sdk.dir=...` dans
`android/local.properties`.

```bash
cd android
./gradlew test             # tests JVM, dont les cas partagés
./gradlew assembleDebug    # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug     # installe sur l'émulateur ou l'appareil connecté
```

Ou ouvrir `android/` dans Android Studio et lancer la configuration `app`.

### iOS

Prérequis : macOS, Xcode 15+ et [XcodeGen](https://github.com/yonaskolb/XcodeGen).

```bash
cd ios
xcodegen                   # génère GoalWidgets.xcodeproj à partir de project.yml
open GoalWidgets.xcodeproj # puis lancer le schéma GoalWidgets sur un simulateur iOS 17+
```

Tests, depuis la racine du dépôt :

```bash
cd ios/GoalCore
swift test                 # ou ouvrir Package.swift dans Xcode, puis ⌘U
```

## Contribuer

### Changer un calcul : commencer par un cas partagé

Le moteur et le planificateur sont écrits deux fois, en Kotlin et en Swift. Les fichiers de `shared-cases/`,
exécutés par les deux suites de tests, garantissent qu'ils se comportent pareil. Toute modification du
comportement commence donc par l'ajout d'un cas.

| Fichier | Ce qu'il fige |
|---|---|
| `engine.json` | Moteur : objectif + date du jour → état d'affichage |
| `planner.json` | Planificateur : objectif + date du jour → notifications à venir |
| `streaks.json` | Séries : remise à zéro, record, historique, double appui du widget |
| `charts.json` | Graphiques : arcs, barres, anneau, frise |
| `dotgrid.json` | Grille de points |
| `sort.json` | Tri de la liste |
| `export/` | Import de fichiers valides et invalides |

Exemple de forme, pour `engine.json` :

```json
{ "version": 1, "cases": [ { "name": "…", "goal": {}, "today": "AAAA-MM-JJ", "expected": {} } ] }
```

Dans `engine.json`, seuls les champs présents dans `expected` sont vérifiés : on peut ajouter un champ sans
réécrire les cas existants. Le champ `description` ou `comment` en tête de chaque fichier précise ses règles.

### Ajouter un texte ou une langue

Les textes sont externalisés, en français par défaut, avec les mêmes clés pour les textes communs.

| | Textes | Nouvelle langue |
|---|---|---|
| Android | `android/app/src/main/res/values/strings.xml` | Ajouter `values-xx/` et la langue dans `resourceConfigurations` (`android/app/build.gradle.kts`) |
| iOS | `ios/GoalWidgets/fr.lproj/` | Ajouter `xx.lproj/` |

## Publication (Android)

La CI se déclenche quand un push touche `android/`, `shared-cases/` ou le workflow concerné. Elle lance les tests,
puis publie un APK :

| Branche | Workflow | Résultat |
|---|---|---|
| `main` | `android-release.yml` | Release `build-<versionCode>`, marquée « latest » ; les 10 dernières sont gardées |
| Autre | `android-preview.yml` | Pré-release `preview-<branche>`, remplacée à chaque push |

### Tester une branche

L'APK preview s'installe **à côté** de l'app, sous le nom « Goal Widgets (test) » avec une icône orange : les
données de l'app principale ne risquent rien.

- **Retrouver ses objectifs** : *Exporter* dans l'app, puis *Importer* dans la preview.
- **Mettre à jour** : à la main, en installant l'APK suivant. L'app principale ignore les pré-releases.
- **Voir les widgets** : les captures sont jointes à la pré-release (`widget-screenshots.zip`) quand la branche
  les produit.

La preview est minifiée (R8), comme la release.

## Documentation

- [SPEC.md](SPEC.md) : besoins, décisions de conception et périmètre.
- [docs/export-format.md](docs/export-format.md) : format des fichiers d'export et de partage.
