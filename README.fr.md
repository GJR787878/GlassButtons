# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · **Français** · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Bibliothèque de **navigation en verre liquide pour Android / Jetpack Compose**. Sur téléphone, la navigation est une barre basse qui réfracte la page derrière elle ; sur tablette et sur pliable déplié, la même liste d'onglets devient un rail latéral dépliable. Un jeu de boutons en verre dépoli en Java pur accompagne le tout, pour les projets sans Compose.

La plaque, la capsule grossissante et le geste de glissement sont **repris tels quels de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0) ; le flou, le backdrop et les shaders AGSL viennent de [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). Aucun shader réécrit, aucun geste réinventé.

![Navigation adaptative : téléphone / pliable / tablette](docs/images/adaptive-navigation.png)

## Contenu

- **`FloatingBottomBar`** — la barre du téléphone : plaque de verre, capsule qui agrandit et réfracte le contenu situé dessous, glissement avec retour élastique, reflet qui suit l'inclinaison de l'appareil. 3 / 4 / 5 / N onglets se partagent la largeur automatiquement.
- **`LiquidNavigationRail`** — le rail tablette et pliable : un bouton bascule entre l'état étroit (icône au-dessus du libellé) et large (icône à côté), toutes les coordonnées sont interpolées, le libellé glisse au lieu de disparaître. Miroir en RTL, ressort interruptible.
- **`rememberIsWideScreenLayout()`** — un seul appel décide barre ou rail : fenêtre ≥ 600dp, `FoldingFeature` déplié, ou `smallestScreenWidthDp ≥ 600dp`.
- **16 autres composants** — badge (point / nombre / texte), bouton verre à trois états (normal, désactivé, chargement), message en ligne, snackbar, carte, ligne de liste, interrupteur, contrôle segmenté, champ de recherche, barre haute, feuille basse, boîte de dialogue.
- **`GlassTheme` + `GlassTokens`** — tailles, durées, opacités et contours réunis dans un jeu de tokens remplaçable, avec des valeurs clair et sombre distinctes. On change un endroit, tout l'arbre suit.
- **`:glassbutton`** — le même rendu sans androidx ni Compose : des `View` Java pures, minSdk 26.
- **Glass UI Demo** — application de référence écrite uniquement avec l'API publique, en 8 langues, et banc d'essai de toutes les captures du dépôt.

## Prérequis

| Élément | Valeur |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, plancher de `RuntimeShader` AGSL) ; 26 pour `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / plugin du compilateur Compose | 2.4.10 |
| Compose Multiplatform | 1.11.1 (résolu en androidx compose 1.11.2 sur Android) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Projet hôte | `android.useAndroidX=true`, et l'arbre doit être dans `COUITheme` |

## Installation

Trois voies, classées par degré de vérification actuel.

**1. Sources (fonctionne tout de suite)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Maven local (vérifié à chaque exécution de la CI)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. Coordonnées JitPack (configurées, pas encore construites là-bas)**

La publication suit la convention JitPack (`com.github.GJR787878:liquid-compose`, sources jar incluses). `compileSdk 37` peut dépasser le SDK de l'image de build JitPack : considérez la coordonnée comme « prête à publier » et non « publiée ». Poussez-la vers JitPack ou votre dépôt, les artefacts sont déjà corrects.

Les icônes ne font **pas** partie des dépendances `api` : `LiquidNavItem` attend un `ImageVector`, ajoutez `androidx.compose.material:material-icons-core` ou vos propres icônes.

## Modules

![Dépendances des modules](docs/images/modules.png)

| Module | Contenu | Dépend de |
| --- | --- | --- |
| `:glassbutton` | Vues Java pures : `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | rien, sans androidx |
| `:liquid-compose` | La bibliothèque : navigation, 16 composants, tokens, helpers de fenêtre | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, l'application de référence | `:liquid-compose` |

## Documentation

- **[Présentation du projet](docs/overview.en.md)** — à quoi ça sert, ce qu'il refuse de faire, comment c'est construit (anglais).
- **[Composants par type d'UI](docs/components.md)** — partir de l'intention, avec un appel minimal (chinois).
- **[Référence API](docs/api.md)** — chaque symbole public et la sémantique des paramètres (chinois).
- **[Intégration](docs/integration.md)** — coordonnées, exigences côté hôte, vérification consommateur (chinois).
- **[AGENTS.md](AGENTS.md)** — carte du dépôt et invariants pour les agents IA (anglais).

Les références détaillées sont en chinois ; les README sont le point d'entrée multilingue.

## Exemple

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Accueil"),
    LiquidNavItem(Icons.Filled.Star, label = "Favoris"),
)

COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
    GlassTheme {
        if (rememberIsWideScreenLayout()) {
            LiquidNavigationRail(
                items = tabs,
                selectedIndex = selected,
                onSelected = { selected = it },
                expanded = expanded,
                onExpandedChange = { expanded = it },
            )
        } else {
            FloatingBottomBar(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = backdrop,
                tabsCount = tabs.size,          // doit égaler le nombre d'éléments
            ) { /* un FloatingBottomBarItem par onglet */ }
        }
    }
}
```

Tout le reste — badges, boutons, dialogues, feuilles, messages — tient en un appel de composable ; voir le [catalogue](docs/components.md).

## Notes de conception

![Géométrie de la barre](docs/images/bottom-bar-metrics.png)

- La plaque fait exactement la largeur de ses éléments (`IntrinsicSize.Min`), elle ne s'étire pas ; donnez la largeur via `rememberBottomBarItemWidth()`.
- Largeur de capsule `(largeur plaque - 8dp) / tabsCount`, plage de glissement `0..tabsCount-1`, relâchement sur `round()`. Hauteur 64dp, marge interne 4dp, deux `CircleShape`.

![Déploiement du rail](docs/images/rail-expand.png)

- Rail 78dp → 178dp, icône à partir de 16dp, libellé à 48dp, interpolation linéaire ; un seul `animateFloatAsState` pilote la progression, seule la couche de dessin change.
- Clair et sombre ne sont pas un filtre. `GlassTokensLight` utilise un trait sombre très fin et un texte secondaire plus dense : le verre blanc sur page blanche, correct en sombre, disparaît en clair.

## Démo

`:sample` n'utilise que l'API publique et sert de recette : trois pages, 3 / 4 / 5 onglets avec recomposition immédiate, tous les composants, un bouton de langue qui cycle English → 简体中文 → Русский → … (anglais par défaut) et un panneau de debug (badges, nombre d'onglets, retour haptique, thème clair, aperçu RTL).

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # build R8, ~2,2 Mo
```

JDK 17 et Android SDK 37 suffisent ; `sdk.dir` dans `local.properties`. Une build signée est attachée aux [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Vérification

- **CI** (`.github/workflows/build.yml`) à chaque push : `:sample:assembleRelease` avec R8, plus une tâche « consommateur » qui publie la bibliothèque dans un Maven local puis compile un projet indépendant contre cet AAR.
- **Vérification consommateur** (`tools/consumer-smoke`) : « ça compile chez moi » n'équivaut pas à « quelqu'un peut en dépendre ». Elle attrape les dépendances transitives manquantes, les signatures cassées et les exigences d'hôte comme `android.useAndroidX`.
- **Surface d'API** (`tools/api_surface.py`) : 47 symboles publics, le nombre est confronté à `AGENTS.md`.

## Périmètre

Ce que le projet ne fait volontairement pas :

- Pas de publication sur Maven Central, et JitPack n'a pas encore construit le projet — voir [Installation](#installation).
- Les références détaillées sont uniquement en chinois.
- Pas de tests d'instrumentation ni de captures ; gestes, ordre TalkBack et police 2,0× se vérifient à la main sur appareil.
- minSdk 33 est un plancher dur : sans AGSL, le verre se dégrade en surface translucide ; les vieux appareils obtiennent la variante plate, pas une variante fausse.

## Licence

Apache-2.0. La barre et le rendu du verre liquide dérivent de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) ; le flou, le backdrop et les shaders sont fournis par COUI. Voir [LICENSE](LICENSE).
