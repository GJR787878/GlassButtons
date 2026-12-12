import SwiftUI

/// 外挂浮窗：可拖动悬浮球，点开是测试面板（对应 FloatingDebugPanel）
struct FloatingDebugPanel: View {
    @EnvironmentObject var theme: Theme

    let tabCount: Int
    let onTabCountChange: (Int) -> Void
    let badgeMode: BadgeMode
    let onBadgeModeChange: () -> Void
    let badgeCount: Int
    let onBadgeCountChange: (Int) -> Void
    let badgeTarget: Int
    let onBadgeTargetChange: (Int) -> Void
    let badgeAll: Bool
    let onBadgeAllChange: (Bool) -> Void
    let hapticEnabled: Bool
    let onHapticChange: (Bool) -> Void
    let lightTheme: Bool
    let onLightThemeChange: () -> Void
    let rtlPreview: Bool
    let onRtlPreviewChange: () -> Void

    @State private var open = false
    @State private var showCountInput = false
    @State private var ball = CGSize(width: -52 - 14, height: 0)  // 右侧默认

    private let ballSize: CGFloat = 52
    private let margin: CGFloat = 14
    private let panelW: CGFloat = 232

    var body: some View {
        GeometryReader { geo in
            let maxW = geo.size.width
            let maxH = geo.size.height

            ZStack(alignment: .topLeading) {
                if open {
                    panel(maxW: maxW, maxH: maxH)
                }

                // 悬浮球
                Text(open ? "×" : Str.t("ball"))
                    .font(.system(size: open ? 24 : 16, weight: .medium))
                    .foregroundStyle(open ? .white : theme.labelPrimary)
                    .frame(width: ballSize, height: ballSize)
                    .background(Circle().fill(open ? theme.primary.opacity(0.92) : theme.backgroundElevated))
                    .overlay(Circle().strokeBorder(.white.opacity(0.18), lineWidth: 1))
                    .offset(x: clamp(ball.width, maxW), y: clampY(ball.height, maxH))
                    .zIndex(2)
                    .gesture(
                        DragGesture().onChanged { v in
                            ball.width = v.location.x - ballSize / 2 - (open ? panelW + 10 : 0)
                            ball.height = v.location.y - ballSize / 2
                        }
                    )
                    .onTapGesture { open.toggle() }
            }
            .onAppear {
                if ball.height == 0 { ball.height = maxH * 0.45 }
            }
        }
        .sheet(isPresented: $showCountInput) {
            NumberInputDialog(initial: "\(badgeCount)") { n in
                onBadgeCountChange(n); showCountInput = false
            }
            .environmentObject(theme)
        }
    }

    private func clamp(_ x: CGFloat, _ maxW: CGFloat) -> CGFloat {
        min(max(x, margin), max(margin, maxW - ballSize - margin))
    }
    private func clampY(_ y: CGFloat, _ maxH: CGFloat) -> CGFloat {
        min(max(y, margin), max(margin, maxH - ballSize - margin))
    }

    private func panel(maxW: CGFloat, maxH: CGFloat) -> some View {
        let x = clamp(ball.width + panelW + 10, maxW)
        let below = clampY(ball.height + ballSize + 10, maxH)
        let above = clampY(ball.height - 400, maxH)

        return VStack(alignment: .leading, spacing: 8) {
            HStack {
                VStack(alignment: .leading, spacing: 0) {
                    Text(Str.t("panel_title")).font(.system(size: 13, weight: .medium)).foregroundStyle(theme.labelPrimary)
                    Text(Str.t("panel_hint")).font(.system(size: 10)).foregroundStyle(theme.contentSecondary)
                }
                Spacer()
                Text("×").font(.system(size: 16)).foregroundStyle(theme.contentSecondary)
                    .padding(.horizontal, 6).onTapGesture { open = false }
            }

            DebugAction(label: Str.t("badge"), value: badgeModeName(), action: onBadgeModeChange)

            if badgeMode != .none {
                DebugStepper(label: Str.t("position"), value: min(max(badgeTarget, 0), max(0, tabCount - 1)) + 1,
                             onDec: { onBadgeTargetChange(max(0, badgeTarget - 1)) },
                             onInc: { onBadgeTargetChange(min(tabCount - 1, badgeTarget + 1)) })
                DebugToggle(label: Str.t("show_all"), value: badgeAll, onChange: onBadgeAllChange)
            }

            if badgeMode == .count {
                DebugStepper(label: Str.t("count"), value: badgeCount,
                             onDec: { onBadgeCountChange(max(1, badgeCount - 1)) },
                             onInc: { onBadgeCountChange(min(9999, badgeCount + 1)) },
                             onValueClick: { showCountInput = true })
                HStack(spacing: 6) {
                    ForEach([9, 99, 100, 999], id: \.self) { p in
                        DebugChip(text: "\(p)", active: badgeCount == p) { onBadgeCountChange(p) }
                    }
                    DebugChip(text: Str.t("input"), active: false) { showCountInput = true }
                }
            }

            DebugStepper(label: Str.t("tabs_short"), value: tabCount,
                         onDec: { onTabCountChange(max(3, tabCount - 1)) },
                         onInc: { onTabCountChange(min(99, tabCount + 1)) })

            DebugToggle(label: Str.t("haptic"), value: hapticEnabled, onChange: onHapticChange)
            DebugToggle(label: Str.t("light"), value: lightTheme, onChange: { _ in onLightThemeChange() })
            DebugToggle(label: Str.t("rtl"), value: rtlPreview, onChange: { _ in onRtlPreviewChange() })
        }
        .padding(12)
        .frame(width: panelW)
        .background(theme.backgroundElevated.opacity(0.97), in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 18, style: .continuous).strokeBorder(.white.opacity(0.14), lineWidth: 1))
        .offset(x: x, y: ball.height + ballSize + 10 > maxH - 400 ? above : below)
        .zIndex(1)
    }

    private func badgeModeName() -> String {
        switch badgeMode {
        case .none: return Str.t("badge_none")
        case .dot: return Str.t("badge_dot")
        case .count: return Str.t("badge_count")
        case .text: return Str.t("badge_text")
        }
    }
}

struct DebugAction: View {
    @EnvironmentObject var theme: Theme
    let label: String
    let value: String
    let action: () -> Void

    var body: some View {
        HStack {
            Text(label).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
            Spacer()
            Text(value).font(.system(size: 12)).foregroundStyle(theme.primary)
        }
        .padding(.horizontal, 10).padding(.vertical, 8)
        .background(RoundedRectangle(cornerRadius: 10, style: .continuous).fill(theme.surface()))
        .contentShape(Rectangle())
        .onTapGesture(perform: action)
    }
}

struct DebugStepper: View {
    @EnvironmentObject var theme: Theme
    let label: String
    let value: Int
    let onDec: () -> Void
    let onInc: () -> Void
    var onValueClick: (() -> Void)? = nil

    var body: some View {
        HStack {
            Text(label).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
            Spacer()
            StepButton(title: "−", action: onDec)
            Text("\(value)").font(.system(size: 13)).foregroundStyle(theme.labelPrimary)
                .padding(.horizontal, 6)
                .contentShape(Rectangle())
                .onTapGesture { onValueClick?() }
            StepButton(title: "+", action: onInc)
        }
    }
}

private struct StepButton: View {
    @EnvironmentObject var theme: Theme
    let title: String
    let action: () -> Void

    init(title: String, action: @escaping () -> Void) {
        self.title = title
        self.action = action
    }

    var body: some View {
        Text(title).font(.system(size: 14)).foregroundStyle(theme.labelPrimary)
            .frame(width: 26, height: 26)
            .background(RoundedRectangle(cornerRadius: 8, style: .continuous).fill(theme.surface()))
            .contentShape(Rectangle())
            .onTapGesture(perform: action)
    }
}

struct DebugChip: View {
    @EnvironmentObject var theme: Theme
    let text: String
    let active: Bool
    let action: () -> Void

    var body: some View {
        Text(text)
            .font(.system(size: 11))
            .foregroundStyle(active ? theme.primary : theme.contentSecondary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 6)
            .background(RoundedRectangle(cornerRadius: 8, style: .continuous)
                .fill(active ? theme.primary.opacity(0.22) : theme.surface()))
            .contentShape(Rectangle())
            .onTapGesture(perform: action)
    }
}

struct DebugToggle: View {
    @EnvironmentObject var theme: Theme
    let label: String
    let value: Bool
    let onChange: (Bool) -> Void

    var body: some View {
        HStack {
            Text(label).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
            Spacer()
            Text(value ? Str.t("on") : Str.t("off"))
                .font(.system(size: 12))
                .foregroundStyle(value ? theme.primary : theme.contentSecondary)
        }
        .padding(.horizontal, 10).padding(.vertical, 8)
        .background(RoundedRectangle(cornerRadius: 10, style: .continuous).fill(theme.surface()))
        .contentShape(Rectangle())
        .onTapGesture { onChange(!value) }
    }
}

/// 数字角标手输弹窗（1–9999，超 99 显示 99+）
struct NumberInputDialog: View {
    @EnvironmentObject var theme: Theme
    let initial: String
    let onConfirm: (Int) -> Void
    @State private var text: String

    init(initial: String, onConfirm: @escaping (Int) -> Void) {
        self.initial = initial
        self.onConfirm = onConfirm
        _text = State(initialValue: initial)
    }

    private var value: Int? { Int(text) }
    private var error: String? {
        if text.isEmpty { return Str.t("input_required") }
        if value == nil || value! < 1 || value! > 9999 { return Str.t("input_range") }
        return nil
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(Str.t("input_title")).font(.system(size: 17)).foregroundStyle(theme.labelPrimary)
            Text(Str.t("input_hint")).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
            TextField("", text: Binding(get: { text }, set: { text = String($0.filter(\.isNumber).prefix(4)) }))
                .keyboardType(.numberPad)
                .font(.system(size: 16)).foregroundStyle(theme.labelPrimary)
                .padding(.horizontal, 14).padding(.vertical, 12)
                .glassSurface(radius: 14, shadow: false)
            if let error {
                InlineMessage(text: error, tone: .error)
            }
            HStack(spacing: 10) {
                CapsuleRow(text: Str.t("cancel")) {}
                CapsuleRow(text: Str.t("ok"), active: error == nil) {
                    if error == nil, let v = value { onConfirm(v) }
                }
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(theme.backgroundElevated, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .padding(28)
    }
}
