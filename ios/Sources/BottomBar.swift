import SwiftUI

/// 底部悬浮玻璃导航：最多 5 槽（4 项 + 更多），徽标、选中滑动胶囊、毛玻璃底。
struct BottomBar: View {
    @EnvironmentObject var theme: Theme
    let visible: [NavSlot]
    let selectedSlot: Int
    let onSelect: (NavSlot) -> Void
    @Namespace private var pill

    var body: some View {
        HStack(spacing: 0) {
            ForEach(Array(visible.enumerated()), id: \.element.id) { idx, slot in
                VStack(spacing: 2) {
                    ZStack(alignment: .topTrailing) {
                        Image(systemName: slot.icon)
                            .font(.system(size: 22, weight: .semibold))
                        if let badge = slot.badge { BadgeView(badge: badge) }
                    }
                    Text(slot.label)
                        .font(.system(size: 11, weight: idx == selectedSlot ? .semibold : .regular))
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                }
                .foregroundStyle(idx == selectedSlot ? theme.primary : theme.contentSecondary)
                .frame(maxWidth: .infinity)
                .frame(height: 56)
                .background {
                    if idx == selectedSlot {
                        RoundedRectangle(cornerRadius: 19, style: .continuous)
                            .fill(theme.primary.opacity(0.16))
                            .overlay(
                                RoundedRectangle(cornerRadius: 19, style: .continuous)
                                    .strokeBorder(theme.primary.opacity(0.45), lineWidth: 1)
                            )
                            .padding(4)
                            .matchedGeometryEffect(id: "barPill", in: pill)
                    }
                }
                .contentShape(Rectangle())
                .onTapGesture {
                    withAnimation(.easeOut(duration: 0.22)) { onSelect(slot) }
                }
            }
        }
        .frame(height: 66)
        .glassSurface(radius: 24)
    }
}

struct BadgeView: View {
    let badge: Badge
    var body: some View {
        Group {
            switch badge {
            case .none:
                EmptyView()
            case .dot:
                Circle().fill(Color(red: 1, green: 0.23, blue: 0.19)).frame(width: 7, height: 7)
            case .count(let n):
                Text(n > 99 ? "99+" : "\(n)")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 5).frame(minWidth: 16, minHeight: 16)
                    .background(Capsule().fill(Color(red: 1, green: 0.23, blue: 0.19)))
            case .text(let s):
                Text(s)
                    .font(.system(size: 9, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 5).frame(minHeight: 16)
                    .background(Capsule().fill(Color(red: 1, green: 0.23, blue: 0.19)))
            }
        }
        .offset(x: 8, y: -8)
    }
}

/// 「更多」溢出弹窗
struct MoreSheet: View {
    @EnvironmentObject var theme: Theme
    let hidden: [NavSlot]
    let onPick: (Int) -> Void
    let onDismiss: () -> Void

    var body: some View {
        ZStack {
            Color.black.opacity(0.4).ignoresSafeArea().onTapGesture(perform: onDismiss)
            VStack(alignment: .leading, spacing: 10) {
                Text(Str.t("more_title"))
                    .font(.system(size: 18, weight: .medium))
                    .foregroundStyle(theme.labelPrimary)
                    .padding(.bottom, 4)
                ScrollView {
                    VStack(spacing: 10) {
                        ForEach(hidden) { slot in
                            HStack(spacing: 14) {
                                ZStack(alignment: .topTrailing) {
                                    Image(systemName: slot.icon)
                                        .font(.system(size: 22))
                                    if let b = slot.badge { BadgeView(badge: b) }
                                }
                                Text(slot.label)
                                    .font(.system(size: 16))
                                Spacer(minLength: 0)
                            }
                            .foregroundStyle(theme.labelPrimary)
                            .contentShape(Rectangle())
                            .onTapGesture { onPick(slot.index) }
                        }
                    }
                }
                .frame(maxHeight: 420)
            }
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(theme.backgroundElevated, in: RoundedRectangle(cornerRadius: 24, style: .continuous))
            .padding(28)
        }
    }
}
