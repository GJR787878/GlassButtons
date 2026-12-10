# GlassButtons

**English** · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

A **liquid-glass navigation library for Android / Jetpack Compose**. On a phone the navigation is a bottom bar that refracts the page behind it; on a tablet or an unfolded foldable the same item list turns into an expandable side rail. A pure-Java glassmorphism button set ships alongside for projects that do not use Compose.

The plate, the magnifying capsule and the drag interaction are ported as-is from [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); blur, backdrop and AGSL shaders come from [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). No hand-rolled shader, no re-invented gesture.

![Adaptive navigation: phone / foldable / tablet](docs/images/adaptive-navigation.png)

## What is inside

- **`FloatingBottomBar`** — the phone bar: glass plate, a capsule that magnifies and refracts the content underneath, drag with spring-back, highlight that follows device tilt. 3 / 4 / 5 / N items share the width automatically.
- **`LiquidNavigationRail`** — the tablet and foldable rail: one button flips between narrow (icon above label) and wide (icon beside label), every coordinate interpolated so the label slides instead of fading. Mirrors under RTL, interruptible spring.
- **`rememberIsWideScreenLayout()`** — one call decides phone vs. rail: window ≥ 600dp, unfolded `FoldingFeature`, or `smallestScreenWidthDp ≥ 600dp`.
- **16 more components** — badge (dot / count / text), glass button with normal-disabled-loading states, inline message, snackbar, card, list item, switch, segmented control, search field, top bar, bottom sheet, dialog.
- **`GlassTheme` + `GlassTokens`** — every size, duration, alpha and stroke lives in one replaceable token set, with separate light and dark defaults. Override once, the whole tree follows.
- **`:glassbutton`** — the same glass look without androidx or Compose: pure Java `View`s, minSdk 26.
- **Glass UI Demo** — a reference app written against the public API only, in 8 languages, and the regression bed for every screenshot in this repo.

## Requirements

| Item | Value |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, the floor of AGSL `RuntimeShader`); 26 for `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / Compose compiler plugin | 2.4.10 |
| Compose Multiplatform | 1.11.1 (resolves to androidx compose 1.11.2 on Android) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Host project | `android.useAndroidX=true`, and the tree must sit inside `COUITheme` |

## Install

Three ways, listed by how well each one is tested today.

**1. Source, no publishing (works today)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Local Maven (verified on every CI run)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```groovy
// settings.gradle
repositories { mavenLocal(); google(); mavenCentral() }
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. JitPack coordinates (configured, not yet built there)**

The publication is set up with JitPack-style coordinates (`com.github.GJR787878:liquid-compose`, sources jar included). `compileSdk 37` may exceed the SDK shipped by JitPack's build image, so treat the coordinate as "ready to publish" rather than "published": push it to JitPack or your own repository and the artifacts are already correct.

Icons are **not** part of the library's `api` dependencies — `LiquidNavItem` takes an `ImageVector`, so add `androidx.compose.material:material-icons-core` or your own icons.

## Modules

![Module dependencies](docs/images/modules.png)

| Module | Contents | Depends on |
| --- | --- | --- |
| `:glassbutton` | Pure Java glass views: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | nothing, no androidx |
| `:liquid-compose` | The library: navigation, 16 components, theme tokens, window helpers | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, the reference app | `:liquid-compose` |

## Documentation

- **[Project overview](docs/overview.en.md)** — what it is for, what it deliberately refuses to do, how it is built.
- **[Components by UI type](docs/components.md)** — start from what you want to build, each entry with a minimal call you can copy.
- **[API reference](docs/api.md)** — every public symbol, parameter semantics, anti-patterns.
- **[Integration](docs/integration.md)** — coordinates, host requirements, how to run the consumer check.
- **[AGENTS.md](AGENTS.md)** — repo map, invariants and verification checklist for AI agents.

The component and API references are currently written in Chinese; these READMEs are the multilingual entry point.

## Usage

One item list drives both layouts:

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Home"),
    LiquidNavItem(Icons.Filled.Star, label = "Saved"),
    LiquidNavItem(Icons.Filled.Settings, label = "Settings"),
)

COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
    GlassTheme {
        if (rememberIsWideScreenLayout()) {
            Row(Modifier.fillMaxSize()) {
                LiquidNavigationRail(
                    items = tabs,
                    selectedIndex = selected,
                    onSelected = { selected = it },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                )
                Page(Modifier.weight(1f), selected)
            }
        } else {
            val backdrop = rememberLayerBackdrop { drawRect(scheme.background); drawContent() }
            Box(Modifier.fillMaxSize()) {
                Page(Modifier.layerBackdrop(backdrop), selected)   // becomes the sampling source
                FloatingBottomBar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
                    selectedIndex = selected,
                    onSelected = { selected = it },
                    backdrop = backdrop,
                    tabsCount = tabs.size,                         // must equal the item count
                ) {
                    tabs.forEachIndexed { i, tab ->
                        FloatingBottomBarItem(
                            modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                            selected = selected == i,
                            onClick = { selected = i },
                        ) { Text(tab.label) }
                    }
                }
            }
        }
    }
}
```

Everything else — badges, buttons, dialogs, sheets, messages — is a single composable call; see [the component catalog](docs/components.md).

## Design notes

![Bottom bar geometry](docs/images/bottom-bar-metrics.png)

- The plate is exactly as wide as its items (`IntrinsicSize.Min`); it does not stretch to the screen. Give each item `rememberBottomBarItemWidth()` or your own maths.
- Capsule width is `(plateWidth - 8dp) / tabsCount`, the drag range is `0..tabsCount-1`, releasing snaps to `round()`. Bar height 64dp, inner padding 4dp, both shapes are `CircleShape`.

![Rail expansion](docs/images/rail-expand.png)

- Rail 78dp → 178dp, icon starts at 16dp, label at 48dp, linearly interpolated; progress is a single `animateFloatAsState`, so only the draw layer changes.
- Light and dark are not a filter. `GlassTokensLight` uses a hairline dark stroke and a stronger secondary-text alpha, because the white-on-white glass that looks right in the dark disappears on a white page.

## Glass UI Demo

`:sample` is built from the public API only and doubles as the acceptance bed: three pages, tab counts 3 / 4 / 5 with instant relayout, every component, a language button cycling English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी (English by default), and an in-app debug panel for badges, item count, haptics, light mode and RTL preview.

```bash
./gradlew :sample:assembleDebug     # debug
./gradlew :sample:assembleRelease   # R8 build, ~2.2 MB
```

JDK 17 plus Android SDK 37 is enough; put `sdk.dir` in `local.properties`. A signed build of this app is attached to [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Verification

- **CI** (`.github/workflows/build.yml`) runs on every push: `:sample:assembleRelease` with R8, plus a consumer job that publishes the library to a local Maven repository and compiles a separate project against that AAR.
- **Consumer check** (`tools/consumer-smoke`) exists because "it builds here" is not the same as "someone else can depend on it". It catches missing transitive dependencies, broken API signatures and host-setup requirements such as `android.useAndroidX`.
- **API surface** (`tools/api_surface.py`) prints the 47 public symbols; the number is asserted against `AGENTS.md`, so a public API cannot silently disappear.

## Scope

What this project deliberately does not do:

- It is not on Maven Central, and JitPack has not built it yet — see [Install](#install).
- The detailed component and API references are Chinese only.
- There are no instrumentation or screenshot tests; gestures, TalkBack order and 2.0× font behaviour are checked by hand on devices.
- minSdk 33 is a hard floor: without AGSL the glass degrades to a translucent surface, so older devices get the flat variant instead of a wrong-looking one.

## License

Apache-2.0. The bottom bar and the liquid-glass rendering derive from [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); blur, backdrop and shaders come from COUI. See [LICENSE](LICENSE).
