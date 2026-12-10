# 接入方式 / Integration

> 本文档为中文；设计背景见 [`overview.md`](overview.md)（中文）/ [`overview.en.md`](overview.en.md)（English），八语 README 在仓库根目录。

## 依赖坐标

模块 `:liquid-compose`（Compose 版玻璃导航，本仓库主体）：

```kotlin
// settings.gradle 里要有 google() / mavenCentral()
dependencies {
    implementation("com.github.GJR787878:liquid-compose:1.0.0")
}
```

纯 Java 的 `:glassbutton`：

```kotlin
implementation("com.github.GJR787878:GlassButtons:1.0.0")
```

发布走 JitPack（`com.github.GJR787878`）。本地验证可以先 `./gradlew :liquid-compose:publishToMavenLocal`，然后把 `mavenLocal()` 放进仓库列表。

## 宿主工程的最低要求

| 项 | 值 | 说明 |
| --- | --- | --- |
| minSdk | 33 | 低于 33 无法走 AGSL 模糊，组件会退化成实底 |
| compileSdk | 37 | 库按 37 编译 |
| JDK / jvmTarget | 17 | |
| Kotlin | 2.4.10 | COUI 2.1.0 的元数据要求 |
| Compose 编译器插件 | 2.4.10 | `org.jetbrains.kotlin.plugin.compose` |
| Compose Multiplatform | 1.11.1 | 库的 `api` 依赖是 JetBrains 坐标，Android 上解析到 androidx compose 1.11.2 |
| `android.useAndroidX` | `true` | 忘了会直接报 `contains AndroidX dependencies` |

图标不在库的 `api` 依赖里，`LiquidNavItem` 需要 `ImageVector`，宿主自行加 `androidx.compose.material:material-icons-core`（或自己的图标资源）。

## 主题

组件颜色来自 COUI 的 `COUITheme.colorScheme`，所以宿主必须包一层 `COUITheme`：

```kotlin
COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
    GlassTheme {            // 注入玻璃尺寸 / 动效 / 描边 token
        App()
    }
}
```

`GlassTheme` 会按 `colorScheme.isDark` 自动选 `GlassTokensDark` / `GlassTokensLight`，需要改圆角、高度、次要文字浓度时传 `tokens = GlassTokensLight.copy(...)`。

## 怎么验证「这套东西真能用」

1. **CI 构建**：每次 push 跑 `:sample:assembleRelease`，见 `.github/workflows/build.yml`。
2. **消费者冒烟**：`tools/consumer-smoke` 是一个独立 Gradle 工程，只通过 Maven 坐标依赖已发布的 AAR，编译一段调用 `LiquidNavigationRail` / `LiquidCard` / `LiquidSwitch` / `LiquidSegmented` / `LiquidGlassButton` 的界面。它编过，就说明依赖解析、Compose 插件、API 签名、transitive 依赖都是通的。

   本地跑：

   ```bash
   ./gradlew :liquid-compose:publishToMavenLocal
   cd tools/consumer-smoke && ../../gradlew assembleDebug
   ```

3. **API 面**：`python3 tools/api_surface.py` 打印 47 个公开符号，改动 API 后数字会变，用来防误删。

运行时（真机手势、TalkBack、大字号）仍然只能装机验证，这部分没有自动化。
