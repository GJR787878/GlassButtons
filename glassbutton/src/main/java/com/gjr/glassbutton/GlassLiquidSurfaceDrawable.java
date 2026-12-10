package com.gjr.glassbutton;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * 液态玻璃底板 Drawable（GlassLiquidNavBar 专用）。
 *
 * 与 {@link GlassButtonDrawable} 同源的「多层叠加」思路，但按液态玻璃的视觉特征重排：
 *   1. 双色渐变玻璃底（上实下透；竖排侧栏改为左实右透）
 *   2. 顶部高光弧（玻璃顶面受光）
 *   3. 底部内阴影（玻璃厚度）
 *   4. 渐变描边环（上亮下暗，模拟边缘折射）
 *   5. 顶部细亮线 + 两端镜面收口（胶囊边缘的透镜感）
 *
 * 选中指示器复用同一个类（{@link #STYLE_INDICATOR}）：底色更亮、描边更亮、高光更强，
 * 叠在玻璃底板上形成「玻璃上再浮一层玻璃」的层次。
 *
 * 纯 Canvas 绘制，不使用 RenderEffect / setBackgroundBlurRadius / 截屏采样，
 * 因此不会出现闪退，也不需要任何第三方依赖。
 */
public class GlassLiquidSurfaceDrawable extends Drawable {

    /** 导航栏底板 */
    public static final int STYLE_SURFACE = 0;
    /** 选中指示器 */
    public static final int STYLE_INDICATOR = 1;

    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mTintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mGlintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mCapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path mPath = new Path();
    private final RectF mRect = new RectF();

    private float mRadiusPx;
    private int mStyle = STYLE_SURFACE;
    private boolean mVertical = false;
    /** 1 = 通透玻璃（默认），0 = 接近不透明的实心底板。 */
    private float mTranslucency = 1f;
    private int mColorOuter = 0xF06A6A72;
    private int mColorInner = 0x882C2C2E;
    private int mAccent = 0xFF0A84FF;

    public GlassLiquidSurfaceDrawable(float radiusPx) {
        this(radiusPx, STYLE_SURFACE);
    }

    public GlassLiquidSurfaceDrawable(float radiusPx, int style) {
        mRadiusPx = radiusPx;
        mStyle = style;
        mRingPaint.setStyle(Paint.Style.STROKE);
        mEdgePaint.setStyle(Paint.Style.STROKE);
    }

    // ==================== 配置 ====================

    /** 圆角半径（px）。 */
    public void setRadiusPx(float radiusPx) {
        if (mRadiusPx != radiusPx) {
            mRadiusPx = radiusPx;
            invalidateSelf();
        }
    }

    public float getRadiusPx() {
        return mRadiusPx;
    }

    /** 竖排侧栏：渐变方向由「上→下」改为「左→右」。 */
    public void setVertical(boolean vertical) {
        if (mVertical != vertical) {
            mVertical = vertical;
            invalidateSelf();
        }
    }

    /** 通透度：1 = 玻璃（默认），0 = 实心；用于「液态玻璃」开关关闭时退回普通磨砂。 */
    public void setTranslucency(float translucency) {
        float t = Math.max(0f, Math.min(1f, translucency));
        if (mTranslucency != t) {
            mTranslucency = t;
            invalidateSelf();
        }
    }

    public float getTranslucency() {
        return mTranslucency;
    }

    /** 底板渐变双色（靠屏幕外缘色、靠内容侧色），默认沿用 GlassNavBar 的磨砂参数。 */
    public void setGradientColors(int outer, int inner) {
        mColorOuter = outer;
        mColorInner = inner;
        invalidateSelf();
    }

    /** 选中态强调色，仅指示器使用（轻微着色，保持玻璃中性的通透感）。 */
    public void setAccentColor(int accent) {
        mAccent = accent;
        invalidateSelf();
    }

    public void setIndicatorStyle(boolean indicator) {
        mStyle = indicator ? STYLE_INDICATOR : STYLE_SURFACE;
        invalidateSelf();
    }

    // ==================== 绘制 ====================

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        mRect.set(bounds);

        mPath.reset();
        float r = Math.min(mRadiusPx, Math.min(mRect.width(), mRect.height()) / 2f);
        mPath.addRoundRect(mRect, r, r, Path.Direction.CW);

        int save = canvas.save();
        canvas.clipPath(mPath);
        drawFill(canvas);
        if (mStyle == STYLE_INDICATOR) {
            drawIndicatorTint(canvas);
        }
        drawTopGlint(canvas);
        drawInnerShadow(canvas);
        drawSideCaps(canvas);
        canvas.restoreToCount(save);

        drawRing(canvas, r);
    }

    /** 1. 双色渐变玻璃底。 */
    private void drawFill(Canvas canvas) {
        boolean indicator = mStyle == STYLE_INDICATOR;
        // 指示器要「更亮」：用白色高光薄层做底，再叠一层主题色，避免在深色底板上发灰
        int outer = indicator ? 0x1FFFFFFF : stretchAlpha(mColorOuter, mTranslucency, 0.94f);
        int inner = indicator ? 0x0AFFFFFF : stretchAlpha(mColorInner, mTranslucency, 0.78f);
        mFillPaint.setShader(gradient(outer, inner));
        canvas.drawRect(mRect, mFillPaint);
    }

    /** 2. 指示器的强调色薄层：让滑动的胶囊带上一点主题色，而不是纯白玻璃。 */
    private void drawIndicatorTint(Canvas canvas) {
        mTintPaint.setShader(new LinearGradient(
                0, mRect.top, 0, mRect.bottom,
                withAlpha(mAccent, 0.20f), withAlpha(mAccent, 0.06f),
                Shader.TileMode.CLAMP));
        canvas.drawRect(mRect, mTintPaint);
    }

    /** 3. 顶部高光弧。 */
    private void drawTopGlint(Canvas canvas) {
        float height = mRect.height() * (mStyle == STYLE_INDICATOR ? 0.62f : 0.55f);
        int top = mStyle == STYLE_INDICATOR ? 0x66FFFFFF : 0x59FFFFFF;
        mGlintPaint.setShader(new LinearGradient(
                0, mRect.top, 0, mRect.top + height,
                top, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawRect(mRect.left, mRect.top, mRect.right, mRect.top + height, mGlintPaint);
    }

    /** 4. 底部内阴影：玻璃厚度感。 */
    private void drawInnerShadow(Canvas canvas) {
        float height = mRect.height() * 0.5f;
        mShadowPaint.setShader(new LinearGradient(
                0, mRect.bottom - height, 0, mRect.bottom,
                0x00000000, mStyle == STYLE_INDICATOR ? 0x33000000 : 0x3D000000,
                Shader.TileMode.CLAMP));
        canvas.drawRect(mRect.left, mRect.bottom - height, mRect.right, mRect.bottom, mShadowPaint);
    }

    /** 5. 两端镜面收口：胶囊左右（竖排时上下）边缘的透镜暗角。 */
    private void drawSideCaps(Canvas canvas) {
        float cap = Math.min(mRect.width(), mRect.height()) * 0.55f;
        if (mVertical) {
            // 竖排胶囊：收口在上下两端
            mCapPaint.setShader(new LinearGradient(
                    0, mRect.top, 0, mRect.top + cap,
                    0x1F000000, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(mRect.left, mRect.top, mRect.right, mRect.top + cap, mCapPaint);
            mCapPaint.setShader(new LinearGradient(
                    0, mRect.bottom, 0, mRect.bottom - cap,
                    0x1F000000, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(mRect.left, mRect.bottom - cap, mRect.right, mRect.bottom, mCapPaint);
            return;
        }
        mCapPaint.setShader(new LinearGradient(
                mRect.left, 0, mRect.left + cap, 0,
                0x1F000000, 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(mRect.left, mRect.top, mRect.left + cap, mRect.bottom, mCapPaint);
        mCapPaint.setShader(new LinearGradient(
                mRect.right, 0, mRect.right - cap, 0,
                0x1F000000, 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(mRect.right - cap, mRect.top, mRect.right, mRect.bottom, mCapPaint);
    }

    /** 渐变描边环：上亮下暗，模拟边缘折射。 */
    private void drawRing(Canvas canvas, float radius) {
        float stroke = Math.max(1f, mRect.height() * 0.012f);
        if (mStyle == STYLE_INDICATOR) stroke = Math.max(stroke, 1.2f);
        mRingPaint.setStrokeWidth(stroke);
        mRingPaint.setShader(new LinearGradient(
                0, mRect.top, 0, mRect.bottom,
                mStyle == STYLE_INDICATOR ? 0x8AFFFFFF : 0x66FFFFFF,
                mStyle == STYLE_INDICATOR ? 0x26FFFFFF : 0x1AFFFFFF,
                Shader.TileMode.CLAMP));
        canvas.drawPath(mPath, mRingPaint);

        // 顶部细亮线：只占上半圈，强化「液体边缘」的一线反光
        mEdgePaint.setStrokeWidth(Math.max(1f, stroke * 0.8f));
        mEdgePaint.setShader(new LinearGradient(
                mRect.left, 0, mRect.right, 0,
                0x00FFFFFF, 0x99FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawLine(
                mRect.left + radius * 0.6f, mRect.top + stroke * 0.5f,
                (mRect.left + mRect.right) / 2f, mRect.top + stroke * 0.5f,
                mEdgePaint);
    }

    private Shader gradient(int outer, int inner) {
        if (mVertical) {
            return new LinearGradient(mRect.left, 0, mRect.right, 0, outer, inner, Shader.TileMode.CLAMP);
        }
        return new LinearGradient(0, mRect.top, 0, mRect.bottom, outer, inner, Shader.TileMode.CLAMP);
    }

    // ==================== 颜色工具 ====================

    private static int withAlpha(int color, float alpha) {
        int a = Math.round(255 * Math.max(0f, Math.min(1f, alpha)));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    /** 通透度插值：1 → 原色，0 → 更实（alpha 拉到 targetAlpha）。 */
    private static int stretchAlpha(int color, float translucency, float solidAlpha) {
        int a = android.graphics.Color.alpha(color);
        float t = Math.max(0f, Math.min(1f, translucency));
        float alpha = (a / 255f) * (0.55f + 0.45f * t);
        float floor = solidAlpha * (1f - t);
        return withAlpha(color, Math.min(1f, Math.max(alpha, floor)));
    }

    @Override
    public void setAlpha(int alpha) {
        // 深浅由颜色自身 alpha 控制，这里保持兼容实现
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // 不使用外部滤镜
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
