# GlassButtons

**English** · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

A **liquid glass navigation** library for Android / Jetpack Compose: on phones it is a bottom bar that refracts the content behind it, on tablets and unfolded foldables it turns into an expandable side rail. A set of pure-Java glassmorphism buttons ships with it.

The bar's drawing and motion are **ported as-is from [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0). No hand-rolled shaders, no re-invented gestures.

![Adaptive navigation: phone / foldable / tablet](docs/images/adaptive-navigation.png)

## Features

- **Phone bottom bar** `FloatingBottomBar`: glass plate + magnifying refractive capsule + drag with spring back + device-tilt highlight, powered by COUI's backdrop / AGSL shaders
- **Tablet & foldable rail** `LiquidNavigationRail`: one button flips between the narrow rail (icon above label) and the wide rail (icon left, label right); width and every coordinate are linearly interpolated
- **Adaptive check** `rememberIsWideScreenLayout()`: window width ≥ 600dp, unfolded foldable (`FoldingFeature` FLAT / HALF_OPENED) or `smallestScreenWidthDp ≥ 600dp` — any hit switches to the rail
- **Any tab count**: 3 / 4 / 5 / N items share the width automatically, as long as `tabsCount` matches the real item count; `rememberBottomBarItemWidth()` computes each item's width from the window
- **Pure Java components**: `:glassbutton` offers glass capsule buttons, radio buttons, dialogs and a nav bar with no androidx and no Compose
- **Sample app** `Glass UI Demo`: three pages, 8 languages (English by default), instant 3 / 4 / 5 tab switching

## Modules

![Module dependencies](docs/images/modules.png)

| Module | Contents | Depends on |
| --- | --- | --- |
| `:glassbutton` | Pure Java glass views (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | nothing, no androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo** — the reference app for this README | `:liquid-compose` |

Toolchain: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (the floor of COUI and `RuntimeShader`).

## Component catalog

- **[Components by UI type](docs/components.md)** — pick a component by what you want to build (nav, badge, overflow, button states, messages, tokens, insets), each with a minimal call you can copy.
- **[API reference](docs/api.md)** — every public symbol, parameter semantics and anti-patterns.
- **[AGENTS.md](AGENTS.md)** — repo map, invariants and verification checklist for AI agents.

## Quick start

The library is not on Maven yet — include the module:

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Phone: liquid glass bottom bar

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // what the plate samples
    drawContent()                 // page content joins the backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // required, otherwise nothing to refract
            .verticalScroll(rememberScrollState()),
    ) { /* page content */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // must equal the item count
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // COUI's CompositionLocal; Material's does nothing here
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Tablet / foldable: expandable rail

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

### Adaptive: one tab list for both

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* as above */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* as above */)
    }
}
```

## Parameters

### `FloatingBottomBar`

| Parameter | Type | Notes |
| --- | --- | --- |
| `selectedIndex` | `Int` | Current item, clamped into `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | Fired on tap and after a drag |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`; page content is the sampling source |
| `tabsCount` | `Int` | **Must equal the item count**; drives capsule width and drag range, `key(tabsCount)` rebuilds the gesture |
| `modifier` | `Modifier` | Position and outer padding |
| `isBlurEnabled` | `Boolean` | `false` degrades to a solid capsule with no sampling |

### `LiquidNavigationRail`

| Parameter | Default | Notes |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, any length |
| `selectedIndex` / `onSelected` | — | Selection and tap callback |
| `expanded` / `onExpandedChange` | — | Expanded state and the top button callback |
| `collapsedWidth` | `78.dp` | Narrow rail width |
| `expandedWidth` | `178.dp` | Wide rail width |
| `itemHeight` | `64.dp` | Item height |
| `animationDurationMillis` | `280` | Expand / collapse duration, `LinearEasing` |
| `showDivider` | `true` | 1dp divider on the trailing edge |

### Helpers

| Helper | Notes |
| --- | --- |
| `rememberIsWideScreenLayout()` | Whether to use wide navigation (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Recommended item width = `(windowWidth - 20dp - 8dp) / tabsCount`, never below 48dp |

## Design notes

![Bottom bar geometry](docs/images/bottom-bar-metrics.png)

- The plate is exactly as wide as its items (`Modifier.width(IntrinsicSize.Min)`), it does **not** stretch to the screen; pad each item with `rememberBottomBarItemWidth()` or your own maths
- Capsule width = `(plateWidth - 8dp) / tabsCount`; drag range `0..tabsCount-1`; on release it snaps to `round()`
- Bar height 64dp, inner padding 4dp, both plate and capsule use `CircleShape`

![Rail expansion](docs/images/rail-expand.png)

- Rail width 78dp → 178dp; icon starts at 16dp, label at 48dp, both linearly interpolated so the label slides instead of fading
- Collapsed: icon centred with the label beneath it. Expanded: icon and label side by side
- Progress is driven by `animateFloatAsState(LinearEasing)`, so only the draw layer changes

## Java glass components (`:glassbutton`)

A Compose-free View set; visual constants live at the top of `GlassButtonDrawable.java`:

- `GlassCapsuleButton`: capsule button with default / selected / pressed glass layers
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: radio, bottom navigation, glass dialog

## Glass UI Demo (`:sample`)

A separate reference app written from scratch against the public API only. Three pages (Tab 1–3): tab count 3 / 4 / 5 with instant relayout, three switches, a five-choice dialog that echoes the selection, a full-screen second page, a language button cycling **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (English by default), a radio group, an opacity slider with live percentage and preview, a text-input dialog and a colour picker. Page 2 holds 20 switches plus the version row; page 3 holds 10 description rows with full-width toggles. On wide windows the bar becomes the rail.

```bash
./gradlew :sample:assembleDebug     # debug
./gradlew :sample:assembleRelease   # R8 build, ~2.1 MB
```

JDK 17 + Android SDK 37 is enough; write `sdk.dir` in `local.properties`.

## Version & license

Current version **1.0.0** (`versionCode 1`); see [CHANGELOG.md](CHANGELOG.md).

The bottom bar and the liquid glass implementation come from [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); blur and shaders come from `io.github.suqi8.coui.kmp` (COUI). This project is released under Apache-2.0 as well.
