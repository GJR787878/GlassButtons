# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · **Deutsch** · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Eine Bibliothek für **Liquid-Glass-Navigation** für Android / Jetpack Compose: auf dem Smartphone eine untere Leiste, die den Inhalt dahinter bricht, auf Tablets und aufgeklappten Foldables eine ausklappbare Seitenleiste. Dazu kommt ein Satz Glas-Buttons in reinem Java.

Zeichnung und Bewegung der Leiste sind **unverändert aus [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) übernommen** (Apache-2.0). Keine selbstgebauten Shader, keine neu erfundenen Gesten.

![Adaptive Navigation: Smartphone / Foldable / Tablet](docs/images/adaptive-navigation.png)

## Funktionen

- **Untere Leiste** `FloatingBottomBar`: Glasplatte + vergrößernde brechende Kapsel + Ziehen mit Feder-Rücklauf + Neigungs-Highlight, basierend auf COUIs Backdrop / AGSL-Shadern
- **Seitenleiste für Tablet und Foldable** `LiquidNavigationRail`: eine Schaltfläche wechselt zwischen schmaler Leiste (Icon über Text) und breiter Leiste (Icon links, Text rechts); Breite und Koordinaten werden linear interpoliert
- **Adaptive Erkennung** `rememberIsWideScreenLayout()`: Fensterbreite ≥ 600dp, aufgeklapptes Foldable (`FoldingFeature` FLAT / HALF_OPENED) oder `smallestScreenWidthDp ≥ 600dp` – ein Treffer genügt
- **Beliebige Anzahl Tabs**: 3 / 4 / 5 / N Elemente teilen sich die Breite, solange `tabsCount` der realen Anzahl entspricht; `rememberBottomBarItemWidth()` berechnet die Breite je Element
- **Reine Java-Komponenten**: `:glassbutton` liefert Glaskapsel-Buttons, Radios, Dialoge und eine Navigationsleiste ohne androidx und Compose
- **Demo-App** `Glass UI Demo`: drei Seiten, 8 Sprachen (standardmäßig Englisch), sofortiger Wechsel zwischen 3 / 4 / 5 Tabs

## Module

![Modulabhängigkeiten](docs/images/modules.png)

| Modul | Inhalt | Abhängig von |
| --- | --- | --- |
| `:glassbutton` | Glas-Views in reinem Java (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | nichts, kein androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo** – die Referenz-App dieser README | `:liquid-compose` |

Toolchain: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (Untergrenze von COUI und `RuntimeShader`).

## Schnellstart

Die Bibliothek ist noch nicht auf Maven – binden Sie das Modul ein:

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Smartphone: untere Leiste aus Liquid Glass

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // Farbe, die die Platte abtastet
    drawContent()                 // Seiteninhalt landet im Backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // Pflicht, sonst gibt es nichts zu brechen
            .verticalScroll(rememberScrollState()),
    ) { /* Seiteninhalt */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // muss der Elementanzahl entsprechen
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // COUIs CompositionLocal, das von Material wirkt nicht
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Tablet / Foldable: ausklappbare Leiste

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

### Adaptiv: eine Tab-Liste für beides

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* wie oben */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* wie oben */)
    }
}
```

## Parameter

### `FloatingBottomBar`

| Parameter | Typ | Bedeutung |
| --- | --- | --- |
| `selectedIndex` | `Int` | Aktuelles Element, wird auf `0..tabsCount-1` begrenzt |
| `onSelected` | `(Int) -> Unit` | Klick und Ende eines Ziehvorgangs |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, Seiteninhalt als Abtastquelle |
| `tabsCount` | `Int` | **Muss der Elementanzahl entsprechen**; bestimmt Kapselbreite und Ziehbereich, `key(tabsCount)` baut die Geste neu |
| `modifier` | `Modifier` | Position und Außenabstände |
| `isBlurEnabled` | `Boolean` | `false` ergibt eine deckende Kapsel ohne Abtastung |

### `LiquidNavigationRail`

| Parameter | Standard | Bedeutung |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, beliebige Länge |
| `selectedIndex` / `onSelected` | — | Auswahl und Klick-Callback |
| `expanded` / `onExpandedChange` | — | Ausklappzustand und Schaltfläche oben |
| `collapsedWidth` | `78.dp` | Breite eingeklappt |
| `expandedWidth` | `178.dp` | Breite ausgeklappt |
| `itemHeight` | `64.dp` | Höhe eines Elements |
| `animationDurationMillis` | `280` | Dauer der Animation, `LinearEasing` |
| `showDivider` | `true` | 1dp-Trennlinie rechts |

### Hilfsfunktionen

| Funktion | Bedeutung |
| --- | --- |
| `rememberIsWideScreenLayout()` | Breite Navigation nötig? (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Empfohlene Breite = `(Fensterbreite - 20dp - 8dp) / tabsCount`, mindestens 48dp |

## Design-Details

![Geometrie der Leiste](docs/images/bottom-bar-metrics.png)

- Die Platte ist genau so breit wie ihre Elemente (`Modifier.width(IntrinsicSize.Min)`), sie **streckt** sich nicht über den Bildschirm; Breite je Element über `rememberBottomBarItemWidth()` oder eigene Rechnung
- Kapselbreite = `(Plattenbreite - 8dp) / tabsCount`; Bereich `0..tabsCount-1`; beim Loslassen Einrasten per `round()`
- Höhe 64dp, Innenabstand 4dp, Platte und Kapsel als `CircleShape`

![Ausklappen der Leiste](docs/images/rail-expand.png)

- Breite 78dp → 178dp; Icon ab 16dp, Text ab 48dp, linear interpoliert – der Text gleitet, statt einzublenden
- Eingeklappt: Icon mittig, Text darunter. Ausgeklappt: nebeneinander
- Der Fortschritt kommt von `animateFloatAsState(LinearEasing)`, es ändert sich nur die Zeichenebene

## Java-Glaskomponenten (`:glassbutton`)

Ein View-Satz ohne Compose; die visuellen Konstanten stehen oben in `GlassButtonDrawable.java`:

- `GlassCapsuleButton`: Kapselbutton mit drei Glasebenen (normal, ausgewählt, gedrückt)
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: Radio, untere Navigation, Glasdialog

## Glass UI Demo (`:sample`)

Eigenständige Referenz-App, von Grund auf nur gegen die öffentliche API geschrieben. Drei Seiten (Tab 1–3): 3 / 4 / 5 Tabs, drei Schalter, Dialog mit fünf Optionen samt Rückgabe der Auswahl, Vollbild-Seite, Sprachbutton im Kreis **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (Englisch als Standard), Radiogruppe, Deckkraft-Regler mit Prozent und Vorschau, Texteingabe, Farbauswahl. Seite 2: 20 Schalter und Versionszeile; Seite 3: 10 Beschreibungen mit Schaltern über die volle Breite.

```bash
./gradlew :sample:assembleDebug     # Debug
./gradlew :sample:assembleRelease   # R8-Build, etwa 2,1 MB
```

JDK 17 + Android SDK 37 genügen, `sdk.dir` in `local.properties` setzen.

## Version und Lizenz

Aktuelle Version **1.0.0** (`versionCode 1`), Verlauf in [CHANGELOG.md](CHANGELOG.md).

Leiste und Liquid Glass stammen aus [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0), Unschärfe und Shader aus `io.github.suqi8.coui.kmp` (COUI). Dieses Projekt steht ebenfalls unter Apache-2.0.
