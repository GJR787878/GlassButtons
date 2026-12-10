# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · **Русский** · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Библиотека **жидкого стекла** для навигации на Android / Jetpack Compose: на телефоне это нижняя панель, которая преломляет содержимое под собой, на планшетах и развёрнутых складных устройствах — раскрывающаяся боковая панель. В комплекте набор стеклянных кнопок на чистом Java.

Отрисовка и анимация панели **перенесены без изменений из [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0). Никаких самодельных шейдеров и переписанных жестов.

![Адаптивная навигация: телефон / складной / планшет](docs/images/adaptive-navigation.png)

## Возможности

- **Нижняя панель** `FloatingBottomBar`: стеклянная плашка + увеличивающая преломляющая капсула + перетаскивание с пружиной + блик от наклона устройства, всё на backdrop / AGSL шейдерах COUI
- **Панель для планшетов и складных** `LiquidNavigationRail`: одна кнопка переключает узкую панель (иконка над подписью) и широкую (иконка слева, подпись справа); ширина и все координаты интерполируются линейно
- **Определение адаптивности** `rememberIsWideScreenLayout()`: ширина окна ≥ 600dp, развёрнутый складной экран (`FoldingFeature` FLAT / HALF_OPENED) или `smallestScreenWidthDp ≥ 600dp` — любого совпадения достаточно
- **Любое число вкладок**: 3 / 4 / 5 / N элементов делят ширину поровну, если `tabsCount` совпадает с числом элементов; `rememberBottomBarItemWidth()` считает ширину элемента от окна
- **Компоненты на чистом Java**: `:glassbutton` даёт стеклянные капсульные кнопки, радио, диалоги и навигацию без androidx и Compose
- **Демо-приложение** `Glass UI Demo`: три страницы, 8 языков (по умолчанию английский), мгновенное переключение 3 / 4 / 5 вкладок

## Модули

![Зависимости модулей](docs/images/modules.png)

| Модуль | Содержимое | Зависит от |
| --- | --- | --- |
| `:glassbutton` | Стеклянные View на Java (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | ничего, без androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo** — эталонное приложение из этого README | `:liquid-compose` |

Инструменты: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (нижняя граница COUI и `RuntimeShader`).

## Быстрый старт

Библиотеки нет на Maven — подключайте модулем:

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Телефон: нижняя панель из жидкого стекла

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // цвет, который видит плашка
    drawContent()                 // содержимое страницы попадает в backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // обязательно, иначе преломлять нечего
            .verticalScroll(rememberScrollState()),
    ) { /* содержимое страницы */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // должно совпадать с числом элементов
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // CompositionLocal из COUI, вариант из Material не работает
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Планшет / складной: раскрывающаяся панель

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

### Адаптивность: один список вкладок

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* как выше */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* как выше */)
    }
}
```

## Параметры

### `FloatingBottomBar`

| Параметр | Тип | Описание |
| --- | --- | --- |
| `selectedIndex` | `Int` | Текущий элемент, ограничивается `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | Нажатие и окончание перетаскивания |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, содержимое страницы как источник выборки |
| `tabsCount` | `Int` | **Должно совпадать с числом элементов**; задаёт ширину капсулы и диапазон; при изменении `key(tabsCount)` пересобирает жест |
| `modifier` | `Modifier` | Положение и внешние отступы |
| `isBlurEnabled` | `Boolean` | `false` — сплошная капсула без выборки фона |

### `LiquidNavigationRail`

| Параметр | По умолчанию | Описание |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, любое количество |
| `selectedIndex` / `onSelected` | — | Выбор и обработчик нажатия |
| `expanded` / `onExpandedChange` | — | Состояние раскрытия и кнопка сверху |
| `collapsedWidth` | `78.dp` | Ширина в свёрнутом виде |
| `expandedWidth` | `178.dp` | Ширина в раскрытом виде |
| `itemHeight` | `64.dp` | Высота элемента |
| `animationDurationMillis` | `280` | Длительность анимации, `LinearEasing` |
| `showDivider` | `true` | Разделитель 1dp справа |

### Вспомогательные функции

| Функция | Описание |
| --- | --- |
| `rememberIsWideScreenLayout()` | Нужна ли широкая навигация (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Ширина элемента = `(ширина окна - 20dp - 8dp) / tabsCount`, не меньше 48dp |

## Детали реализации

![Геометрия панели](docs/images/bottom-bar-metrics.png)

- Ширина плашки равна сумме ширин элементов (`Modifier.width(IntrinsicSize.Min)`), она **не** растягивается на весь экран; ширину элемента задавайте через `rememberBottomBarItemWidth()` или свою формулу
- Ширина капсулы = `(ширина плашки - 8dp) / tabsCount`; диапазон `0..tabsCount-1`; при отпускании прилипание по `round()`
- Высота панели 64dp, внутренний отступ 4dp, плашка и капсула — `CircleShape`

![Раскрытие панели](docs/images/rail-expand.png)

- Ширина 78dp → 178dp; иконка начинается с 16dp, подпись с 48dp, всё интерполируется линейно, поэтому подпись сдвигается, а не проявляется
- В свёрнутом виде иконка по центру, подпись под ней; в раскрытом — рядом
- Прогресс ведёт `animateFloatAsState(LinearEasing)`, меняется только слой отрисовки

## Стеклянные компоненты Java (`:glassbutton`)

Набор View без Compose; визуальные константы — в начале `GlassButtonDrawable.java`:

- `GlassCapsuleButton`: капсульная кнопка с тремя слоями стекла — обычное, выбранное, нажатое
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: радио, нижняя навигация, стеклянный диалог

## Glass UI Demo (`:sample`)

Отдельное приложение, написанное с нуля только на публичном API. Три страницы (Вкладка 1–3): переключение 3 / 4 / 5 вкладок, три переключателя, диалог с пятью вариантами и выводом выбора, полноэкранная вторая страница, кнопка языка по кругу **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (по умолчанию английский), группа радио, ползунок прозрачности с процентом и предпросмотром, диалог ввода текста, выбор цвета. Вторая страница — 20 переключателей и строка версии, третья — 10 описаний с переключателями на всю ширину.

```bash
./gradlew :sample:assembleDebug     # отладочная сборка
./gradlew :sample:assembleRelease   # сборка с R8, около 2.1 МБ
```

Достаточно JDK 17 + Android SDK 37, `sdk.dir` в `local.properties`.

## Версия и лицензия

Текущая версия **1.0.0** (`versionCode 1`), история — в [CHANGELOG.md](CHANGELOG.md).

Панель и жидкое стекло взяты из [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0), размытие и шейдеры — из `io.github.suqi8.coui.kmp` (COUI). Проект распространяется по Apache-2.0.
