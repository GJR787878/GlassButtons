# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · **Español** · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Biblioteca de **navegación de vidrio líquido para Android / Jetpack Compose**. En el móvil la navegación es una barra inferior que refracta la página que tiene detrás; en tableta y en plegable desplegado la misma lista de pestañas se convierte en un raíl lateral desplegable. Incluye un juego de botones de vidrio esmerilado en Java puro para proyectos sin Compose.

La placa, la cápsula ampliadora y el gesto de arrastre están **portados tal cual desde [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0); el desenfoque, el backdrop y los shaders AGSL los aporta [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). Ni shaders propios ni gestos reinventados.

![Navegación adaptable: móvil / plegable / tableta](docs/images/adaptive-navigation.png)

## Qué incluye

- **`FloatingBottomBar`** — la barra del móvil: placa de vidrio, cápsula que amplía y refracta el contenido de debajo, arrastre con retorno elástico, brillo que sigue la inclinación del dispositivo. 3 / 4 / 5 / N elementos reparten el ancho automáticamente.
- **`LiquidNavigationRail`** — el raíl de tableta y plegable: un botón alterna entre estrecho (icono sobre etiqueta) y ancho (icono al lado), todas las coordenadas se interpolan, así la etiqueta se desliza en lugar de desvanecerse. Espejado en RTL, muelle interrumpible.
- **`rememberIsWideScreenLayout()`** — una llamada decide barra o raíl: ventana ≥ 600dp, `FoldingFeature` desplegado o `smallestScreenWidthDp ≥ 600dp`.
- **16 componentes más** — insignia (punto / número / texto), botón de vidrio con estados normal, desactivado y cargando, mensaje en línea, snackbar, tarjeta, fila de lista, interruptor, control segmentado, campo de búsqueda, barra superior, hoja inferior, diálogo.
- **`GlassTheme` + `GlassTokens`** — tamaños, duraciones, opacidades y bordes viven en un conjunto de tokens sustituible, con valores claros y oscuros separados. Se cambia una vez y todo el árbol sigue.
- **`:glassbutton`** — el mismo aspecto sin androidx ni Compose: `View`s Java puras, minSdk 26.
- **Glass UI Demo** — app de referencia escrita solo contra la API pública, en 8 idiomas, y banco de pruebas de todas las capturas del repositorio.

## Requisitos

| Elemento | Valor |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, mínimo de `RuntimeShader` AGSL); 26 para `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / plugin del compilador Compose | 2.4.10 |
| Compose Multiplatform | 1.11.1 (se resuelve a androidx compose 1.11.2 en Android) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Proyecto anfitrión | `android.useAndroidX=true`, y el árbol debe ir dentro de `COUITheme` |

## Instalación

Tres vías, ordenadas por el grado de verificación actual.

**1. Código fuente (funciona ya)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Maven local (se comprueba en cada ejecución de CI)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. Coordenadas JitPack (configuradas, aún no compiladas allí)**

La publicación sigue la convención de JitPack (`com.github.GJR787878:liquid-compose`, con sources jar). `compileSdk 37` puede superar el SDK de la imagen de compilación de JitPack, así que toma la coordenada como «lista para publicar», no «publicada»: súbela a JitPack o a tu repositorio y los artefactos ya son correctos.

Los iconos **no** forman parte de las dependencias `api`: `LiquidNavItem` recibe un `ImageVector`, añade `androidx.compose.material:material-icons-core` o tus propios iconos.

## Módulos

![Dependencias entre módulos](docs/images/modules.png)

| Módulo | Contenido | Depende de |
| --- | --- | --- |
| `:glassbutton` | Vistas Java puras: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | nada, sin androidx |
| `:liquid-compose` | La biblioteca: navegación, 16 componentes, tokens, utilidades de ventana | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, la app de referencia | `:liquid-compose` |

## Documentación

- **[Visión general del proyecto](docs/overview.en.md)** — para qué sirve, qué no hace a propósito, cómo está construido (inglés).
- **[Componentes por tipo de UI](docs/components.md)** — parte de lo que quieres construir, con una llamada mínima (chino).
- **[Referencia de API](docs/api.md)** — cada símbolo público y la semántica de sus parámetros (chino).
- **[Integración](docs/integration.md)** — coordenadas, requisitos del anfitrión, cómo ejecutar la comprobación de consumidor (chino).
- **[AGENTS.md](AGENTS.md)** — mapa del repositorio e invariantes para agentes de IA (inglés).

Las referencias detalladas están en chino; los README son el punto de entrada multilingüe.

## Ejemplo

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Inicio"),
    LiquidNavItem(Icons.Filled.Star, label = "Favoritos"),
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
                tabsCount = tabs.size,          // debe coincidir con el número de elementos
            ) { /* un FloatingBottomBarItem por pestaña */ }
        }
    }
}
```

Todo lo demás — insignias, botones, diálogos, hojas, mensajes — es una sola llamada de composable; ver el [catálogo](docs/components.md).

## Notas de diseño

![Geometría de la barra](docs/images/bottom-bar-metrics.png)

- La placa mide exactamente el ancho de sus elementos (`IntrinsicSize.Min`), no se estira a la pantalla; da el ancho con `rememberBottomBarItemWidth()`.
- Ancho de cápsula `(ancho placa - 8dp) / tabsCount`, rango de arrastre `0..tabsCount-1`, al soltar ajusta a `round()`. Alto 64dp, relleno interior 4dp, ambas formas `CircleShape`.

![Despliegue del raíl](docs/images/rail-expand.png)

- Raíl 78dp → 178dp, icono desde 16dp, etiqueta desde 48dp, todo interpolado linealmente; un solo `animateFloatAsState` mueve el progreso, solo cambia la capa de dibujo.
- Claro y oscuro no son un filtro. `GlassTokensLight` usa un borde oscuro finísimo y un alfa mayor en el texto secundario: el vidrio blanco sobre página blanca, correcto en oscuro, desaparece en claro.

## Demo

`:sample` solo usa la API pública y sirve de aceptación: tres páginas, 3 / 4 / 5 pestañas con redistribución inmediata, todos los componentes, un botón de idioma que cicla English → 简体中文 → Русский → … (inglés por defecto) y un panel de depuración (insignias, número de pestañas, háptica, tema claro, vista RTL).

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # build con R8, ~2,2 MB
```

Basta con JDK 17 y Android SDK 37; `sdk.dir` en `local.properties`. Una compilación firmada está adjunta en [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Verificación

- **CI** (`.github/workflows/build.yml`) en cada push: `:sample:assembleRelease` con R8 y un trabajo «consumidor» que publica la biblioteca en un Maven local y compila un proyecto independiente contra ese AAR.
- **Comprobación de consumidor** (`tools/consumer-smoke`): «compila en mi máquina» no es «alguien puede depender de esto». Detecta dependencias transitivas ausentes, firmas rotas y requisitos del anfitrión como `android.useAndroidX`.
- **Superficie de API** (`tools/api_surface.py`): 47 símbolos públicos, el número se contrasta con `AGENTS.md`.

## Alcance

Lo que el proyecto deliberadamente no hace:

- No está en Maven Central y JitPack aún no lo ha compilado: ver [Instalación](#instalación).
- Las referencias detalladas solo están en chino.
- No hay pruebas de instrumentación ni capturas; gestos, orden de TalkBack y fuente 2,0× se revisan a mano en dispositivos.
- minSdk 33 es un límite duro: sin AGSL el vidrio se degrada a superficie translúcida, así que los dispositivos antiguos reciben la variante plana y no una que se vea mal.

## Licencia

Apache-2.0. La barra y el renderizado de vidrio líquido derivan de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket); el desenfoque, el backdrop y los shaders los aporta COUI. Ver [LICENSE](LICENSE).
