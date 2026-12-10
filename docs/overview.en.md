# Project overview

> This document explains what the library is, why it is built this way, and where its boundaries are. It lists no API. For symbols see [api.md](api.md) (Chinese), for picking a component see [components.md](components.md) (Chinese), for integration see [integration.md](integration.md) (Chinese). 中文版：[overview.md](overview.md)。

## In one sentence

A navigation component set for Android / Jetpack Compose: a **liquid-glass bottom bar that refracts the page behind it** on phones, and an **expandable glass side rail** on tablets and unfolded foldables — one item list drives both.

## What problem it solves

`BottomNavigationView` and Compose's `NavigationBar` hit two ceilings:

1. **Visually they can only do a solid plate.** A bar that acts as a glass lens over scrolling content means writing the refraction yourself with `RuntimeShader`, wiring a backdrop, and computing the highlight.
2. **On tablets and foldables they are "a phone bar, bigger".** A wide window should switch to a side rail, but item widths, motion, selection state and RTL mirroring all have to be rebuilt.

This library puts both behind one API: a `List<LiquidNavItem>` plus `rememberIsWideScreenLayout()` decides the layout, and the glass rendering and gestures come from the upstream implementation instead of being reinvented here.

## Relationship to upstream (important)

The plate, the magnifying capsule, the drag gesture and `DampedDragAnimation` are **ported as-is from [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0) — package names changed, logic untouched. Blur, backdrop and shaders come from [COUI](https://github.com/suqi8/coui).

What that means in practice:

- Upstream is the visual and tactile baseline; this repository does not "improve" it into something else.
- Upstream bugs are inherited, which is why `smoothScrollTo` replaced `animateScrollTo` here (it crashed under R8) and why such traps are recorded as invariants in [AGENTS.md](../AGENTS.md).
- To change how the glass images (refraction strength, highlight direction), the entry point is `GlassTokens`, not constants scattered across components.

## What is in the box

| Layer | Contents |
| --- | --- |
| Navigation | `FloatingBottomBar`, `LiquidNavigationRail`, `LiquidNavItem`, `LiquidBadge` |
| Decisions | `rememberIsWideScreenLayout()`, `rememberLiquidNavLabelsVisible()`, `rememberBottomBarItemWidth()`, `rememberWindowPosture()` (fold hinge), `rememberBottomBarContentPadding()` |
| Content | `LiquidCard`, `LiquidListItem`, `LiquidSwitch`, `LiquidSegmented`, `LiquidSearchField`, `LiquidTopBar` |
| Feedback | `LiquidGlassButton` (three states), `LiquidInlineMessage`, `LiquidSnackbar`, `LiquidBottomSheet`, `LiquidDialog` |
| Theme | `GlassTheme`, `GlassTokens`, `GlassTokensDark` / `GlassTokensLight`, `LocalGlassTokens`, `glassContentSecondary()` |
| Pure Java | `:glassbutton`: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` |

47 public symbols in total; `python3 tools/api_surface.py` reproduces the count.

## Architecture and trade-offs

**Why not write the glass effect in-house.** Refraction needs an AGSL `RuntimeShader` plus a sampling layer (`rememberLayerBackdrop`); doing it yourself means tuning per GPU. Upstream is already tuned, so it is reused — the price is following COUI's version (currently 2.1.0).

**Why minSdk 33.** `RuntimeShader` starts at API 33. Below that the library does not crash, it degrades: `useBlur` becomes `false` and components paint a translucent surface with a stroke. Better flat than broken-looking.

**Why every dimension lives in a token.** Bar height, rail width, durations, stroke alpha, secondary-text density all sit in `GlassTokens`, one set per theme. Changing brand corner radius or bar height needs no source edit and no PR to the library.

**Why two token sets instead of a filter.** In the dark, white glass over white text reads as premium; the same combination on a white page reads as "nothing is there". `GlassTokensLight` therefore uses a hairline dark stroke, denser secondary text and a `surfaceColor` (light dark tint) in place of translucent white. That is not styling, it is the readability floor.

**Why only two navigation components.** A bottom bar and a rail cover phone, tablet and foldable. Other form factors (car, TV) need different interaction models; forcing them into the same API would only explode the parameter count.

## How it is verified

| Gate | Catches | Where |
| --- | --- | --- |
| Release build | Crashes introduced by R8 shrinking, over-aggressive resource trimming | CI `sample-release` |
| Consumer smoke | Missing transitive dependencies, API signature drift, host requirements such as `useAndroidX` | CI `consumer-smoke` + `tools/consumer-smoke` |
| API surface | A public symbol silently removed or changed | `tools/api_surface.py`, number asserted against `AGENTS.md` |
| Device | Gesture tracking, real blur output, TalkBack, 2.0× font | Manual, every release |

What is missing is stated just as plainly: no instrumentation tests, no screenshot diffing, no performance benchmark. Each needs time and a device matrix; manual checks stand in for now.

## When to use it, when not to

**Good fit**: a Compose app that wants one navigation system across phone and tablet with a glass look; a classic View codebase that wants the same glass buttons (use `:glassbutton`).

**Poor fit**: projects that must support minSdk below 33 (the glass degrades to a flat surface); projects that require zero third-party dependencies (COUI is a hard dependency); teams that need strict Material 3 conformance (this is its own visual language, not an M3 skin).

## Possible next steps

Ordered by value, none of them done:

1. **Maven Central publishing** — today it is source inclusion or local Maven; JitPack is configured but unproven (`compileSdk 37` may exceed its image).
2. **Instrumentation and screenshot tests** — move what can be automated out of the manual check (layout, selection state, light/dark).
3. **English components / API docs** — the READMEs are already multilingual; the detailed docs are Chinese only.
4. **More form factors** — car and TV need their own components, not a flag on the existing ones.
