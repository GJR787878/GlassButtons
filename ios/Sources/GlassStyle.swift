import SwiftUI

/// 与 Android 版 GlassButtons 对齐的一套玻璃外观：
/// 项目统一圆角 24、1dp 淡白描边、上实下透的渐变、深色投影。
enum Glass {
    static let corner: CGFloat = 24
    static let pillCorner: CGFloat = 22

    static let accent = Color(red: 0.04, green: 0.52, blue: 1.0)

    /// 面板渐变：靠外缘（上/左）更实更白，靠内容侧更透
    static func fill(opacity: Double = 1) -> LinearGradient {
        LinearGradient(
            colors: [
                Color(red: 0.32, green: 0.32, blue: 0.35).opacity(0.94 * opacity),
                Color(red: 0.12, green: 0.12, blue: 0.13).opacity(0.60 * opacity)
            ],
            startPoint: .top,
            endPoint: .bottom
        )
    }
}

/// 玻璃卡片：`.ultraThinMaterial` 打底 + 渐变 + 1pt 描边 + 投影
struct GlassPanel: ViewModifier {
    var radius: CGFloat = Glass.corner
    var shadow: Bool = true

    func body(content: Content) -> some View {
        content
            .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
            .background(Glass.fill().clipShape(RoundedRectangle(cornerRadius: radius, style: .continuous)))
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .strokeBorder(Color.white.opacity(0.22), lineWidth: 1)
            )
            .compositingGroup()
            .shadow(color: .black.opacity(shadow ? 0.38 : 0), radius: shadow ? 20 : 0, x: 0, y: shadow ? 12 : 0)
    }
}

extension View {
    func glassPanel(radius: CGFloat = Glass.corner, shadow: Bool = true) -> some View {
        modifier(GlassPanel(radius: radius, shadow: shadow))
    }
}
