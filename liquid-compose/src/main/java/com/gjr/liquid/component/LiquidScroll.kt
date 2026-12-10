package com.gjr.liquid.component

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.withFrameNanos
import kotlin.math.roundToInt

/**
 * 逐帧平滑滚动到 [target]，替代 `ScrollState.animateScrollTo`。
 *
 * 不用系统的 `animateScrollTo`：它是返回 `Unit` 的 suspend 函数，但函数体末尾是返回
 * 动画结果的 `animate(...)`。release 下 R8 把它内联进调用方后，`Unit` 转换被优化掉，
 * 协程恢复时会把 `Float` 当 `Unit` 塞回去，抛
 * `ClassCastException: java.lang.Float cannot be cast to kotlin.Unit`（本项目已实测复现）。
 *
 * 这里自己按帧写 `ScrollState.value`，全程只经过返回 `Unit` 的 `scrollTo`，不会踩到该内联问题。
 */
suspend fun ScrollState.smoothScrollTo(target: Int, durationMillis: Long = 240L) {
    val start = value
    if (start == target) return
    val durationNanos = (durationMillis * 1_000_000L).coerceAtLeast(1L)
    val startNanos = withFrameNanos { it }
    while (true) {
        // 取帧时间在挂起函数里做，scrollTo 也必须在协程体内调用，所以分开写
        val now = withFrameNanos { it }
        val linear = ((now - startNanos).toFloat() / durationNanos).coerceIn(0f, 1f)
        // ease-out quad：起步快、收尾稳，和原 spring 的观感接近
        val eased = 1f - (1f - linear) * (1f - linear)
        scrollTo(start + ((target - start) * eased).roundToInt())
        if (linear >= 1f) break
    }
    // 浮点取整可能差 1px，最后再对齐一次目标
    scrollTo(target)
    Unit
}
