# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · **Português** · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Uma biblioteca de **navegação em vidro líquido** para Android / Jetpack Compose: no celular é uma barra inferior que refrata o conteúdo atrás dela; em tablets e dobráveis abertos vira um trilho lateral expansível. Vem com um conjunto de botões de vidro em Java puro.

O desenho e as animações da barra são **portados sem alterações de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0). Sem shaders reescritos, sem gestos reinventados.

![Navegação adaptativa: celular / dobrável / tablet](docs/images/adaptive-navigation.png)

## Recursos

- **Barra inferior** `FloatingBottomBar`: placa de vidro + cápsula refratante que amplia + arrasto com retorno elástico + brilho conforme a inclinação, usando o backdrop / shaders AGSL do COUI
- **Trilho para tablet e dobrável** `LiquidNavigationRail`: um botão alterna entre o trilho estreito (ícone acima do texto) e o largo (ícone à esquerda, texto à direita); largura e coordenadas interpoladas linearmente
- **Detecção adaptativa** `rememberIsWideScreenLayout()`: largura da janela ≥ 600dp, dobrável aberto (`FoldingFeature` FLAT / HALF_OPENED) ou `smallestScreenWidthDp ≥ 600dp` — qualquer acerto basta
- **Qualquer número de abas**: 3 / 4 / 5 / N itens dividem a largura, desde que `tabsCount` corresponda ao número real; `rememberBottomBarItemWidth()` calcula a largura de cada item
- **Componentes Java puros**: `:glassbutton` traz botões cápsula, rádios, diálogos e barra de navegação sem androidx nem Compose
- **App de demonstração** `Glass UI Demo`: três páginas, 8 idiomas (inglês por padrão), troca imediata entre 3 / 4 / 5 abas

## Módulos

![Dependências dos módulos](docs/images/modules.png)

| Módulo | Conteúdo | Depende de |
| --- | --- | --- |
| `:glassbutton` | Views de vidro em Java puro (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | nada, sem androidx |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo**, o app de referência deste README | `:liquid-compose` |

Ferramentas: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (limite do COUI e do `RuntimeShader`).

## Início rápido

A biblioteca não está no Maven — inclua o módulo:

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### Celular: barra inferior de vidro líquido

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // cor amostrada pela placa
    drawContent()                 // o conteúdo entra no backdrop
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // obrigatório, senão não há o que refratar
            .verticalScroll(rememberScrollState()),
    ) { /* conteúdo */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // deve igualar o número de itens
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // CompositionLocal do COUI, o do Material não surte efeito
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### Tablet / dobrável: trilho expansível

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

### Adaptativo: uma única lista de abas

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* como acima */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* como acima */)
    }
}
```

## Parâmetros

### `FloatingBottomBar`

| Parâmetro | Tipo | Descrição |
| --- | --- | --- |
| `selectedIndex` | `Int` | Item atual, limitado a `0..tabsCount-1` |
| `onSelected` | `(Int) -> Unit` | Toque e fim de arrasto |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, o conteúdo é a fonte de amostragem |
| `tabsCount` | `Int` | **Deve igualar o número de itens**; define a largura da cápsula e o intervalo de arrasto; ao mudar, `key(tabsCount)` reconstrói o gesto |
| `modifier` | `Modifier` | Posição e margens |
| `isBlurEnabled` | `Boolean` | `false` deixa a cápsula opaca, sem amostragem |

### `LiquidNavigationRail`

| Parâmetro | Padrão | Descrição |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, tamanho livre |
| `selectedIndex` / `onSelected` | — | Seleção e callback de toque |
| `expanded` / `onExpandedChange` | — | Estado expandido e botão superior |
| `collapsedWidth` | `78.dp` | Largura recolhida |
| `expandedWidth` | `178.dp` | Largura expandida |
| `itemHeight` | `64.dp` | Altura do item |
| `animationDurationMillis` | `280` | Duração da animação, `LinearEasing` |
| `showDivider` | `true` | Divisória de 1dp à direita |

### Utilitários

| Função | Descrição |
| --- | --- |
| `rememberIsWideScreenLayout()` | Se deve usar navegação larga (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | Largura recomendada = `(largura da janela - 20dp - 8dp) / tabsCount`, nunca abaixo de 48dp |

## Detalhes de design

![Geometria da barra](docs/images/bottom-bar-metrics.png)

- A placa tem a largura da soma dos itens (`Modifier.width(IntrinsicSize.Min)`), **não** estica até a tela; ajuste a largura com `rememberBottomBarItemWidth()` ou seu próprio cálculo
- Largura da cápsula = `(largura da placa - 8dp) / tabsCount`; intervalo `0..tabsCount-1`; ao soltar, encaixe por `round()`
- Altura 64dp, padding interno 4dp, placa e cápsula em `CircleShape`

![Expansão do trilho](docs/images/rail-expand.png)

- Largura 78dp → 178dp; ícone em 16dp, texto em 48dp, interpolados linearmente: o texto desliza em vez de surgir
- Recolhido: ícone centralizado e texto abaixo. Expandido: lado a lado
- O progresso vem de `animateFloatAsState(LinearEasing)`, muda apenas a camada de desenho

## Componentes Java (`:glassbutton`)

Um conjunto de Views sem Compose; as constantes visuais ficam no topo de `GlassButtonDrawable.java`:

- `GlassCapsuleButton`: botão cápsula com três camadas de vidro (normal, selecionado, pressionado)
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: rádio, navegação inferior, diálogo de vidro

## Glass UI Demo (`:sample`)

App de referência escrito do zero apenas com a API pública. Três páginas (Aba 1–3): 3 / 4 / 5 abas, três interruptores, diálogo de cinco opções que devolve a escolhida, página secundária em tela cheia, botão de idioma em ciclo **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (inglês por padrão), grupo de rádios, controle de opacidade com porcentagem e prévia, diálogo de texto e seletor de cor. Página 2: 20 interruptores e a linha de versão; página 3: 10 descrições com interruptores de largura total.

```bash
./gradlew :sample:assembleDebug     # debug
./gradlew :sample:assembleRelease   # build com R8, cerca de 2,1 MB
```

Basta JDK 17 + Android SDK 37; escreva `sdk.dir` em `local.properties`.

## Versão e licença

Versão atual **1.0.0** (`versionCode 1`); histórico em [CHANGELOG.md](CHANGELOG.md).

A barra e o vidro líquido vêm de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0); o desfoque e os shaders, de `io.github.suqi8.coui.kmp` (COUI). Este projeto também é publicado sob Apache-2.0.
