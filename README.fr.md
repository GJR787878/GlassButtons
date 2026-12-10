# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · **Français** · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Une bibliothèque de **navigation en verre liquide** pour Android / Jetpack Compose : sur téléphone, une barre inférieure qui réfracte le contenu situé derrière elle ; sur tablette et sur pliable déplié, un rail latéral dépliable. Un jeu de boutons en verre dépoli en Java pur est fourni avec.

Le dessin et les animations de la barre sont **portés tels quels depuis [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0). Aucun shader réécrit, aucun geste réinventé.

![Navigation adaptative : téléphone / pliable / tablette](docs/images/adaptive-navigation.png)

## Fonctionnalités

- **Barre inférieure** `FloatingBottomBar` : plaque de verre + capsule réfractante grossissante + glissement avec retour élastique + reflet selon l’inclinaison, via le backdrop / les shaders AGSL de COUI
- **Rail tablette et pliable** `LiquidNavigationRail` : un bouton bascule entre le rail étroit (icône au-dessus du libellé) et le rail large (icône à gauche, libellé à droite) ; largeur et coordonnées interpolées linéairement
- **Détection adaptative** `rememberIsWideScreenLayout()` : largeur ≥ 600dp, pliable déplié (`FoldingFeature` FLAT / HALF_OPENED) ou `smallestScreenWidthDp ≥ 600dp` — la première condition remplie suffit
- **Nombre d’onglets libre** : 3 / 4 / 5 / N éléments se partagent la largeur, à condition que `tabsCount` corresponde au nombre réel d’éléments ; `rememberBottomBarItemWidth()` calcule la largeur de chaque élément
- **Composants Java purs** : `:glassbutton` fournit boutons capsule, boutons radio, dialogues et barre de navigation sans androidx ni Compose
- **Application de démonstration** `Glass UI Demo` : trois pages, 8 langues (anglais par défaut), passage immédiat entre 3 / 4 / 5 onglets

## Modules

![Dépendances des modules](docs/images/modules.png)

| Module | Contenu | Dépend de |
| --- | --- | --- |
| `:glassbutton` | Vues en verre, Java pur (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | rien, sans androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo**, l’application de référence de ce README | `:liquid-compose` |

Chaîne d’outils : AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26 ; `:liquid-compose` and `:sample` minSdk 33 (plancher de COUI et de `RuntimeShader`).

## Démarrage rapide

La bibliothèque n’est pas publiée sur Maven, ajoutez le module :

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Téléphone : barre inférieure en verre liquide

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // couleur échantillonnée par la plaque
    drawContent()                 // le contenu de la page entre dans le backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // obligatoire, sinon rien à réfracter
            .verticalScroll(rememberScrollState()),
    ) { /* contenu de la page */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // doit égaler le nombre d’éléments
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // CompositionLocal de COUI, celui de Material n’agit pas
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Tablette / pliable : rail dépliable

```kotlin
var expanded by rememberSaveable { mutableStateOf(false) }

LiquidNavigationRail(
    items = tabs.map { LiquidNavItem(it.icon, it.label) },
    selectedIndex = selected,
    onSelected = { selected = it },
    expanded = expanded,
    onExpandedChange = { expanded = it },
)
```

### Adaptatif : une seule liste d’onglets

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* comme ci-dessus */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* comme ci-dessus */)
    }
}
```

## Paramètres

### `FloatingBottomBar`

| Paramètre | Type | Rôle |
| --- | --- | --- |
| `selectedIndex` | `Int` | Élément courant, borné à `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | Appelé au clic et à la fin d’un glissement |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, le contenu de la page sert de source |
| `tabsCount` | `Int` | **Doit égaler le nombre d’éléments** ; définit la largeur de la capsule et la plage de glissement, `key(tabsCount)` reconstruit le geste |
| `modifier` | `Modifier` | Position et marges externes |
| `isBlurEnabled` | `Boolean` | `false` : capsule opaque, sans échantillonnage |

### `LiquidNavigationRail`

| Paramètre | Valeur par défaut | Rôle |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, longueur libre |
| `selectedIndex` / `onSelected` | — | Sélection et callback de clic |
| `expanded` / `onExpandedChange` | — | État déplié et bouton du haut |
| `collapsedWidth` | `78.dp` | Largeur repliée |
| `expandedWidth` | `178.dp` | Largeur dépliée |
| `itemHeight` | `64.dp` | Hauteur d’un élément |
| `animationDurationMillis` | `280` | Durée d’animation, `LinearEasing` |
| `showDivider` | `true` | Séparateur 1dp à droite |

### Fonctions utilitaires

| Fonction | Rôle |
| --- | --- |
| `rememberIsWideScreenLayout()` | Faut-il la navigation large (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Largeur conseillée = `(largeur fenêtre - 20dp - 8dp) / tabsCount`, jamais sous 48dp |

## Détails de conception

![Géométrie de la barre](docs/images/bottom-bar-metrics.png)

- La plaque est aussi large que la somme de ses éléments (`Modifier.width(IntrinsicSize.Min)`), elle **ne** s’étire pas sur l’écran ; complétez avec `rememberBottomBarItemWidth()` ou votre propre calcul
- Largeur de capsule = `(largeur plaque - 8dp) / tabsCount` ; plage `0..tabsCount-1` ; aimantation par `round()` au relâchement
- Hauteur 64dp, padding interne 4dp, plaque et capsule en `CircleShape`

![Déploiement du rail](docs/images/rail-expand.png)

- Largeur 78dp → 178dp ; icône à 16dp, libellé à 48dp, interpolation linéaire : le libellé glisse au lieu d’apparaître
- Replié : icône centrée, libellé dessous. Déplié : côte à côte
- La progression vient de `animateFloatAsState(LinearEasing)`, seule la couche de dessin change

## Composants Java (`:glassbutton`)

Un ensemble de View sans Compose ; les constantes visuelles sont en tête de `GlassButtonDrawable.java` :

- `GlassCapsuleButton` : bouton capsule avec trois couches de verre (normal, sélectionné, pressé)
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog` : radio, navigation inférieure, dialogue en verre

## Glass UI Demo (`:sample`)

Application de référence écrite de zéro, uniquement avec l’API publique. Trois pages (Onglet 1–3) : 3 / 4 / 5 onglets, trois interrupteurs, dialogue à cinq choix qui renvoie la sélection, page secondaire plein écran, bouton de langue en boucle **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (anglais par défaut), groupe de boutons radio, curseur d’opacité avec pourcentage et aperçu, saisie de texte, sélecteur de couleur. Page 2 : 20 interrupteurs et la ligne de version ; page 3 : 10 descriptions avec interrupteurs pleine largeur.

```bash
./gradlew :sample:assembleDebug     # debug
./gradlew :sample:assembleRelease   # build R8, environ 2,1 Mo
```

JDK 17 + Android SDK 37 suffisent, renseignez `sdk.dir` dans `local.properties`.

## Version et licence

Version actuelle **1.0.0** (`versionCode 1`), historique dans [CHANGELOG.md](CHANGELOG.md).

La barre et le verre liquide viennent de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0), le flou et les shaders de `io.github.suqi8.coui.kmp` (COUI). Ce projet est également publié sous Apache-2.0.
