package com.gjr.glassbutton.demo;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.gjr.glassbutton.GlassCapsuleButton;
import com.gjr.glassbutton.GlassLiquidNavBar;

/**
 * 液态玻璃导航演示（导航一 · 选项十一）。
 *
 * 展示 GlassLiquidNavBar 与 GlassNavBar 的差异：
 *   - 选中胶囊是独立浮层，切换时弹性滑动；可在导航栏上拖动胶囊跨项跳转；
 *   - 双层玻璃（底板 + 指示器）+ 顶部高光 / 底部内阴影 / 渐变描边；
 *   - 平板上自动改为左侧竖排胶囊，胶囊纵向滑动。
 * 内容区用密集文字做背景，方便观察玻璃的通透感。
 */
public class LiquidNavActivity extends Activity {

    private static final int TAB_COUNT = 4;

    private boolean tablet;
    private GlassLiquidNavBar nav;
    private final ScrollView[] tabs = new ScrollView[TAB_COUNT];
    private TextView status;
    private float translucency = 1f;
    private float cornerRadiusDp = 28f;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int MATCH() { return ViewGroup.LayoutParams.MATCH_PARENT; }
    private int WRAP() { return ViewGroup.LayoutParams.WRAP_CONTENT; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tablet = getResources().getConfiguration().smallestScreenWidthDp >= 600;

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);

        for (int i = 0; i < TAB_COUNT; i++) {
            tabs[i] = makeTab(i);
            root.addView(tabs[i], new FrameLayout.LayoutParams(MATCH(), MATCH()));
            tabs[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
        }

        nav = new GlassLiquidNavBar(this);
        nav.addItem(getResources().getDrawable(android.R.drawable.ic_menu_view), L.t(this, "liquid_nav1"));
        nav.addItem(getResources().getDrawable(android.R.drawable.ic_menu_manage), L.t(this, "liquid_nav2"));
        nav.addItem(getResources().getDrawable(android.R.drawable.ic_menu_agenda), L.t(this, "liquid_nav3"));
        nav.addItem(getResources().getDrawable(android.R.drawable.ic_menu_sort_by_size), L.t(this, "liquid_nav4"));
        if (tablet) {
            nav.setOrientation(LinearLayout.VERTICAL);
            nav.setSideWidthDp(76f);
        }
        nav.setCornerRadius(cornerRadiusDp);
        nav.setOnItemSelectedListener(this::selectTab);
        root.addView(nav, navParams());

        setContentView(root);
        nav.setSelectedImmediate(0);
    }

    private FrameLayout.LayoutParams navParams() {
        FrameLayout.LayoutParams p;
        if (tablet) {
            int h = getResources().getDisplayMetrics().heightPixels / 2;
            p = new FrameLayout.LayoutParams(WRAP(), h);
            p.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
            p.leftMargin = dp(20);
        } else {
            p = new FrameLayout.LayoutParams(MATCH(), WRAP());
            p.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            p.leftMargin = dp(20);
            p.rightMargin = dp(20);
            p.bottomMargin = dp(24);
        }
        return p;
    }

    private void selectTab(int index) {
        for (int i = 0; i < TAB_COUNT; i++) {
            tabs[i].setVisibility(i == index ? View.VISIBLE : View.GONE);
        }
        if (status != null) {
            status.setText(L.t(this, "liquid_status") + (index + 1));
        }
    }

    private ScrollView makeTab(int index) {
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        int left = tablet ? dp(104) : dp(24);
        inner.setPadding(left, dp(48), dp(24), tablet ? dp(48) : dp(150));

        TextView title = new TextView(this);
        title.setText(L.t(this, "liquid_title"));
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(22);
        inner.addView(title);

        TextView sub = new TextView(this);
        sub.setText(L.t(this, "liquid_sub"));
        sub.setTextColor(0xFFCCCCCC);
        sub.setTextSize(13);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(MATCH(), WRAP());
        slp.setMargins(0, dp(8), 0, dp(20));
        inner.addView(sub, slp);

        if (index == 0) {
            status = new TextView(this);
            status.setTextColor(0xFF0A84FF);
            status.setTextSize(14);
            status.setText(L.t(this, "liquid_status") + 1);
            inner.addView(status, new LinearLayout.LayoutParams(MATCH(), WRAP()));

            inner.addView(button(L.t(this, "liquid_toggle_glass"), v -> {
                translucency = translucency > 0.5f ? 0.1f : 1f;
                nav.setTranslucency(translucency);
            }));
            inner.addView(button(L.t(this, "liquid_toggle_drag"), v ->
                    nav.setDragEnabled(!nav.isDragEnabled())));
            inner.addView(button(L.t(this, "liquid_toggle_radius"), v -> {
                cornerRadiusDp = cornerRadiusDp > 30f ? 24f : 38f;
                nav.setCornerRadius(cornerRadiusDp);
            }));
        }

        // 密集文字背景：用于观察玻璃底板的通透与穿透
        TextView body = new TextView(this);
        body.setText(denseText());
        body.setTextColor(0xFF8A8A8E);
        body.setTextSize(13);
        body.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(MATCH(), WRAP());
        blp.setMargins(0, dp(12), 0, 0);
        inner.addView(body, blp);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFF000000);
        sv.addView(inner, new ScrollView.LayoutParams(MATCH(), WRAP()));
        return sv;
    }

    private View button(String text, View.OnClickListener listener) {
        GlassCapsuleButton btn = new GlassCapsuleButton(this);
        btn.setText(text);
        btn.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH(), WRAP());
        lp.setMargins(0, dp(8), 0, dp(8));
        btn.setLayoutParams(lp);
        return btn;
    }

    private String denseText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 24; i++) {
            sb.append(L.t(this, "liquid_body")).append(' ');
        }
        return sb.toString();
    }
}
