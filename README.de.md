# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · **Deutsch** · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Eine **Navigationsbibliothek im Liquid-Glass-Stil für Android / Jetpack Compose**. Auf dem Telefon ist die Navigation eine untere Leiste, die den Seiteninhalt dahinter bricht; auf Tablet und aufgeklapptem Foldable wird dieselbe Liste zu einer ausklappbaren Seitenleiste. Für Projekte ohne Compose liegt ein Satz Glas-Buttons in reinem Java bei.

Platte, vergrößernde Kapsel und Ziehgeste sind **unverändert aus [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** übernommen (Apache-2.0); Unschärfe, Backdrop und AGSL-Shader liefert [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). Kein selbstgebauter Shader, keine neu erfundene Geste.

![Adaptive Navigation: Telefon / Foldable / Tablet](docs/images/adaptive-navigation.png)

## Inhalt

- **`FloatingBottomBar`** – die Telefonleiste: Glasplatte, Kapsel, die den Inhalt darunter vergrößert und bricht, Ziehen mit Feder-Rücklauf, Glanz, der der Geräteneigung folgt. 3 / 4 / 5 / N Einträge teilen die Breite automatisch.
- **`LiquidNavigationRail`** – Leiste für Tablet und Foldable: ein Button wechselt zwischen schmal (Icon über Label) und breit (Icon neben Label), alle Koordinaten werden interpoliert, das Label gleitet statt zu verblassen. RTL-gespiegelt, unterbrechbare Feder.
- **`rememberIsWideScreenLayout()`** – eine Abfrage entscheidet Leiste oder Rail: Fenster ≥ 600dp, aufgeklapptes `FoldingFeature` oder `smallestScreenWidthDp ≥ 600dp`.
- **16 weitere Komponenten** – Badge (Punkt / Zahl / Text), Glas-Button mit drei Zuständen (normal, deaktiviert, lädt), Inline-Meldung, Snackbar, Karte, Listeneintrag, Schalter, Segmentsteuerung, Suchfeld, obere Leiste, Bottom-Sheet, Dialog.
- **`GlassTheme` + `GlassTokens`** – Größen, Dauer, Alpha und Kontur liegen in einem austauschbaren Token-Satz, mit getrennten Standardwerten für hell und dunkel. Einmal überschreiben, der ganze Baum folgt.
- **`:glassbutton`** – derselbe Glaseffekt ohne androidx und Compose: reine Java-`View`s, minSdk 26.
- **Glass UI Demo** – Referenz-App, ausschließlich gegen die öffentliche API geschrieben, in 8 Sprachen, und Prüfstand für alle Screenshots dieses Repos.

## Voraussetzungen

| Punkt | Wert |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, Untergrenze für AGSL `RuntimeShader`); 26 für `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / Compose-Compiler-Plugin | 2.4.10 |
| Compose Multiplatform | 1.11.1 (löst auf Android zu androidx compose 1.11.2 auf) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Host-Projekt | `android.useAndroidX=true`, und der Baum muss in `COUITheme` liegen |

## Einbindung

Drei Wege, sortiert nach dem heutigen Grad der Absicherung.

**1. Quellcode (funktioniert sofort)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Lokales Maven (wird in jedem CI-Lauf geprüft)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. JitPack-Koordinaten (konfiguriert, dort noch nicht gebaut)**

Die Publikation folgt der JitPack-Konvention (`com.github.GJR787878:liquid-compose`, inklusive Sources-Jar). `compileSdk 37` kann über dem SDK des JitPack-Build-Images liegen, daher ist die Koordinate „bereit zur Veröffentlichung“ und nicht „veröffentlicht“: zu JitPack oder einem eigenen Repository pushen, die Artefakte stimmen bereits.

Icons sind **nicht** Teil der `api`-Abhängigkeiten – `LiquidNavItem` erwartet ein `ImageVector`, also `androidx.compose.material:material-icons-core` oder eigene Icons ergänzen.

## Module

![Modulabhängigkeiten](docs/images/modules.png)

| Modul | Inhalt | Hängt ab von |
| --- | --- | --- |
| `:glassbutton` | Reine Java-Views: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | nichts, kein androidx |
| `:liquid-compose` | Die Bibliothek: Navigation, 16 Komponenten, Theme-Tokens, Fenster-Helfer | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, die Referenz-App | `:liquid-compose` |

## Dokumentation

- **[Projektüberblick](docs/overview.en.md)** – wofür es gedacht ist, was es bewusst nicht tut, wie es gebaut ist (Englisch).
- **[Komponenten nach UI-Typ](docs/components.md)** – vom Vorhaben zur Komponente, mit minimalem Aufruf (Chinesisch).
- **[API-Referenz](docs/api.md)** – jedes öffentliche Symbol und die Semantik der Parameter (Chinesisch).
- **[Integration](docs/integration.md)** – Koordinaten, Host-Anforderungen, Konsumenten-Check (Chinesisch).
- **[AGENTS.md](AGENTS.md)** – Repo-Karte und Invarianten für KI-Agenten (Englisch).

Die ausführlichen Referenzen sind derzeit chinesisch; die READMEs sind der mehrsprachige Einstieg.

## Beispiel

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Start"),
    LiquidNavItem(Icons.Filled.Star, label = "Favoriten"),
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
                tabsCount = tabs.size,          // muss der Anzahl der Einträge entsprechen
            ) { /* ein FloatingBottomBarItem pro Eintrag */ }
        }
    }
}
```

Alles andere – Badges, Buttons, Dialoge, Sheets, Meldungen – ist ein einzelner Composable-Aufruf; siehe [Katalog](docs/components.md).

## Design-Notizen

![Geometrie der Leiste](docs/images/bottom-bar-metrics.png)

- Die Platte ist genau so breit wie ihre Einträge (`IntrinsicSize.Min`) und dehnt sich nicht auf den Bildschirm; Breite pro Eintrag über `rememberBottomBarItemWidth()`.
- Kapselbreite `(Plattenbreite - 8dp) / tabsCount`, Ziehbereich `0..tabsCount-1`, beim Loslassen Einrasten auf `round()`. Höhe 64dp, Innenabstand 4dp, beide Formen `CircleShape`.

![Ausklappen der Leiste](docs/images/rail-expand.png)

- Leiste 78dp → 178dp, Icon ab 16dp, Label ab 48dp, alles linear interpoliert; ein einziges `animateFloatAsState` treibt den Fortschritt, es ändert sich nur die Zeichenebene.
- Hell und dunkel sind kein Filter. `GlassTokensLight` nutzt eine hauchdünne dunkle Kontur und ein dichteres Sekundärtext-Alpha: weißes Glas auf weißer Seite, im Dunkeln stimmig, verschwindet im Hellen.

## Demo

`:sample` nutzt nur die öffentliche API und dient als Abnahme: drei Seiten, 3 / 4 / 5 Einträge mit sofortigem Neu-Layout, alle Komponenten, ein Sprachbutton (English → 简体中文 → Русский → …, Standard Englisch) und ein Debug-Panel (Badges, Anzahl, Haptik, helles Theme, RTL-Vorschau).

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # R8-Build, ca. 2,2 MB
```

JDK 17 und Android SDK 37 genügen; `sdk.dir` in `local.properties`. Ein signierter Build hängt an den [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Verifikation

- **CI** (`.github/workflows/build.yml`) bei jedem Push: `:sample:assembleRelease` mit R8 plus ein Konsumenten-Job, der die Bibliothek in ein lokales Maven publiziert und ein separates Projekt gegen dieses AAR kompiliert.
- **Konsumenten-Check** (`tools/consumer-smoke`): „baut bei mir“ ist nicht „jemand kann es einbinden“. Er findet fehlende transitive Abhängigkeiten, kaputte Signaturen und Host-Anforderungen wie `android.useAndroidX`.
- **API-Oberfläche** (`tools/api_surface.py`): 47 öffentliche Symbole, die Zahl wird gegen `AGENTS.md` geprüft.

## Umfang

Was das Projekt bewusst nicht tut:

- Kein Maven Central, JitPack hat noch nicht gebaut – siehe [Einbindung](#einbindung).
- Die ausführlichen Referenzen gibt es nur auf Chinesisch.
- Keine Instrumentation- oder Screenshot-Tests; Gesten, TalkBack-Reihenfolge und 2,0×-Schrift werden am Gerät von Hand geprüft.
- minSdk 33 ist eine harte Grenze: ohne AGSL wird das Glas zur transluzenten Fläche, ältere Geräte bekommen die flache statt einer falsch aussehenden Variante.

## Lizenz

Apache-2.0. Leiste und Liquid-Glass-Rendering stammen von [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket); Unschärfe, Backdrop und Shader kommen von COUI. Siehe [LICENSE](LICENSE).
