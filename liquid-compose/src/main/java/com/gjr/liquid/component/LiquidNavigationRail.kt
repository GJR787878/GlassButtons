package com.gjr.liquid.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

/**
 * 液态玻璃导航栏在宽屏（平板 / 折叠屏展开）下的侧边栏形态。
 *
 * 收起时是窄栏（图标在上、文字在下），点顶部按钮展开成宽栏（图标在左、文字在右）；
 * 栏宽、图标与文字的坐标全部用 LinearEasing 线性插值，文字是平移过去的，不做淡入淡出。
 *
 * 用法与 [FloatingBottomBar] 对齐：给同一份 tab 列表，按窗口宽度在两者之间切换即可，
 * 参考 `rememberIsWideScreenLayout()`。
 *
 * @param items 导航项（图标 + 文案），数量不限：超出可用高度时栏内可上下滚动
 * @param selectedIndex 当前选中项
 * @param onSelected 点击某一项
 * @param expanded 是否展开
 * @param onExpandedChange 顶部按钮点击回调
 * @param scrollState 导航项列表的滚动状态，可用于“重按已选回顶 / 切页拖动选中项入视野”
 * @param collapsedWidth 收起时的栏宽
 * @param expandedWidth 展开时的栏宽
 * @param itemHeight 单项高度
 * @param animationDurationMillis 展开 / 收起动画时长（线性）
 * @param showDivider 右侧是否画 1dp 分隔线
 */
@Composable
fun LiquidNavigationRail(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    hapticFeedbackEnabled: Boolean = true,
    showLabels: Boolean = rememberLiquidNavLabelsVisible(),
    collapsedWidth: Dp = LocalGlassTokens.current.railCollapsedWidth,
    expandedWidth: Dp = LocalGlassTokens.current.railExpandedWidth,
    itemHeight: Dp = LocalGlassTokens.current.itemHeight,
    animationDurationMillis: Int = LocalGlassTokens.current.railAnimationMillis,
    showDivider: Boolean = true,
) {
    val scheme = COUITheme.colorScheme
    val tokens = LocalGlassTokens.current
    // spring 可被打断：展开到一半再点收起不会“先走完再反向”
    val progress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(
            dampingRatio = tokens.motionDampingRatio,
            stiffness = tokens.motionStiffness,
        ),
        label = "liquidRailProgress",
    )
    val railWidth = collapsedWidth + (expandedWidth - collapsedWidth) * progress
    val railScrollState = scrollState
    val density = LocalDensity.current
    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val performHaptic: () -> Unit = {
        if (hapticFeedbackEnabled) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        }
    }
    val iconStartPx = with(density) { 16.dp.toPx() }
    val labelStartPx = with(density) { 48.dp.toPx() }

    // 选中项变化时把它滚进视野，免得从底栏（可能是“更多”里的深层项）切到侧栏后看不到当前页。
    val stepPx = with(density) { (itemHeight + 6.dp).toPx() }
    LaunchedEffect(selectedIndex, items.size) {
        if (items.isEmpty()) return@LaunchedEffect
        val viewport = railScrollState.viewportSize
        val center = if (viewport > 0) viewport * 0.35f else 0f
        val target = (selectedIndex * stepPx - center).roundToInt()
        railScrollState.smoothScrollTo(target.coerceIn(0, railScrollState.maxValue))
    }

    Row(modifier = modifier) {
        if (isRtl && showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(tokens.dividerColor),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(railWidth)
                .background(scheme.background)
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Vertical))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Vertical))
                .padding(vertical = 8.dp),
        ) {
            // 顶部展开 / 收起按钮
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clickable { onExpandedChange(!expanded) },
                contentAlignment = Alignment.CenterStart,
            ) {
                PanelToggleGlyph(
                    modifier = Modifier
                        .padding(start = if (isRtl) 0.dp else 16.dp, end = if (isRtl) 16.dp else 0.dp)
                        .size(24.dp),
                    color = scheme.labelPrimary,
                )
            }

            // 项数不设上限：超出可用高度时整列可上下滚动，顶部展开按钮始终固定在栏顶，
            // 滚动区域被夹在状态栏 / 导航栏 inset 之内，不会跑到系统图标上面。
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(railScrollState),
            ) {
                for (index in items.indices) {
                    val item = items[index]
                    val isSelected = index == selectedIndex
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                            .height(itemHeight)
                            .clip(shape)
                            .background(
                                if (isSelected) LocalGlassTokens.current.surfaceColor else Color.Transparent,
                                shape,
                            )
                            .semantics(mergeDescendants = true) {
                                this.selected = isSelected
                                this.role = Role.Tab
                            }
                            .clickable {
                                performHaptic()
                                onSelected(index)
                            },
                    ) {
                        RailItemContent(
                            icon = if (isSelected) item.selectedIcon ?: item.icon else item.icon,
                            label = item.label,
                            progress = progress,
                            iconStartPx = iconStartPx,
                            labelStartPx = labelStartPx,
                            tint = if (isSelected) scheme.labelPrimary else glassContentSecondary(),
                            badge = item.badge,
                            contentDescription = item.contentDescription,
                            showLabel = showLabels,
                            isRtl = isRtl,
                        )
                    }
                }
            }
        }
        if (!isRtl && showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(tokens.dividerColor),
            )
        }
    }
}

/** 一个导航项的内部布局：图标与文字的坐标随 [progress] 在「上下」和「左右」之间线性插值。 */
@Composable
private fun RailItemContent(
    icon: ImageVector,
    label: String,
    progress: Float,
    iconStartPx: Float,
    labelStartPx: Float,
    tint: Color,
    badge: LiquidBadge?,
    contentDescription: String?,
    showLabel: Boolean = true,
    isRtl: Boolean = false,
) {
    Layout(
        content = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = icon,
                contentDescription = contentDescription ?: label,
                tint = tint,
            )
            // 大字号下不画文字，只留图标；此时图标垂直居中，徽标也不再去贴“文字末尾”
            if (showLabel) {
                Text(
                    text = label,
                    color = tint,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badge != null) {
                LiquidBadgeView(badge = badge)
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { measurables, constraints ->
        val iconPlaceable = measurables[0].measure(Constraints())
        var next = 1
        val textPlaceable = if (showLabel) measurables[next++].measure(Constraints()) else null
        val badgePlaceable = measurables.getOrNull(next)?.measure(Constraints())
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val iconX = lerp((width - iconPlaceable.width) / 2f, iconStartPx, progress)
        val iconY = if (showLabel) {
            lerp(
                (height - iconPlaceable.height) / 2f - 8.dp.toPx(),
                (height - iconPlaceable.height) / 2f,
                progress,
            )
        } else {
            (height - iconPlaceable.height) / 2f
        }
        val textX = textPlaceable?.let { lerp((width - it.width) / 2f, labelStartPx, progress) } ?: 0f
        val textY = textPlaceable?.let {
            lerp(
                (height - it.height) / 2f + 12.dp.toPx(),
                (height - it.height) / 2f,
                progress,
            )
        } ?: 0f
        // RTL：LTR 里算出来的 x 是“距左边”，镜像成“距右边”
        fun mirror(x: Float, w: Int): Float = if (isRtl) width - x - w else x
        layout(constraints.maxWidth, constraints.maxHeight) {
            iconPlaceable.place(
                mirror(iconX, iconPlaceable.width).roundToInt(),
                iconY.roundToInt(),
            )
            if (textPlaceable != null) {
                textPlaceable.place(
                    mirror(textX, textPlaceable.width).roundToInt(),
                    textY.roundToInt(),
                )
            }
            if (badgePlaceable != null) {
                // 贴着图标右上角、略微上移；展开后跟到文字末尾。右边界夹在栏内，不越过下一项。
                val badgeX = if (textPlaceable != null) {
                    lerp(
                        iconX + iconPlaceable.width - badgePlaceable.width * 0.1f,
                        textX + textPlaceable.width + 6.dp.toPx(),
                        progress,
                    )
                } else {
                    iconX + iconPlaceable.width - badgePlaceable.width * 0.1f
                }.coerceIn(0f, (width - badgePlaceable.width).coerceAtLeast(0f))
                val badgeY = lerp(
                    iconY - badgePlaceable.height * 0.55f,
                    (height - badgePlaceable.height) / 2f,
                    progress,
                )
                badgePlaceable.place(
                    mirror(badgeX, badgePlaceable.width).roundToInt(),
                    badgeY.roundToInt(),
                )
            }
        }
    }
}

/** 侧栏顶部的「面板」图标：圆角方框 + 一条竖线，与参考设计一致，不额外依赖图标包。 */
@Composable
private fun PanelToggleGlyph(modifier: Modifier = Modifier, color: Color) {
    androidx.compose.foundation.Canvas(
        modifier.semantics { role = Role.Button },
    ) {
        // 外框对齐 Material 24dp 图标的实际绘制范围（原先内缩 16% 只剩 16dp 视觉，比导航图标小一圈）
        val inset = size.minDimension * 0.06f
        val strokeWidth = size.minDimension * 0.105f
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2, size.height - inset * 2),
            cornerRadius = CornerRadius(size.minDimension * 0.2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.42f, inset + strokeWidth * 0.5f),
            end = Offset(size.width * 0.42f, size.height - inset - strokeWidth * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

/** 侧栏的一个导航项。 */
@Immutable
data class LiquidNavItem(
    val icon: ImageVector,
    /** 选中时换用的 filled 版图标；不传就一直用 [icon]。 */
    val selectedIcon: ImageVector? = null,
    val label: String,
    val badge: LiquidBadge? = null,
    val contentDescription: String? = null,
)
