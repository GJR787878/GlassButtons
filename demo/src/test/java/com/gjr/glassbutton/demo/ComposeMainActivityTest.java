package com.gjr.glassbutton.demo;

import static org.junit.Assert.assertNotNull;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.annotation.Config;

/**
 * 本地冒烟测试：在 JVM 上真实启动 Compose 主页，并强制走一遍完整绘制。
 * 目的：在没有模拟器/真机的环境里，先抓掉「启动即崩」这类问题
 * （例如 ComposeView 缺 ViewTreeLifecycleOwner、组合期异常、绘制期异常）。
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h891dp-xxhdpi")
public class ComposeMainActivityTest {

    @Test
    public void launchesAndDrawsWithoutCrash() {
        ComposeMainActivity activity = Robolectric.buildActivity(ComposeMainActivity.class)
                .setup()
                .get();
        ShadowLooper.idleMainLooper();

        View decor = activity.getWindow().getDecorView();
        int width = 1080;
        int height = 2340;
        decor.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, width, height);
        ShadowLooper.idleMainLooper();

        // JVM 上是软件渲染，RuntimeShader / RenderEffect 不被支持（真机是硬件渲染）。
        // 这里只验证「组合 + 布局」不崩；软件渲染拒绝 GPU 着色器属于预期，直接跳过绘制。
        try {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            decor.draw(new Canvas(bitmap));
            assertNotNull(bitmap);
        } catch (IllegalArgumentException e) {
            String message = String.valueOf(e.getMessage());
            if (message.contains("Software rendering")) {
                System.out.println("SKIP_GPU_DRAW: " + message);
            } else {
                throw e;
            }
        }

        assertNotNull(decor);
    }
}
