package com.gjr.liquid.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 玻璃家族的通用底板：圆角 + 半透明卡底 + 描边，其它组件都基于它。
 *
 * 想加自定义内容时直接用它，别再各自拼 `background + border`。
 */
@Composable
fun LiquidCard(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(tokens.cornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.backgroundElevated)
            .background(if (pressed) scheme.labelPrimary.copy(alpha = 0.07f) else Color.Transparent)
            .border(1.dp, tokens.strokeColor, shape)
            .semantics(mergeDescendants = true) {}
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                    ) { onClick() }
                } else Modifier
            )
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

/**
 * 玻璃列表项：左图标 + 主标题 / 副标题 + 右侧任意尾部内容（箭头、开关、徽标）。
 */
@Composable
fun LiquidListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.backgroundElevated)
            .background(if (pressed) scheme.labelPrimary.copy(alpha = 0.08f) else Color.Transparent)
            .border(1.dp, tokens.strokeColor, shape)
            .semantics(mergeDescendants = true) {}
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                    ) { onClick() }
                } else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = scheme.labelPrimary, fontSize = 15.sp)
            if (subtitle != null) {
                Text(text = subtitle, color = glassContentSecondary(), fontSize = 12.sp)
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

/**
 * 玻璃开关：整行可点，右侧是胶囊轨道 + 圆点，带 `Role.Switch` 语义。
 */
@Composable
fun LiquidSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(scheme.backgroundElevated)
            .background(if (pressed) scheme.labelPrimary.copy(alpha = 0.06f) else Color.Transparent)
            .border(1.dp, tokens.strokeColor, shape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
            ) { onCheckedChange(it) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = if (enabled) scheme.labelPrimary else glassContentSecondary(0.45f),
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(46.dp)
                .heightIn(min = 26.dp)
                .clip(CircleShape)
                .background(if (checked) scheme.primary else tokens.surfaceColor),
        ) {
            Box(
                modifier = Modifier
                    .padding(3.dp)
                    .size(20.dp)
                    .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

/**
 * 分段控件（互斥选择）：选中项填主色低透明底。
 *
 * @param options 选项文案
 * @param selectedIndex 选中下标
 */
@Composable
fun LiquidSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.backgroundElevated)
            .border(1.dp, tokens.strokeColor, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, option ->
            val active = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (active) scheme.primary.copy(alpha = 0.22f) else Color.Transparent)
                    .semantics {
                        role = Role.RadioButton
                        selected = active
                    }
                    .clickable { onSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    color = if (active) scheme.primary else glassContentSecondary(),
                    fontSize = 13.sp,
                )
            }
        }
    }
}

/**
 * 玻璃搜索框：前置图标由调用方给，右侧可挂清除按钮。
 */
@Composable
fun LiquidSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leading: (@Composable () -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.backgroundElevated)
            .border(1.dp, tokens.strokeColor, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(text = placeholder, color = glassContentSecondary(), fontSize = 14.sp)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                textStyle = TextStyle(color = scheme.labelPrimary, fontSize = 14.sp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * 玻璃顶栏：大标题 + 右侧动作区，滚动内容时贴顶使用。
 */
@Composable
fun LiquidTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val scheme = COUITheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = scheme.labelPrimary, fontSize = 22.sp)
            if (subtitle != null) {
                Text(text = subtitle, color = glassContentSecondary(), fontSize = 12.sp)
            }
        }
        if (actions != null) actions()
    }
}

/**
 * 玻璃底部弹层（Compose 版，替代 Java 的 `GlassDialog`）。
 *
 * 自己开一个全屏窗口层，遮罩铺满整屏、卡片贴底，放进任何 `Column` 都不会被父布局挤到中间。
 * 内容过高时请自己套 `verticalScroll`。
 */
@Composable
fun LiquidBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String? = null,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 640.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 退场要先播完动画再销毁窗口，所以用 mounted 拖住；progress 同时驱动遮罩与位移
    var mounted by remember { mutableStateOf(visible) }
    val progress = remember { Animatable(if (visible) 1f else 0f) }
    LaunchedEffect(visible) {
        if (visible) {
            mounted = true
            progress.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 520f))
            Unit
        } else if (mounted) {
            progress.animateTo(0f, tween(durationMillis = 160, easing = FastOutLinearInEasing))
            mounted = false
            Unit
        }
    }
    if (!mounted) return

    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val density = LocalDensity.current
    val travelPx = with(density) { 120.dp.toPx() }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .padding(horizontal = 12.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .offset { IntOffset(0, ((1f - progress.value) * travelPx).roundToInt()) }
                    .graphicsLayer { alpha = 0.2f + 0.8f * progress.value }
                    .clip(shape)
                    .background(scheme.backgroundElevated)
                    .border(1.dp, tokens.strokeColor, shape)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (title != null) {
                    Text(text = title, color = scheme.labelPrimary, fontSize = 17.sp)
                }
                content()
            }
        }
    }
}

/**
 * 玻璃对话框：始终居中的确认类弹窗，自带标题、正文与按钮行容器。
 *
 * 同样是全屏窗口层 + 自绘遮罩，平板上不会被平台默认宽度压成一条窄条。
 */
@Composable
fun LiquidDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    maxWidth: Dp = 420.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    var mounted by remember { mutableStateOf(visible) }
    val progress = remember { Animatable(if (visible) 1f else 0f) }
    LaunchedEffect(visible) {
        if (visible) {
            mounted = true
            progress.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 520f))
            Unit
        } else if (mounted) {
            progress.animateTo(0f, tween(durationMillis = 140, easing = FastOutLinearInEasing))
            mounted = false
            Unit
        }
    }
    if (!mounted) return

    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    val shape = RoundedCornerShape(22.dp)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * progress.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(24.dp)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .graphicsLayer {
                        alpha = 0.2f + 0.8f * progress.value
                        val s = 0.92f + 0.08f * progress.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(shape)
                    .background(scheme.backgroundElevated)
                    .border(1.dp, tokens.strokeColor, shape)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(text = title, color = scheme.labelPrimary, fontSize = 17.sp)
                content()
            }
        }
    }
}
