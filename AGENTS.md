# AGENTS.md — 给 AI Agent 的仓库说明

本文件描述这个仓库的结构、构建方式、以及改代码时**必须遵守的约定**。人类读 README，Agent 读这里。

## 1. 这是什么

`GlassButtons` 是一套 Compose 的「液态玻璃」导航组件：
- `:liquid-compose` —— 组件库（底栏 `FloatingBottomBar`、侧栏 `LiquidNavigationRail`、徽标 `LiquidBadge`、溢出布局 `liquidNavLayout`）。
- `:sample` —— 名为 **Glass UI Demo** 的演示 App（包名 `com.gjr.sample`），用来验收组件行为，带一个可拖动的悬浮测试面板。
- `glassbutton` / `demo` —— 历史遗留模块，除非明确要求不要动。

公共 API 与接入方式：
- [`docs/components.md`](docs/components.md) —— 按 UI 类型索引（导航 / 角标 / 溢出 / 按钮状态 / 提示 / token / inset），含最小调用
- [`docs/api.md`](docs/api.md) —— 符号级签名、语义与反例
- [`docs/integration.md`](docs/integration.md) —— 发布坐标、宿主最低要求、消费者冒烟怎么跑
- [`docs/overview.md`](docs/overview.md) / [`overview.en.md`](docs/overview.en.md) —— 项目介绍：定位、上游关系、架构取舍、验证手段、适用边界（中 / 英）
- 8 个 README（`README.md` 英文默认 + zh-CN / ru / fr / de / es / pt / hi）—— 对外统一入口，改特性或模块时必须同步这 8 个文件
- `sample/.../ApiSmokeTest.kt` —— 编译期接口自检，每个公开组件都用最少参数调一遍
- `python3 tools/api_surface.py` —— 打印当前公开 API 面（47 个顶层符号，含 `suspend` 扩展函数）

## 2. 构建

```bash
export JAVA_HOME=/path/to/jdk17 ANDROID_HOME=/path/to/android-sdk
./gradlew :sample:assembleRelease --no-daemon
# 产物：sample/build/outputs/apk/release/sample-release-unsigned.apk
# 签名：apksigner sign --ks <keystore> --ks-pass pass:<p> --key-pass pass:<p> --out out.apk <unsigned>
```

- 构建约 3 分钟，必须放后台跑，前台 shell 退出会杀掉子进程。
- 签名后统一命名 `GlassUI-Demo-1.0.0.apk`；`versionCode` 保持 1（用户明确要求，覆盖安装会被系统当作重装）。
- `local.properties` 需要 `sdk.dir`。

## 3. 目录速查

| 路径 | 内容 |
|---|---|
| `liquid-compose/src/main/java/com/gjr/liquid/component/FloatingBottomBar.kt` | 玻璃底栏、指示器动效、手势（拖拽 + 轻点）、语义 |
| `.../LiquidNavigationRail.kt` | 侧栏、展开/收起插值、栏内滚动、徽标布局 |
| `.../LiquidBadge.kt` | 徽标模型与绘制（含 `99+` 阈值） |
| `.../LiquidOverflow.kt` | 「更多」折叠的槽位模型与映射（**唯一**折叠入口） |
| `.../LiquidWindowSize.kt` | 宽屏判定、底栏项宽计算 |
| `.../animation/DampedDragAnimation.kt` | 指示器拖拽 / 吸附 / 触觉判定的手势核心 |
| `sample/.../MainActivity.kt` | demo 全部页面状态、导航装配、悬浮测试面板 |
| `sample/.../Str.kt` | 八语文案表（含 `navN` 数字模板） |

## 4. 不变量（改之前先读，改之后必须自检）

1. **轻点只有一条路径**：`FloatingBottomBarItem` 没有 `clickable`，轻点由 `DampedDragAnimation.onDragStopped` 统一识别，且**每次松手都回调 `onSelected`**（同值也回调）。不要给 item 叠 `clickable`，不要恢复“只有换项才回调”的写法，否则「更多」在选中态下会点不动、重按回顶失效。
2. **手势与滚动互斥**：`inspectDragGestures` 用 `awaitTouchSlopOrCancellation` 做定向判定，只有横向越阈才抢手势；改回按下即抢会让页面竖向滚动失效。
3. **窗口尺寸不能进 `pointerInput(Unit)` 的闭包**：key 必须带尺寸，否则窗口变宽后拖动被锁在旧边界。
4. **徽标只贴图标**：底栏徽标右 8dp / 上 -8dp，最右槽镜像到左上；侧栏把徽标夹在栏宽内。不要回到“整块内容 TopEnd”。
5. **折叠必须走 `liquidNavLayout`**：`slots` 渲染、`slotIndexFor` 选中、`hidden` 弹层三者同源。手写 `take(n-1)` 会造成选中态悬空。
6. **`tabsCount` 必须等于 content 内 item 数**；库按 `tabsCount` 重建手势层。
7. **触觉由组件内部触发**（`hapticFeedbackEnabled`），调用方不要重复震。
8. **底部留白走 `rememberBottomBarContentPadding()`**：库内底栏自己 `windowInsetsPadding`，页面再写死 padding 会双重留白或被手势条压住。
9. **尺寸 / 动效 / 透明度只从 `LocalGlassTokens` 取**：组件里不要再写死 64dp / 280ms / 0.4f，否则换主题就漏改。
10. **宽屏判定带二次条件**（`LiquidWideScreenMinHeight` / `LiquidWideScreenMaxAspectRatio`）：只按宽度会把横屏手机判成平板。
11. **公开参数里的数据类必须标 `@Immutable`**（`LiquidNavItem` / `LiquidNavSlot` / `LiquidNavLayout` / `GlassTokens` / `LiquidWindowPosture` / `LiquidBadge`）：漏标会让 `Compose` 把这些参数判成不稳定，接入方每次重组都重算 `liquidNavLayout` 和整条导航项列表。
12. **禁止调用 `ScrollState.animateScrollTo` / `animateScrollBy`**：这类 suspend 函数声明返回 `Unit`，函数体末尾却是返回动画结果的 `animate(...)`，release + R8 内联后 `Unit` 转换丢失，恢复协程时抛 `ClassCastException: Float cannot be cast to kotlin.Unit`（已实测，重按已选 tab 回顶 100% 复现）。库内统一用 `ScrollState.smoothScrollTo(target, durationMillis)`；新增的 `suspend` 函数若让 lambda 收尾，也要显式 `Unit`。

## 5. 常见改动的正确姿势

- **加一个导航项**：改 `sample` 的 `ALL_TABS` / `tabAt()` / `tabLabel()`，文案走 `Str`（八语都要补，`navN` 模板负责 8 项以上）。
- **加一种徽标形态**：在 `LiquidBadge` 加子类型 → `LiquidBadgeView` 加分支 → 侧栏会自动适配，底栏由调用方叠。
- **改折叠策略**：只改 `liquidNavLayout` 的入参（`maxVisible`）或函数体，不要在 demo 里另写一套。
- **加新页面**：`sample` 的 `PageHost` 按 `selected` 分发；深层项走 `ExtraPage(index)`。

## 6. 验证清单（每次交付前）

```bash
# 1) 编译 0 error
./gradlew :sample:assembleRelease --no-daemon
# 2) 签名可验
apksigner verify --print-certs out.apk
# 3) 关键中文文案确实进了 dex（R8 后包名会被裁，直接查 UTF-8 字节）
unzip -o -q out.apk classes.dex -d /tmp/chk && python3 - <<'PY'
d=open('/tmp/chk/classes.dex','rb').read()
for k in ['界面测试','导航 %d']: print(k, k.encode('utf-8') in d)
PY
```

无模拟器 / 无 KVM 的环境只能验到「编译 + 签名 + 包信息」，视觉与手感必须靠真机截图确认；报告问题时先讲清「问题在哪 / 原因是什么」，再给修复。
