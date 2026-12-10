# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · **Português** · [हिन्दी](README.hi.md)

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Biblioteca de **navegação em vidro líquido para Android / Jetpack Compose**. No celular a navegação é uma barra inferior que refrata a página atrás dela; no tablet e no dobrável aberto a mesma lista de abas vira um rail lateral expansível. Vem com um conjunto de botões de vidro fosco em Java puro para projetos sem Compose.

A placa, a cápsula ampliadora e o gesto de arrastar são **portados como estão de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0); desfoque, backdrop e shaders AGSL vêm do [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`). Sem shader caseiro, sem gesto reinventado.

![Navegação adaptativa: celular / dobrável / tablet](docs/images/adaptive-navigation.png)

## O que tem

- **`FloatingBottomBar`** — a barra do celular: placa de vidro, cápsula que amplia e refrata o conteúdo abaixo, arrasto com retorno elástico, brilho que acompanha a inclinação do aparelho. 3 / 4 / 5 / N itens dividem a largura automaticamente.
- **`LiquidNavigationRail`** — o rail de tablet e dobrável: um botão alterna entre estreito (ícone sobre rótulo) e largo (ícone ao lado), todas as coordenadas interpoladas, então o rótulo desliza em vez de sumir. Espelhado em RTL, mola interrompível.
- **`rememberIsWideScreenLayout()`** — uma chamada decide barra ou rail: janela ≥ 600dp, `FoldingFeature` aberto ou `smallestScreenWidthDp ≥ 600dp`.
- **16 outros componentes** — selo (ponto / número / texto), botão de vidro com estados normal, desabilitado e carregando, mensagem inline, snackbar, card, item de lista, switch, controle segmentado, campo de busca, barra superior, bottom sheet, diálogo.
- **`GlassTheme` + `GlassTokens`** — tamanhos, durações, opacidades e contornos num conjunto de tokens substituível, com padrões claros e escuros separados. Muda uma vez, a árvore inteira acompanha.
- **`:glassbutton`** — o mesmo visual sem androidx nem Compose: `View`s Java puras, minSdk 26.
- **Glass UI Demo** — app de referência escrito só contra a API pública, em 8 idiomas, e bancada de teste de todas as capturas do repositório.

## Requisitos

| Item | Valor |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, piso do `RuntimeShader` AGSL); 26 para `:glassbutton` |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / plugin do compilador Compose | 2.4.10 |
| Compose Multiplatform | 1.11.1 (resolve para androidx compose 1.11.2 no Android) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| Projeto hospedeiro | `android.useAndroidX=true`, e a árvore deve estar dentro de `COUITheme` |

## Instalação

Três caminhos, ordenados pelo grau de verificação hoje.

**1. Código-fonte (funciona já)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. Maven local (verificado em cada execução da CI)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. Coordenadas JitPack (configuradas, ainda não compiladas lá)**

A publicação segue a convenção do JitPack (`com.github.GJR787878:liquid-compose`, com sources jar). O `compileSdk 37` pode exceder o SDK da imagem de build do JitPack, então trate a coordenada como "pronta para publicar", não "publicada": envie ao JitPack ou ao seu repositório e os artefatos já estão corretos.

Ícones **não** fazem parte das dependências `api`: `LiquidNavItem` recebe um `ImageVector`, adicione `androidx.compose.material:material-icons-core` ou seus próprios ícones.

## Módulos

![Dependências entre módulos](docs/images/modules.png)

| Módulo | Conteúdo | Depende de |
| --- | --- | --- |
| `:glassbutton` | Views Java puras: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | nada, sem androidx |
| `:liquid-compose` | A biblioteca: navegação, 16 componentes, tokens, utilitários de janela | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, o app de referência | `:liquid-compose` |

## Documentação

- **[Visão geral do projeto](docs/overview.en.md)** — para que serve, o que não faz de propósito, como é construído (inglês).
- **[Componentes por tipo de UI](docs/components.md)** — parta do que você quer construir, com chamada mínima (chinês).
- **[Referência de API](docs/api.md)** — cada símbolo público e a semântica dos parâmetros (chinês).
- **[Integração](docs/integration.md)** — coordenadas, requisitos do hospedeiro, como rodar a checagem de consumidor (chinês).
- **[AGENTS.md](AGENTS.md)** — mapa do repositório e invariantes para agentes de IA (inglês).

As referências detalhadas estão em chinês; os READMEs são a porta de entrada multilíngue.

## Exemplo

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "Início"),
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
                tabsCount = tabs.size,          // deve ser igual ao número de itens
            ) { /* um FloatingBottomBarItem por aba */ }
        }
    }
}
```

Todo o resto — selos, botões, diálogos, sheets, mensagens — é uma chamada de composable; veja o [catálogo](docs/components.md).

## Notas de design

![Geometria da barra](docs/images/bottom-bar-metrics.png)

- A placa tem exatamente a largura dos itens (`IntrinsicSize.Min`), não estica até a tela; dê a largura com `rememberBottomBarItemWidth()`.
- Largura da cápsula `(largura da placa - 8dp) / tabsCount`, faixa de arrasto `0..tabsCount-1`, ao soltar encaixa em `round()`. Altura 64dp, padding interno 4dp, ambas as formas `CircleShape`.

![Expansão do rail](docs/images/rail-expand.png)

- Rail 78dp → 178dp, ícone começa em 16dp, rótulo em 48dp, tudo interpolado linearmente; um único `animateFloatAsState` conduz o progresso, só a camada de desenho muda.
- Claro e escuro não são filtro. `GlassTokensLight` usa contorno escuro finíssimo e alfa maior no texto secundário: o vidro branco sobre página branca, certo no escuro, desaparece no claro.

## Demo

`:sample` usa só a API pública e serve de aceite: três páginas, 3 / 4 / 5 abas com redistribuição imediata, todos os componentes, um botão de idioma que cicla English → 简体中文 → Русский → … (inglês por padrão) e um painel de depuração (selos, número de abas, háptico, tema claro, prévia RTL).

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # build com R8, ~2,2 MB
```

Basta JDK 17 e Android SDK 37; `sdk.dir` em `local.properties`. Uma build assinada está anexada em [Releases](https://github.com/GJR787878/GlassButtons/releases).

## Verificação

- **CI** (`.github/workflows/build.yml`) a cada push: `:sample:assembleRelease` com R8 e um job "consumidor" que publica a biblioteca num Maven local e compila um projeto independente contra esse AAR.
- **Checagem de consumidor** (`tools/consumer-smoke`): "compila aqui" não é "alguém consegue depender". Ela pega dependências transitivas faltando, assinaturas quebradas e exigências do hospedeiro como `android.useAndroidX`.
- **Superfície de API** (`tools/api_surface.py`): 47 símbolos públicos, o número é conferido contra `AGENTS.md`.

## Escopo

O que o projeto deliberadamente não faz:

- Não está no Maven Central e o JitPack ainda não compilou: veja [Instalação](#instalação).
- As referências detalhadas só existem em chinês.
- Não há testes de instrumentação nem screenshots; gestos, ordem do TalkBack e fonte 2,0× são conferidos à mão em aparelhos.
- minSdk 33 é piso rígido: sem AGSL o vidro degrada para superfície translúcida, então aparelhos antigos recebem a variante chapada, não uma que pareça errada.

## Licença

Apache-2.0. A barra e a renderização do vidro líquido derivam de [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket); desfoque, backdrop e shaders vêm do COUI. Veja [LICENSE](LICENSE).
