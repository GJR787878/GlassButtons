package com.gjr.liquid.component

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 玻璃组件的设计 token。
 *
 * 目的：把散落在组件内部的尺寸 / 动效 / 透明度收成一份可替换的配置，
 * 换品牌、换圆角、换动效时长时不需要改源码，`GlassTheme(tokens = ...)` 覆盖即可。
 *
 * 所有字段都有默认值，按需覆盖；深浅色各有一套默认值（[GlassTokensDark] / [GlassTokensLight]）。
 */
@Immutable
data class GlassTokens(
    /** 导航项高度（底栏项内容高度、侧栏单项高度共用）。 */
    val itemHeight: Dp = 64.dp,
    /** 底栏内部左右 padding，参与项宽计算。 */
    val barInnerPadding: Dp = 8.dp,
    /** 底栏内部单项之间的水平 padding（手势命中判定也用它）。 */
    val barItemSpacing: Dp = 4.dp,
    /** 侧栏收起宽。 */
    val railCollapsedWidth: Dp = 78.dp,
    /** 侧栏展开宽。 */
    val railExpandedWidth: Dp = 178.dp,
    /** 侧栏展开 / 收起动画时长。 */
    val railAnimationMillis: Int = 280,
    /** 玻璃容器填充透明度（仅在有模糊时生效；无模糊走实底）。 */
    val containerAlpha: Float = 0.4f,
    /**
     * 卡片 / 胶囊 / 开关轨道的实底颜色。
     *
     * 不要用 `COUITheme.colorScheme.cardBackground`：它是「半透明白」，浅色主题下铺在白页面上等于没有，
     * 胶囊和未选中的开关轨道会整块消失。
     */
    val surfaceColor: Color = Color.White.copy(alpha = 0.08f),
    /** 高光描边颜色与透明度。 */
    val strokeColor: Color = Color.White.copy(alpha = 0.18f),
    /** 分隔线颜色（侧栏右侧 1dp）。 */
    val dividerColor: Color = Color.White.copy(alpha = 0.08f),
    /** 指示器阴影半径。 */
    val indicatorShadowRadius: Dp = 10.dp,
    /** 指示器阴影透明度。 */
    val indicatorShadowAlpha: Float = 0.35f,
    /** 玻璃圆角（胶囊用 50% 时忽略）。 */
    val cornerRadius: Dp = 28.dp,
    /** 玻璃高光（镜面反射那道白边）的整体透明度；浅色背景要调低，否则一片糊白。 */
    val specularAlpha: Float = 0.75f,
    /**
     * 次要文字（说明、副标题、未选中项）的透明度。
     *
     * 用主文字色降透明度而不是直接用 `labelSecondary`：COUI 浅色主题里 `labelSecondary`
     * 只有 #737373 左右，12–14sp 的小字压在白底上几乎看不清；按透明度从 `labelPrimary`
     * 推出来，深浅两个模式的对比度都是可控的。
     */
    val contentSecondaryAlpha: Float = 0.60f,
    /** 侧栏展开 / 收起动画的弹性阻尼，越大越“硬”。 */
    val motionDampingRatio: Float = 0.9f,
    /** 侧栏展开 / 收起动画的刚度，越大越快。 */
    val motionStiffness: Float = 500f,
)

/** 深色背景下的默认 token：白边 + 半透明灰底。 */
val GlassTokensDark = GlassTokens()

/** 浅色背景下的默认 token：改用深色描边，透明度略高，避免白底上看不见边界。 */
val GlassTokensLight = GlassTokens(
    containerAlpha = 0.55f,
    strokeColor = Color.Black.copy(alpha = 0.10f),
    dividerColor = Color.Black.copy(alpha = 0.08f),
    indicatorShadowAlpha = 0.22f,
    specularAlpha = 0.35f,
    contentSecondaryAlpha = 0.75f,
    surfaceColor = Color.Black.copy(alpha = 0.06f),
)

/** 当前生效的 token，组件内部统一从这里取，不要在组件里写死 dp。 */
val LocalGlassTokens = staticCompositionLocalOf { GlassTokensDark }

/**
 * 次要文字颜色：从主题的主文字色降透明度推出来。
 *
 * 不要直接用 `COUITheme.colorScheme.labelSecondary`，浅色主题下它在白底上只有 4.8:1 左右，
 * 12–14sp 的说明文字会“糊”掉。
 */
@Composable
fun glassContentSecondary(alpha: Float = LocalGlassTokens.current.contentSecondaryAlpha): Color =
    COUITheme.colorScheme.labelPrimary.copy(alpha = alpha)

/**
 * 提供一套 token 给子树。默认按 [io.github.suqi8.coui.kmp.theme.COUITheme] 的明暗自动选深浅两套。
 *
 * ```kotlin
 * GlassTheme { App() }
 * GlassTheme(tokens = GlassTokensDark.copy(itemHeight = 72.dp)) { App() }
 * ```
 */
@Composable
fun GlassTheme(
    tokens: GlassTokens? = null,
    content: @Composable () -> Unit,
) {
    val isDark = io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme.isDark
    val resolved = tokens ?: if (isDark) GlassTokensDark else GlassTokensLight
    CompositionLocalProvider(LocalGlassTokens provides resolved, content = content)
}

/**
 * 设备是否真的能画玻璃模糊（API 33+ 且实现支持 AGSL `RuntimeShader`）。
 *
 * 返回 false 时组件会自动退化成「半透明实底 + 描边」，不会出现“关掉模糊后一片透明看不清”的情况。
 */
@Composable
fun rememberGlassBlurSupported(): Boolean {
    // AGSL RuntimeShader 从 API 33 才有；更低版本（或实现不支持时）由组件退化为实底。
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
}
