import SwiftUI
import QuartzCore

/// 常驻帧率监控：CADisplayLink 累加刷新次数，每 0.5s 折算一次 FPS。
final class FPSMonitor: NSObject, ObservableObject {
    @Published var fps: Int = 0
    @Published var worst: Int = 0

    private var link: CADisplayLink?
    private var frames = 0
    private var windowStart = CACurrentMediaTime()

    override init() {
        super.init()
        let l = CADisplayLink(target: self, selector: #selector(tick))
        l.add(to: .main, forMode: .common)
        link = l
    }

    deinit { link?.invalidate() }

    @objc private func tick() {
        frames += 1
        let now = CACurrentMediaTime()
        let elapsed = now - windowStart
        guard elapsed >= 0.5 else { return }
        let value = Int((Double(frames) / elapsed).rounded())
        frames = 0
        windowStart = now
        if value != fps { fps = value }
        if worst == 0 || value < worst { worst = value }
    }
}

/// 左上角的小胶囊：`60 FPS` 等宽数字，颜色随帧率变化（>=55 绿 / >=40 黄 / 否则红）
struct FPSBadge: View {
    @ObservedObject var monitor: FPSMonitor

    private var color: Color {
        if monitor.fps >= 55 { return Color(red: 0.35, green: 0.95, blue: 0.55) }
        if monitor.fps >= 40 { return Color(red: 1.0, green: 0.80, blue: 0.30) }
        return Color(red: 1.0, green: 0.38, blue: 0.38)
    }

    var body: some View {
        HStack(spacing: 6) {
            Circle()
                .fill(color)
                .frame(width: 6, height: 6)
            Text("\(monitor.fps)")
                .font(.system(size: 13, weight: .semibold, design: .monospaced))
                .foregroundStyle(color)
                .frame(minWidth: 22, alignment: .trailing)
            Text("FPS")
                .font(.system(size: 10, weight: .medium, design: .monospaced))
                .foregroundStyle(.white.opacity(0.55))
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 6)
        .background(.ultraThinMaterial, in: Capsule())
        .overlay(Capsule().strokeBorder(.white.opacity(0.18), lineWidth: 1))
        .allowsHitTesting(false)
    }
}
