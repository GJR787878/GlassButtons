# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · **Русский** · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Библиотека **навигации в стиле «жидкого стекла» для Android / Jetpack Compose**. На телефоне навигация — это нижняя панель, которая преломляет содержимое страницы под собой; на планшете и на развёрнутом складном устройстве тот же список пунктов превращается в раскрывающуюся боковую панель. В комплекте идёт набор стеклянных кнопок на чистом Java для проектов без Compose.

Пластина, увеличивающая капсула и жест перетаскивания перенесены без изменений из [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); размытие, backdrop и шейдеры AGSL предоставляет [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). Собственных шейдеров и переписанных жестов здесь нет.

![Адаптивная навигация: телефон / складной / планшет](docs/images/adaptive-navigation.png)

## Что внутри

- **`FloatingBottomBar`** — панель на телефоне: стеклянная пластина, капсула, которая увеличивает и преломляет содержимое под ней, перетаскивание с пружинным возвратом, блик, следующий за наклоном устройства. 3 / 4 / 5 / N пунктов сами делят ширину.
- **`LiquidNavigationRail`** — боковая панель для планшетов и складных устройств: одна кнопка переключает узкий вид (иконка над подписью) и широкий (иконка рядом с подписью), все координаты интерполируются, поэтому подпись «уезжает», а не растворяется. Зеркалится в RTL, пружина прерываемая.
- **`rememberIsWideScreenLayout()`** — одно решение за вас: ширина окна ≥ 600dp, развёрнутый `FoldingFeature` или `smallestScreenWidthDp ≥ 600dp`.
- **Ещё 16 компонентов** — значок (точка / число / текст), стеклянная кнопка с состояниями обычное—выключено—загрузка, встроенное сообщение, snackbar, карточка, элемент списка, переключатель, сегментированный контрол, поле поиска, верхняя панель, нижний лист, диалог.
- **`GlassTheme` + `GlassTokens`** — все размеры, длительности, прозрачности и обводки собраны в один заменяемый набор токенов, с отдельными значениями для светлой и тёмной темы. Меняете один раз — меняется всё дерево.
- **`:glassbutton`** — тот же вид без androidx и Compose: чистые Java `View`, minSdk 26.
- **Glass UI Demo** — приложение-пример, написанное только на публичном API, на 8 языках, и одновременно полигон для всех скриншотов в репозитории.

## Требования

| Параметр | Значение |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, минимум для AGSL `RuntimeShader`); 26 для `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / плагин компилятора Compose | 2.4.10 |
| Compose Multiplatform | 1.11.1 (на Android разрешается в androidx compose 1.11.2) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Проект-хозяин | `android.useAndroidX=true`, и дерево должно быть внутри `COUITheme` |

## Подключение

Три способа, по убыванию степени проверенности на сегодня.

**1. Исходники (работает сразу)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Локальный Maven (проверяется на каждом прогоне CI)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. Координаты JitPack (настроены, но там ещё не собирались)**

Публикация настроена в стиле JitPack (`com.github.GJR787878:liquid-compose`, с sources jar). `compileSdk 37` может превышать SDK в образе сборки JitPack, поэтому координата — «готова к публикации», а не «опубликована»: отправьте её на JitPack или в свой репозиторий, артефакты уже корректны.

Иконки **не** входят в `api`-зависимости библиотеки — `LiquidNavItem` принимает `ImageVector`, добавьте `androidx.compose.material:material-icons-core` или свои.

## Модули

![Зависимости модулей](docs/images/modules.png)

| Модуль | Содержимое | Зависит от |
| --- | --- | --- |
| `:glassbutton` | Чистые Java-представления: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | ничего, без androidx |
| `:liquid-compose` | Библиотека: навигация, 16 компонентов, токены темы, помощники окна | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, приложение-пример | `:liquid-compose` |

## Документация

- **[Обзор проекта](docs/overview.en.md)** — для чего это, чего здесь сознательно нет, как устроено (английский).
- **[Компоненты по типу UI](docs/components.md)** — от задачи к компоненту, с минимальным вызовом (китайский).
- **[Справочник API](docs/api.md)** — каждый публичный символ и семантика параметров (китайский).
- **[Подключение](docs/integration.md)** — координаты, требования к хосту, проверка потребителем (китайский).
- **[AGENTS.md](AGENTS.md)** — карта репозитория и инварианты для AI-агентов (английский).

Подробные справочники пока на китайском; README — многоязычная точка входа.

## Пример

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Главная"),
    LiquidNavItem(Icons.Filled.Star, label = "Избранное"),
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
                tabsCount = tabs.size,          // должно совпадать с числом пунктов
            ) { /* FloatingBottomBarItem для каждого пункта */ }
        }
    }
}
```

Остальное — значки, кнопки, диалоги, листы, сообщения — один вызов composable, см. [каталог компонентов](docs/components.md).

## Замечания по дизайну

![Геометрия нижней панели](docs/images/bottom-bar-metrics.png)

- Пластина ровно по ширине пунктов (`IntrinsicSize.Min`), она не растягивается на экран; ширину пункта берите из `rememberBottomBarItemWidth()`.
- Ширина капсулы `(ширина пластины - 8dp) / tabsCount`, диапазон перетаскивания `0..tabsCount-1`, отпускание прилипает к `round()`. Высота 64dp, внутренние отступы 4dp, обе формы — `CircleShape`.

![Раскрытие боковой панели](docs/images/rail-expand.png)

- Панель 78dp → 178dp, иконка с 16dp, подпись с 48dp, всё линейно интерполируется; прогресс — один `animateFloatAsState`, меняется только слой отрисовки.
- Светлая и тёмная темы — не фильтр. `GlassTokensLight` использует тонкую тёмную обводку и более плотный вторичный текст: «белое стекло на белой странице» в светлой теме просто исчезает.

## Демо

`:sample` написан только на публичном API и служит приёмкой: три страницы, 3 / 4 / 5 пунктов с мгновенной перестройкой, все компоненты, кнопка языка English → 简体中文 → Русский → … (по умолчанию английский) и панель отладки (значки, число пунктов, тактильная отдача, светлая тема, RTL).

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # сборка с R8, ~2.2 МБ
```

Достаточно JDK 17 и Android SDK 37; `sdk.dir` в `local.properties`. Подписанная сборка приложена к [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Проверка

- **CI** (`.github/workflows/build.yml`) на каждый push: `:sample:assembleRelease` с R8 и отдельная задача «потребителя» — публикация библиотеки в локальный Maven и компиляция независимого проекта против этого AAR.
- **Проверка потребителем** (`tools/consumer-smoke`): «собирается у меня» ≠ «кто-то сможет подключить». Ловит отсутствующие транзитивные зависимости, сломанные сигнатуры и требования хоста вроде `android.useAndroidX`.
- **Поверхность API** (`tools/api_surface.py`) — 47 публичных символов, число сверяется с `AGENTS.md`.

## Границы

Чего здесь сознательно нет:

- Нет публикации в Maven Central, JitPack ещё не собирал проект — см. [Подключение](#подключение).
- Подробные справочники только на китайском.
- Нет instrumentation- и скриншот-тестов: жесты, порядок TalkBack и шрифт 2.0× проверяются руками на устройствах.
- minSdk 33 — жёсткий порог: без AGSL стекло вырождается в полупрозрачную поверхность, старые устройства получают «плоский» вариант, а не неправильный.

## Лицензия

Apache-2.0. Нижняя панель и отрисовка стекла происходят из [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket); размытие, backdrop и шейдеры предоставляет COUI. См. [LICENSE](LICENSE).
