# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · **Español** · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Una biblioteca de **navegación de cristal líquido** para Android / Jetpack Compose: en el móvil es una barra inferior que refracta el contenido de detrás; en tabletas y plegables desplegados pasa a ser un raíl lateral desplegable. Incluye un conjunto de botones de cristal en Java puro.

El dibujo y las animaciones de la barra están **portados tal cual desde [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0). Sin shaders reescritos ni gestos reinventados.

![Navegación adaptable: móvil / plegable / tableta](docs/images/adaptive-navigation.png)

## Características

- **Barra inferior** `FloatingBottomBar`: placa de cristal + cápsula refractante que amplía + arrastre con retorno elástico + brillo según la inclinación, sobre el backdrop / los shaders AGSL de COUI
- **Raíl para tableta y plegable** `LiquidNavigationRail`: un botón alterna entre el raíl estrecho (icono arriba, texto abajo) y el ancho (icono a la izquierda, texto a la derecha); ancho y coordenadas interpolados linealmente
- **Detección adaptativa** `rememberIsWideScreenLayout()`: ancho ≥ 600dp, plegable desplegado (`FoldingFeature` FLAT / HALF_OPENED) o `smallestScreenWidthDp ≥ 600dp`; basta con que se cumpla una
- **Cualquier número de pestañas**: 3 / 4 / 5 / N elementos reparten el ancho, siempre que `tabsCount` coincida con el número real; `rememberBottomBarItemWidth()` calcula el ancho de cada uno
- **Componentes Java puros**: `:glassbutton` ofrece botones cápsula, radios, diálogos y barra de navegación sin androidx ni Compose
- **App de demostración** `Glass UI Demo`: tres páginas, 8 idiomas (inglés por defecto), cambio inmediato entre 3 / 4 / 5 pestañas

## Módulos

![Dependencias entre módulos](docs/images/modules.png)

| Módulo | Contenido | Depende de |
| --- | --- | --- |
| `:glassbutton` | Vistas de cristal en Java puro (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | nada, sin androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo**, la app de referencia de este README | `:liquid-compose` |

Herramientas: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (límite de COUI y `RuntimeShader`).

## Inicio rápido

La biblioteca no está en Maven: incluye el módulo.

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Móvil: barra inferior de cristal líquido

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // color que muestrea la placa
    drawContent()                 // el contenido entra en el backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // obligatorio, si no no hay nada que refractar
            .verticalScroll(rememberScrollState()),
    ) { /* contenido */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // debe igualar el número de elementos
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // CompositionLocal de COUI, el de Material no actúa
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Tableta / plegable: raíl desplegable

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

### Adaptativo: una sola lista de pestañas

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* igual que arriba */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* igual que arriba */)
    }
}
```

## Parámetros

### `FloatingBottomBar`

| Parámetro | Tipo | Descripción |
| --- | --- | --- |
| `selectedIndex` | `Int` | Elemento actual, acotado a `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | Pulsación y fin de arrastre |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, el contenido es la fuente de muestreo |
| `tabsCount` | `Int` | **Debe igualar el número de elementos**; define el ancho de la cápsula y el rango de arrastre; al cambiar, `key(tabsCount)` reconstruye el gesto |
| `modifier` | `Modifier` | Posición y márgenes |
| `isBlurEnabled` | `Boolean` | `false` deja una cápsula opaca sin muestreo |

### `LiquidNavigationRail`

| Parámetro | Por defecto | Descripción |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, longitud libre |
| `selectedIndex` / `onSelected` | — | Selección y callback |
| `expanded` / `onExpandedChange` | — | Estado desplegado y botón superior |
| `collapsedWidth` | `78.dp` | Ancho plegado |
| `expandedWidth` | `178.dp` | Ancho desplegado |
| `itemHeight` | `64.dp` | Alto de cada elemento |
| `animationDurationMillis` | `280` | Duración de la animación, `LinearEasing` |
| `showDivider` | `true` | Divisoria de 1dp a la derecha |

### Utilidades

| Función | Descripción |
| --- | --- |
| `rememberIsWideScreenLayout()` | Si usar navegación ancha (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Ancho recomendado = `(ancho ventana - 20dp - 8dp) / tabsCount`, nunca menos de 48dp |

## Detalles de diseño

![Geometría de la barra](docs/images/bottom-bar-metrics.png)

- La placa mide la suma de sus elementos (`Modifier.width(IntrinsicSize.Min)`), **no** se estira a la pantalla; completa el ancho con `rememberBottomBarItemWidth()` o tu propio cálculo
- Ancho de cápsula = `(ancho placa - 8dp) / tabsCount`; rango `0..tabsCount-1`; al soltar se ajusta con `round()`
- Alto 64dp, padding interno 4dp, placa y cápsula en `CircleShape`

![Despliegue del raíl](docs/images/rail-expand.png)

- Ancho 78dp → 178dp; icono en 16dp, texto en 48dp, interpolados linealmente: el texto se desplaza, no aparece con fundido
- Plegado: icono centrado y texto debajo. Desplegado: uno al lado del otro
- El progreso lo mueve `animateFloatAsState(LinearEasing)`, solo cambia la capa de dibujo

## Componentes Java (`:glassbutton`)

Un conjunto de View sin Compose; las constantes visuales están al inicio de `GlassButtonDrawable.java`:

- `GlassCapsuleButton`: botón cápsula con tres capas de cristal (normal, seleccionado, pulsado)
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: radio, navegación inferior, diálogo de cristal

## Glass UI Demo (`:sample`)

App de referencia escrita desde cero solo con la API pública. Tres páginas (Pestaña 1–3): 3 / 4 / 5 pestañas, tres interruptores, diálogo de cinco opciones que devuelve la elegida, página secundaria a pantalla completa, botón de idioma en ciclo **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (inglés por defecto), grupo de radios, deslizador de opacidad con porcentaje y vista previa, diálogo de texto y selector de color. Página 2: 20 interruptores y la línea de versión; página 3: 10 descripciones con interruptores de ancho completo.

```bash
./gradlew :sample:assembleDebug     # debug
./gradlew :sample:assembleRelease   # compilación con R8, unos 2,1 MB
```

Basta con JDK 17 + Android SDK 37; escribe `sdk.dir` en `local.properties`.

## Versión y licencia

Versión actual **1.0.0** (`versionCode 1`); historial en [CHANGELOG.md](CHANGELOG.md).

La barra y el cristal líquido vienen de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); el desenfoque y los shaders, de `io.github.suqi8.coui.kmp` (COUI). Este proyecto también se publica bajo Apache-2.0.
