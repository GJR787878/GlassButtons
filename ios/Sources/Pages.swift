import SwiftUI

// MARK: - 页面 1：胶囊按钮

struct ButtonsPage: View {
    @State private var picked = 0

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                header("胶囊按钮", "GlassCapsuleButton")

                HStack(spacing: 12) {
                    GlassCapsuleButton(title: "普通", systemImage: "circle") {}
                    GlassCapsuleButton(title: "选中", systemImage: "checkmark.circle.fill", selected: true) {}
                }

                GlassCapsuleButton(title: "整宽胶囊（全宽布局）", systemImage: "arrow.right", fullWidth: true) {}

                Text("状态切换")
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(.white.opacity(0.5))
                    .padding(.top, 4)

                HStack(spacing: 10) {
                    ForEach(0..<3, id: \.self) { i in
                        GlassCapsuleButton(title: "选项 \(i + 1)", selected: picked == i) {
                            withAnimation(.easeOut(duration: 0.18)) { picked = i }
                        }
                    }
                }

                GlassDialog(title: "玻璃对话框") {
                    Text("这是 GlassDialog 的等效实现：磨砂底、渐变、1pt 描边，深色下也能看出层次。")
                        .font(.system(size: 14))
                        .foregroundStyle(.white.opacity(0.72))
                    HStack(spacing: 10) {
                        GlassCapsuleButton(title: "取消", fullWidth: true) {}
                        GlassCapsuleButton(title: "确定", selected: true, fullWidth: true) {}
                    }
                }

                Spacer(minLength: 110)
            }
            .padding(.horizontal, 16)
            .padding(.top, 56)
        }
    }
}

// MARK: - 页面 2：组件（单选 / 列表卡片）

struct ComponentsPage: View {
    @State private var mode = 0
    private let modes = ["跟随系统", "始终浅色", "始终深色", "自动（按时间）"]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                header("单选与卡片", "GlassRadioButton / GlassPanel")

                GlassRadioGroup(options: modes, selected: $mode)

                VStack(alignment: .leading, spacing: 10) {
                    Text("当前选择")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(.white.opacity(0.5))
                    Text(modes[mode])
                        .font(.system(size: 17, weight: .semibold))
                        .foregroundStyle(Glass.accent)
                }
                .padding(18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .glassPanel()

                Spacer(minLength: 110)
            }
            .padding(.horizontal, 16)
            .padding(.top, 56)
        }
    }
}

// MARK: - 页面 3：液态玻璃

struct LiquidPage: View {
    @State private var phase: CGFloat = 0

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                header("液态玻璃", "GlassLiquidSurface")

                TimelineView(.animation) { timeline in
                    let t = timeline.date.timeIntervalSinceReferenceDate
                    ZStack {
                        RoundedRectangle(cornerRadius: Glass.corner, style: .continuous)
                            .fill(Glass.fill())
                        // 两团缓慢移动的高光，模拟液态折射
                        Circle()
                            .fill(Color.white.opacity(0.16))
                            .frame(width: 180, height: 180)
                            .blur(radius: 40)
                            .offset(x: CGFloat(sin(t * 0.7)) * 90, y: CGFloat(cos(t * 0.9)) * 50)
                        Circle()
                            .fill(Glass.accent.opacity(0.22))
                            .frame(width: 150, height: 150)
                            .blur(radius: 50)
                            .offset(x: CGFloat(cos(t * 0.5)) * 80, y: CGFloat(sin(t * 0.8)) * 60)
                        VStack(spacing: 6) {
                            Image(systemName: "drop.fill")
                                .font(.system(size: 28, weight: .semibold))
                            Text("液态玻璃表面")
                                .font(.system(size: 15, weight: .semibold))
                        }
                        .foregroundStyle(.white.opacity(0.9))
                    }
                    .frame(height: 240)
                    .clipShape(RoundedRectangle(cornerRadius: Glass.corner, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: Glass.corner, style: .continuous)
                            .strokeBorder(Color.white.opacity(0.25), lineWidth: 1)
                    )
                    .glassPanel()
                }

                Text("左上角的帧率常驻显示由 CADisplayLink 驱动，每 0.5 秒折算一次，滚动/动画时可实时观察掉帧。")
                    .font(.system(size: 13))
                    .foregroundStyle(.white.opacity(0.55))

                Spacer(minLength: 110)
            }
            .padding(.horizontal, 16)
            .padding(.top, 56)
        }
    }
}

// MARK: - 公共标题

func header(_ title: String, _ subtitle: String) -> some View {
    VStack(alignment: .leading, spacing: 6) {
        Text(title)
            .font(.system(size: 30, weight: .bold))
            .foregroundStyle(.white)
        Text(subtitle)
            .font(.system(size: 12, weight: .medium, design: .monospaced))
            .foregroundStyle(.white.opacity(0.45))
    }
}
