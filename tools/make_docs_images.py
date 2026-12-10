"""生成 README 配图（示意图，非真机截图）。"""
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, Rectangle
from matplotlib import font_manager

FONT = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
font_manager.fontManager.addfont(FONT)
plt.rcParams["font.family"] = "Noto Sans CJK SC"
plt.rcParams["axes.unicode_minus"] = False

BG = "#0d0d0f"
PANEL = "#1c1c1e"
GLASS = "#767676"
GLASS_SEL = "#8f8f8f"
ACCENT = "#0a84ff"
TEXT = "#f2f2f7"
SUBTLE = "#8e8e93"

import os
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "docs", "images")
os.makedirs(OUT, exist_ok=True)


def phone(ax, x, y, w, h, radius=0.45, color=PANEL, lw=1.6, ec="#3a3a3c"):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle=f"round,pad=0,rounding_size={radius}",
                                facecolor=color, edgecolor=ec, linewidth=lw, zorder=1))


def bottom_bar(ax, cx, y, tabs, width, height=0.62):
    """画底部胶囊导航栏：底板 + 选中胶囊 + 文字。"""
    x = cx - width / 2
    ax.add_patch(FancyBboxPatch((x, y), width, height,
                                boxstyle=f"round,pad=0,rounding_size={height/2}",
                                facecolor=GLASS, edgecolor="#a0a0a0", linewidth=1.2, zorder=3))
    pad = 0.08
    tab_w = (width - pad * 2) / tabs
    sel = min(1, tabs - 1)
    ax.add_patch(FancyBboxPatch((x + pad + tab_w * sel, y + pad), tab_w, height - pad * 2,
                                boxstyle=f"round,pad=0,rounding_size={(height-pad*2)/2}",
                                facecolor=GLASS_SEL, edgecolor="none", zorder=4))
    for i in range(tabs):
        tx = x + pad + tab_w * (i + 0.5)
        color = ACCENT if i == sel else "#111111"
        ax.plot([tx], [y + height * 0.62], marker="o", markersize=6, color=color, zorder=5)
        ax.text(tx, y + height * 0.26, f"Tab {i+1}", ha="center", va="center",
                fontsize=7, color=color, zorder=5)


def rail(ax, x, y, h, expanded, width=None, item_h=0.52):
    w = width if width else (1.05 if not expanded else 2.2)
    ax.add_patch(Rectangle((x, y), w, h, facecolor=BG, edgecolor="none", zorder=1))
    ax.plot([x + w, x + w], [y, y + h], color="#3a3a3c", linewidth=0.9, zorder=2)
    # 顶部面板按钮
    ax.add_patch(FancyBboxPatch((x + 0.16, y + h - 0.55), 0.3, 0.26,
                                boxstyle="round,pad=0,rounding_size=0.05",
                                facecolor="none", edgecolor=TEXT, linewidth=1.1, zorder=3))
    ax.plot([x + 0.28, x + 0.28], [y + h - 0.53, y + h - 0.31], color=TEXT, linewidth=1.1, zorder=3)

    items = 4
    top = y + h - 0.85
    for i in range(items):
        iy = top - i * (item_h + 0.12)
        selected = i == 2
        pill_w = w - 0.16
        if selected:
            ax.add_patch(FancyBboxPatch((x + 0.08, iy - 0.06), pill_w, item_h,
                                        boxstyle="round,pad=0,rounding_size=0.16",
                                        facecolor=PANEL, edgecolor="none", zorder=2))
        color = TEXT if selected else SUBTLE
        if expanded:
            ax.plot([x + 0.36], [iy + item_h / 2], marker="o", markersize=6, color=color, zorder=3)
            ax.text(x + 0.62, iy + item_h / 2, f"Tab {i+1}", ha="left", va="center",
                    fontsize=8, color=color, zorder=3)
        else:
            cx = x + w / 2
            ax.plot([cx], [iy + item_h * 0.62], marker="o", markersize=6, color=color, zorder=3)
            ax.text(cx, iy + item_h * 0.24, f"T{i+1}", ha="center", va="center",
                    fontsize=6.5, color=color, zorder=3)


def save(fig, name):
    fig.savefig(os.path.join(OUT, name), dpi=180, facecolor=BG, bbox_inches="tight", pad_inches=0.25)
    plt.close(fig)
    print("saved", name)


# 1) 自适应导航：手机 / 折叠屏展开 / 平板
fig, ax = plt.subplots(figsize=(12.4, 5.2))
ax.set_xlim(0, 13.4)
ax.set_ylim(0, 5.6)
ax.axis("off")
ax.set_facecolor(BG)
fig.patch.set_facecolor(BG)

titles = ["手机（< 600dp）", "折叠屏展开（FoldingFeature FLAT）", "平板（sw >= 600dp）"]
# 手机
phone(ax, 0.35, 0.55, 2.3, 4.3)
bottom_bar(ax, 0.35 + 1.15, 0.8, 4, 2.0)
ax.text(0.35 + 1.15, 5.1, titles[0], ha="center", fontsize=10, color=TEXT)

# 折叠屏
phone(ax, 4.1, 0.55, 3.9, 4.3)
rail(ax, 4.1, 0.55, 4.3, expanded=False)
ax.text(4.1 + 1.25, 5.1, titles[1], ha="center", fontsize=10, color=TEXT)
ax.text(4.1 + 2.75, 2.6, "左侧可展开\nNavigationRail", ha="center", va="center",
        fontsize=9, color=SUBTLE)

# 平板
phone(ax, 8.7, 0.55, 4.4, 4.3)
rail(ax, 8.7, 0.55, 4.3, expanded=True)
ax.text(8.7 + 1.35, 5.1, titles[2], ha="center", fontsize=10, color=TEXT)

ax.text(6.7, 0.12, "同一份 tab 列表：宽屏自动换成侧边栏，窄屏是液态玻璃底部导航栏",
        ha="center", fontsize=10, color=SUBTLE)
save(fig, "adaptive-navigation.png")

# 2) 底栏几何
fig, ax = plt.subplots(figsize=(11, 5.6))
ax.set_xlim(0, 11)
ax.set_ylim(0, 5.6)
ax.axis("off")
fig.patch.set_facecolor(BG)

for idx, tabs in enumerate([3, 4, 5]):
    y = 3.7 - idx * 1.15
    bottom_bar(ax, 4.0, y, tabs, 6.6, height=0.58)
    ax.text(0.15, y + 0.29, f"{tabs} 项", ha="left", va="center", fontsize=11, color=TEXT)
    ax.annotate("", xy=(4.0 - 3.3, y - 0.18), xytext=(4.0 + 3.3, y - 0.18),
                arrowprops=dict(arrowstyle="<->", color=SUBTLE, linewidth=0.8))
    ax.text(4.0, y - 0.42, "底板宽 = 屏宽 - 20dp", ha="center", fontsize=8, color=SUBTLE)

ax.text(8.3, 3.99, "tabWidth =\n(底板宽 - 8dp)\n/ tabsCount", fontsize=10, color=ACCENT, va="top")
ax.text(8.3, 2.6, "选中胶囊宽 = tabWidth\n拖动范围 0 .. tabsCount-1\n松手按 round() 吸附",
        fontsize=9, color=TEXT, va="top")
ax.text(8.3, 1.35, "任意 3 / 4 / 5 / N 项\n只需 tabsCount 与 item 数一致",
        fontsize=9, color=SUBTLE, va="top")
save(fig, "bottom-bar-metrics.png")

# 3) 侧栏展开
fig, ax = plt.subplots(figsize=(9.6, 5.0))
ax.set_xlim(0, 9.6)
ax.set_ylim(0, 5.0)
ax.axis("off")
fig.patch.set_facecolor(BG)

ax.add_patch(FancyBboxPatch((0.4, 0.6), 3.2, 3.6, boxstyle="round,pad=0,rounding_size=0.3",
                            facecolor=PANEL, edgecolor="#3a3a3c", linewidth=1.2))
rail(ax, 0.4, 0.6, 3.6, expanded=False, width=0.95, item_h=0.5)
ax.text(2.0, 4.55, "收起：图标在上、文字在下", ha="center", fontsize=10, color=TEXT)

ax.add_patch(FancyBboxPatch((5.6, 0.6), 3.6, 3.6, boxstyle="round,pad=0,rounding_size=0.3",
                            facecolor=PANEL, edgecolor="#3a3a3c", linewidth=1.2))
rail(ax, 5.6, 0.6, 3.6, expanded=True, width=2.1, item_h=0.5)
ax.text(7.4, 4.55, "展开：图标在左、文字在右", ha="center", fontsize=10, color=TEXT)

ax.annotate("", xy=(5.35, 2.4), xytext=(4.0, 2.4),
            arrowprops=dict(arrowstyle="->", color=ACCENT, linewidth=1.6))
ax.text(4.68, 2.6, "点顶部按钮\nLinearEasing 280ms", ha="center", fontsize=9, color=ACCENT)
ax.text(4.8, 0.15, "栏宽 78dp → 178dp；图标与文字坐标线性插值（文字平移，不淡入淡出）",
        ha="center", fontsize=9.5, color=SUBTLE)
save(fig, "rail-expand.png")

# 4) 模块结构
fig, ax = plt.subplots(figsize=(10, 4.6))
ax.set_xlim(0, 10)
ax.set_ylim(0, 4.6)
ax.axis("off")
fig.patch.set_facecolor(BG)


def box(x, y, w, h, title, sub, color):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0,rounding_size=0.16",
                                facecolor=PANEL, edgecolor=color, linewidth=1.6))
    ax.text(x + w / 2, y + h * 0.62, title, ha="center", fontsize=11, color=TEXT)
    ax.text(x + w / 2, y + h * 0.28, sub, ha="center", fontsize=8.5, color=SUBTLE)


box(0.5, 2.9, 2.6, 1.15, ":glassbutton", "纯 Java 组件\n无 androidx 依赖", "#5ac8fa")
box(3.7, 2.9, 2.9, 1.15, ":liquid-compose", "FloatingBottomBar\nLiquidNavigationRail", ACCENT)
box(7.1, 2.9, 2.4, 1.15, "COUI 2.1.0", "blur / ui\n(Maven Central)", "#bf5af2")
box(3.7, 1.1, 2.9, 1.05, ":demo", "Compose 演示 App", "#30d158")

ax.annotate("", xy=(3.7, 3.35), xytext=(3.1, 3.35),
            arrowprops=dict(arrowstyle="->", color=SUBTLE, linewidth=1.2))
ax.annotate("", xy=(7.1, 3.35), xytext=(6.6, 3.35),
            arrowprops=dict(arrowstyle="->", color=SUBTLE, linewidth=1.2))
ax.annotate("", xy=(5.15, 2.15), xytext=(5.15, 2.9),
            arrowprops=dict(arrowstyle="->", color=SUBTLE, linewidth=1.2))
ax.text(5.35, 2.5, "api 依赖", fontsize=8, color=SUBTLE)
save(fig, "modules.png")
