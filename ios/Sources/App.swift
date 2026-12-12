import SwiftUI

@main
struct GlassDemoApp: App {
    @StateObject private var theme = Theme()
    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(theme)
                .preferredColorScheme(theme.light ? .light : .dark)
        }
    }
}

struct RootView: View {
    @EnvironmentObject var theme: Theme
    @StateObject private var fps = FPSMonitor()
    @State private var selected = 0
    @State private var tabCount = 3
    @State private var rtl = false

    var body: some View {
        ZStack {
            theme.background.ignoresSafeArea()
            // 两团辉光，给玻璃折射层次（对齐 Android 的 COUI 背景）
            Circle().fill(Color(red: 0.05, green: 0.45, blue: 0.95).opacity(0.40))
                .frame(width: 420, height: 420).blur(radius: 90).offset(x: -120, y: -260)
            Circle().fill(Color(red: 0.65, green: 0.25, blue: 0.95).opacity(0.30))
                .frame(width: 380, height: 380).blur(radius: 100).offset(x: 140, y: 60)

            AppContent(
                selected: $selected,
                tabCount: $tabCount,
                rtl: $rtl
            )
        }
        .environment(\.layoutDirection, rtl ? .rightToLeft : .leftToRight)
        .overlay(alignment: .topLeading) {
            FPSBadge(monitor: fps).padding(.leading, 16).padding(.top, 6)
        }
    }
}

// MARK: - 导航项模型

private let navIcons = [
    "house.fill", "star.fill", "gearshape.fill", "magnifyingglass",
    "person.fill", "bell.fill", "heart.fill", "envelope.fill"
]
private let moreIcon = "ellipsis"

private func tabIcon(_ index: Int) -> String {
    navIcons[index % navIcons.count]
}

func tabLabel(_ index: Int) -> String {
    if index < 8 { return Str.t("nav\(index + 1)") }
    return Str.tf("navN", index + 1)
}

struct NavSlot: Identifiable {
    let id: Int
    let index: Int
    let isMore: Bool
    let icon: String
    let label: String
    let badge: Badge?
}

enum Badge: Equatable {
    case none, dot, count(Int), text(String)
}

// MARK: - 主内容

struct AppContent: View {
    @EnvironmentObject var theme: Theme
    @Binding var selected: Int
    @Binding var tabCount: Int
    @Binding var rtl: Bool

    @State private var lightTheme = false
    @State private var hapticEnabled = true
    @State private var badgeMode = BadgeMode.none
    @State private var badgeCount = 5
    @State private var badgeTarget = 0
    @State private var badgeAll = false
    @State private var showMoreSheet = false
    @State private var snackbar: String?
    @State private var tabDepth: [Int: Int] = [:]
    @State private var scrollTarget: Int? = nil
    @State private var showSecond = false

    private var depth: Int { tabDepth[selected] ?? 0 }
    private let maxVisible = 5

    private var allSlots: [NavSlot] {
        (0..<tabCount).map { i in
            NavSlot(id: i, index: i, isMore: false, icon: tabIcon(i), label: tabLabel(i), badge: badgeFor(i))
        }
    }

    private func badgeFor(_ i: Int) -> Badge? {
        guard badgeAll || i == badgeTarget else { return nil }
        switch badgeMode {
        case .none: return nil
        case .dot: return .dot
        case .count: return .count(badgeCount)
        case .text: return .text("New")
        }
    }

    private var barLayout: (visible: [NavSlot], hidden: [NavSlot], selectedSlot: Int) {
        let slots = allSlots
        if slots.count <= maxVisible {
            return (slots, [], slots.firstIndex { $0.index == selected } ?? 0)
        }
        var visible: [NavSlot] = Array(slots.prefix(maxVisible - 1))
        let more = NavSlot(id: maxVisible - 1, index: -1, isMore: true, icon: moreIcon,
                           label: Str.t("more"), badge: nil)
        let hidden = Array(slots.dropFirst(maxVisible - 1))
        visible.append(more)
        let selectedSlot = visible.firstIndex { $0.index == selected } ?? (maxVisible - 1)
        return (visible, hidden, selectedSlot)
    }

    var body: some View {
        let layout = barLayout
        ZStack {
            PageHost(
                selected: selected, tabCount: $tabCount, depth: depth,
                scrollTarget: $scrollTarget, onPush: { tabDepth[selected] = depth + 1 },
                onPop: { tabDepth[selected] = max(0, depth - 1) },
                onShowSnackbar: { snackbar = $0 },
                onOpenSecond: { showSecond = true },
                bottomPadding: 120
            )

            BottomBar(
                visible: layout.visible,
                selectedSlot: layout.selectedSlot,
                onSelect: { slot in
                    if slot.isMore {
                        showMoreSheet = true
                        bumpHaptic()
                    } else if slot.index == selected {
                        scrollTarget = selected
                    } else {
                        selected = slot.index
                    }
                }
            )
            .padding(.horizontal, 10)
            .padding(.bottom, 12)
            .frame(maxHeight: .infinity, alignment: .bottom)

            if let snackbar {
                VStack {
                    Spacer()
                    Text(snackbar)
                        .font(.system(size: 14))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 18).padding(.vertical, 11)
                        .glassSurface(radius: 22)
                        .padding(.horizontal, 24).padding(.bottom, 100)
                }
            }

            FloatingDebugPanel(
                tabCount: tabCount, onTabCountChange: { tabCount = $0 },
                badgeMode: badgeMode,
                onBadgeModeChange: { badgeMode = BadgeMode.raw(badgeMode.rawValue + 1) },
                badgeCount: badgeCount, onBadgeCountChange: { badgeCount = $0 },
                badgeTarget: badgeTarget, onBadgeTargetChange: { badgeTarget = $0 },
                badgeAll: badgeAll, onBadgeAllChange: { badgeAll = $0 },
                hapticEnabled: hapticEnabled, onHapticChange: { hapticEnabled = $0 },
                lightTheme: lightTheme, onLightThemeChange: { lightTheme.toggle() },
                rtlPreview: rtl, onRtlPreviewChange: { rtl.toggle() }
            )

            if showMoreSheet {
                MoreSheet(hidden: layout.hidden, onPick: { i in
                    showMoreSheet = false; bumpHaptic(); selected = i
                }, onDismiss: { showMoreSheet = false })
            }
        }
        .fullScreenCover(isPresented: $showSecond) { SecondView().environmentObject(theme) }
        .onChange(of: lightTheme) { theme.light = $0 }
        .onChange(of: snackbar) { _ in
            guard snackbar != nil else { return }
            DispatchQueue.main.asyncAfter(deadline: .now() + 2) { snackbar = nil }
        }
        .onChange(of: scrollTarget) { t in
            guard let t else { return }
            scrollTarget = nil
            // 重按已选 tab：滚回顶部
            NotificationCenter.default.post(name: .scrollToTop, object: t)
        }
    }

    private func bumpHaptic() {
        guard hapticEnabled else { return }
        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
    }
}

enum BadgeMode: Int {
    case none = 0, dot, count, text
    static func raw(_ v: Int) -> BadgeMode { BadgeMode(rawValue: v % 4) ?? .none }
}

extension Notification.Name {
    static let scrollToTop = Notification.Name("scrollToTop")
}

// MARK: - 页宿主

struct PageHost: View {
    let selected: Int
    @Binding var tabCount: Int
    let depth: Int
    @Binding var scrollTarget: Int?
    let onPush: () -> Void
    let onPop: () -> Void
    let onShowSnackbar: (String) -> Void
    let onOpenSecond: () -> Void
    let bottomPadding: CGFloat

    var body: some View {
        Group {
            if depth > 0 {
                DetailPage(depth: depth, onBack: onPop, onPush: onPush)
            } else {
                switch selected {
                case 0: PageOne(tabCount: $tabCount, onPush: onPush, onOpenSecond: onOpenSecond)
                case 1: PageTwo()
                case 2: PageThree(onShowSnackbar: onShowSnackbar, onPush: onPush)
                default: ExtraPage(index: selected)
                }
            }
        }
        .id(selected)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
    }
}
