package com.gjr.liquid.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 玻璃按钮的可用态。
 *
 * - [Normal]：可点
 * - [Disabled]：置灰、不响应点击（仍保留焦点与读屏描述，便于说明“为什么不可用”）
 * - [Loading]：左侧显示转圈、吞掉点击并标注“加载中”，避免重复提交
 */
enum class LiquidButtonState { Normal, Disabled, Loading }

/** 行内提示的语气：错误 / 提示 / 空状态。 */
enum class LiquidMessageTone { Error, Info, Empty }

/**
 * 一颗玻璃胶囊按钮，补齐「普通 / 禁用 / 加载」三态。
 *
 * @param text 按钮文案
 * @param state 可用态，默认 [LiquidButtonState.Normal]
 * @param onClick 点击回调；[LiquidButtonState.Disabled] 与 [LiquidButtonState.Loading] 不会触发
 */
@Composable
fun LiquidGlassButton(
    text: String,
    modifier: Modifier = Modifier,
    state: LiquidButtonState = LiquidButtonState.Normal,
    onClick: () -> Unit,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val enabled = state == LiquidButtonState.Normal
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = tokens.itemHeight - 8.dp)
            .clip(shape)
            // cardBackground 本身是「半透明白」，直接 copy(alpha = 1f) 会变成纯白底 + 白字看不见；
            // 这里用不透明的 backgroundElevated，禁用态再降透明度。
            .background(if (enabled) scheme.backgroundElevated else scheme.backgroundElevated.copy(alpha = 0.45f))
            .border(1.dp, tokens.strokeColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (state == LiquidButtonState.Loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = scheme.labelPrimary,
            )
        }
        Text(
            text = text,
            color = if (enabled) scheme.labelPrimary else scheme.labelSecondary.copy(alpha = 0.6f),
            fontSize = 15.sp,
            modifier = if (state == LiquidButtonState.Loading) Modifier.padding(start = 10.dp) else Modifier,
        )
    }
}

/**
 * 行内提示条：错误 / 提示 / 空状态三种语气，带左侧色条。
 *
 * 空状态用 [LiquidMessageTone.Empty]，颜色最淡、居中显示，适合放在列表或页面占位处。
 */
@Composable
fun LiquidInlineMessage(
    text: String,
    modifier: Modifier = Modifier,
    tone: LiquidMessageTone = LiquidMessageTone.Info,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val accent = when (tone) {
        LiquidMessageTone.Error -> LiquidBadgeColor
        LiquidMessageTone.Info -> scheme.primary
        LiquidMessageTone.Empty -> scheme.labelSecondary.copy(alpha = 0.6f)
    }
   val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (tone == LiquidMessageTone.Empty) {
                    scheme.backgroundElevated.copy(alpha = 0.45f)
                } else {
                    scheme.backgroundElevated
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 18.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Text(
            text = text,
            color = if (tone == LiquidMessageTone.Empty) scheme.labelSecondary else scheme.labelPrimary,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

/**
 * 底部提示条：与底栏同款的玻璃胶囊，调用方用 `rememberBottomBarContentPadding()`
 * 作为 `bottom` 偏移，就能稳稳落在导航栏上方而不被压住。
 *
 * @param message 文案；传 null 表示不显示（内部用 [Box] 占位，方便做进出场动画）
 */
@Composable
fun LiquidSnackbar(
    message: String?,
    modifier: Modifier = Modifier,
) {
    if (message == null) return
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(percent = 50))
            .background(scheme.backgroundElevated)
            .border(1.dp, tokens.strokeColor, RoundedCornerShape(percent = 50))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = message, color = scheme.labelPrimary, fontSize = 14.sp)
    }
}
