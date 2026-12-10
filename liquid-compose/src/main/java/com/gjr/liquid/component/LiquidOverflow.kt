package com.gjr.liquid.component

import androidx.compose.runtime.Immutable

/**
 * 底栏 / 侧栏的“槽位”模型。
 *
 * 底栏能放下的项数有限，多出来的项不该消失，而要收进一个固定的“更多”槽里。
 * 本文件把这段映射逻辑收进库里，App 侧只需要给出「完整项列表 + 最多放几个」，
 * 就能拿到：底栏要画哪些槽、某个真实项落在哪个槽、被折叠的项是哪些。
 *
 * 与之配套的约定（很重要，改实现前先读）：
 * 1. [LiquidNavSlot.index] 是**原始列表下标**，“更多”槽固定为 [LiquidNavLayout.MORE_INDEX]。
 * 2. [LiquidNavSlot.isMore] 为 true 的槽不能当普通 tab 选中，点它应该弹出折叠项列表。
 * 3. 当前选中的是折叠项时，[LiquidNavLayout.slotIndexFor] 会把它映射到“更多”槽，
 *    这样指示器仍停在“更多”上，不会悬空。
 */
@Immutable
data class LiquidNavSlot(
    /** 槽里要画的导航项（图标 / 文案 / 徽标）。 */
    val item: LiquidNavItem,
    /** 原始列表下标；“更多”槽为 [LiquidNavLayout.MORE_INDEX]。 */
    val index: Int,
    /** 是否是“更多”槽。 */
    val isMore: Boolean = false,
)

/**
 * 一次布局计算的结果。用 [liquidNavLayout] 构造，不要自己 new。
 *
 * @property slots 底栏实际要渲染的槽，顺序即显示顺序
 * @property maxVisible 计算时用的最大可见槽数（含“更多”槽）
 * @property overflow 是否发生了折叠
 * @property hidden 被折叠进“更多”的项（空表示没折叠）
 */
@Immutable
class LiquidNavLayout(
    val slots: List<LiquidNavSlot>,
    val maxVisible: Int,
    val overflow: Boolean,
    val hidden: List<LiquidNavSlot>,
) {
    /** 没有发生折叠时直接返回原下标，折叠时把深层项指到“更多”槽。 */
    fun slotIndexFor(realIndex: Int): Int {
        if (!overflow) return realIndex
        val direct = slots.indexOfFirst { !it.isMore && it.index == realIndex }
        return if (direct >= 0) direct else moreSlotIndex
    }

    /** “更多”槽的位置；没折叠时为 -1。 */
    val moreSlotIndex: Int
        get() = slots.indexOfFirst { it.isMore }
}

/**
 * 计算底栏槽位。
 *
 * 规则：`items.size <= maxVisible` 时全部直出；否则前 `maxVisible - 1` 项直出，
 * 末尾补一个“更多”槽。`maxVisible` 至少为 2（1 项 + 更多），否则按 2 处理。
 *
 * @param items 完整导航项列表，顺序即显示顺序，数量不限
 * @param maxVisible 底栏最多显示几个槽（含“更多”槽），通常传 5
 * @param moreItem “更多”槽用的导航项（图标建议 `Icons.Filled.MoreVert`，文案传“更多”）
 */
fun liquidNavLayout(
    items: List<LiquidNavItem>,
    maxVisible: Int,
    moreItem: LiquidNavItem,
): LiquidNavLayout {
    val limit = maxVisible.coerceAtLeast(2)
    if (items.size <= limit) {
        return LiquidNavLayout(
            slots = items.mapIndexed { index, item -> LiquidNavSlot(item, index) },
            maxVisible = limit,
            overflow = false,
            hidden = emptyList(),
        )
    }
    val visible = items.take(limit - 1)
        .mapIndexed { index, item -> LiquidNavSlot(item, index) }
    val more = LiquidNavSlot(moreItem, MORE_INDEX, isMore = true)
    val hidden = items.drop(limit - 1)
        .mapIndexed { offset, item -> LiquidNavSlot(item, limit - 1 + offset) }
    return LiquidNavLayout(
        slots = visible + more,
        maxVisible = limit,
        overflow = true,
        hidden = hidden,
    )
}

/** “更多”槽在 [LiquidNavSlot.index] 里的占位值。 */
const val MORE_INDEX: Int = -1
