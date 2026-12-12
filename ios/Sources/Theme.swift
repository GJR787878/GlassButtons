import SwiftUI

/// 全局主题：对齐 Android sample 的 COUITheme + GlassTokens。
/// 深浅两套色值，切换 light 时整体换一遍。
final class Theme: ObservableObject {
    @Published var light: Bool = false

    var background: Color { light ? Color(red: 0.96, green: 0.96, blue: 0.97) : Color(red: 0.039, green: 0.039, blue: 0.043) }
    var backgroundElevated: Color { light ? .white : Color(red: 0.086, green: 0.086, blue: 0.094) }

    var labelPrimary: Color { light ? Color(red: 0.07, green: 0.07, blue: 0.08) : .white }
    var contentSecondary: Color { light ? Color(red: 0.07, green: 0.07, blue: 0.08).opacity(0.55) : Color.white.opacity(0.55) }
    var primary: Color { Color(red: 0.039, green: 0.518, blue: 1.0) }

    /// 玻璃表面：靠外缘更实、靠内容更透
    func surface(_ opacity: Double = 1) -> Color {
        light
        ? Color.white.opacity(0.72 * opacity)
        : Color(red: 0.20, green: 0.20, blue: 0.22).opacity(0.72 * opacity)
    }
    var stroke: Color { light ? Color.black.opacity(0.10) : Color.white.opacity(0.14) }

    func gradient(_ opacity: Double = 1) -> LinearGradient {
        LinearGradient(
            colors: light
            ? [Color.white.opacity(0.95 * opacity), Color.white.opacity(0.62 * opacity)]
            : [Color(red: 0.33, green: 0.33, blue: 0.36).opacity(0.92 * opacity),
               Color(red: 0.11, green: 0.11, blue: 0.12).opacity(0.62 * opacity)],
            startPoint: .top, endPoint: .bottom
        )
    }
}

/// 玻璃面板：磨砂 + 渐变 + 1pt 描边（对应 GlassCapsule 的底）
struct GlassSurface: ViewModifier {
    @EnvironmentObject var theme: Theme
    var radius: CGFloat = 24
    var shadow: Bool = true

    func body(content: Content) -> some View {
        content
            .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
            .background(theme.gradient(), in: RoundedRectangle(cornerRadius: radius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .strokeBorder(theme.stroke, lineWidth: 1)
            )
            .compositingGroup()
            .shadow(color: .black.opacity(shadow ? (theme.light ? 0.12 : 0.35) : 0),
                    radius: shadow ? 18 : 0, x: 0, y: shadow ? 10 : 0)
    }
}

extension View {
    func glassSurface(radius: CGFloat = 24, shadow: Bool = true) -> some View {
        modifier(GlassSurface(radius: radius, shadow: shadow))
    }
}

// MARK: - 通用小件

/// 分组小标题（对应 sample 的 Caption）
struct Caption: View {
    @EnvironmentObject var theme: Theme
    let text: String
    init(_ text: String) { self.text = text }
    var body: some View {
        Text(text)
            .font(.system(size: 14))
            .foregroundStyle(theme.contentSecondary)
            .padding(.top, 8)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

/// 整行胶囊（对应 sample 的 Capsule）：active 时用主色淡底
struct CapsuleRow: View {
    @EnvironmentObject var theme: Theme
    let text: String
    var active: Bool = false
    var action: (() -> Void)? = nil

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 28, style: .continuous)
        Text(text)
            .font(.system(size: 17))
            .foregroundStyle(active ? theme.primary : theme.labelPrimary)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.horizontal, 28)
            .padding(.vertical, 18)
            .background(shape.fill(active ? theme.primary.opacity(0.22) : theme.surface()))
            .overlay(shape.strokeBorder(theme.stroke, lineWidth: 1))
            .contentShape(shape)
            .onTapGesture { action?() }
    }
}

/// 互斥单选行（对应 RadioLine）
struct RadioLine: View {
    @EnvironmentObject var theme: Theme
    let text: String
    let selected: Bool
    let action: () -> Void

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 28, style: .continuous)
        HStack(spacing: 14) {
            ZStack {
                Circle().strokeBorder(selected ? theme.primary : theme.contentSecondary, lineWidth: 2)
                    .frame(width: 20, height: 20)
                if selected { Circle().fill(theme.primary).frame(width: 10, height: 10) }
            }
            Text(text)
                .font(.system(size: 16))
                .foregroundStyle(selected ? theme.primary : theme.labelPrimary)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 24)
        .padding(.vertical, 16)
        .background(shape.fill(selected ? theme.primary.opacity(0.18) : theme.surface()))
        .overlay(shape.strokeBorder(theme.stroke, lineWidth: 1))
        .contentShape(shape)
        .onTapGesture(perform: action)
    }
}
