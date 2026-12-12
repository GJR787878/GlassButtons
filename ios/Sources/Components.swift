import SwiftUI

// MARK: - 胶囊按钮（对应 Android GlassCapsuleButton）

struct GlassCapsuleButton: View {
    let title: String
    var systemImage: String? = nil
    var selected: Bool = false
    var fullWidth: Bool = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                if let systemImage {
                    Image(systemName: systemImage)
                        .font(.system(size: 15, weight: .semibold))
                }
                Text(title)
                    .font(.system(size: 15, weight: selected ? .semibold : .regular))
                    .lineLimit(1)
            }
            .foregroundStyle(selected ? Glass.accent : Color.white.opacity(0.88))
            .padding(.horizontal, 18)
            .frame(height: 46)
            .frame(maxWidth: fullWidth ? .infinity : nil)
            .background {
                if selected {
                    RoundedRectangle(cornerRadius: Glass.pillCorner, style: .continuous)
                        .fill(Color.white.opacity(0.14))
                        .overlay(
                            RoundedRectangle(cornerRadius: Glass.pillCorner, style: .continuous)
                                .strokeBorder(Glass.accent.opacity(0.55), lineWidth: 1)
                        )
                }
            }
            .glassPanel(radius: Glass.pillCorner)
        }
        .buttonStyle(.plain)
    }
}

// MARK: - 导航栏（对应 Android GlassNavBar，选中态为内缩滑动指示胶囊）

struct GlassNavBar: View {
    @Binding var selected: Int
    let items: [(String, String)]
    @Namespace private var pill

    var body: some View {
        HStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { i in
                VStack(spacing: 3) {
                    Image(systemName: items[i].0)
                        .font(.system(size: 22, weight: .semibold))
                    Text(items[i].1)
                        .font(.system(size: 13, weight: i == selected ? .bold : .regular))
                }
                .frame(maxWidth: .infinity)
                .frame(height: 62)
                .foregroundStyle(i == selected ? Glass.accent : Color.white.opacity(0.7))
                .background {
                    if i == selected {
                        RoundedRectangle(cornerRadius: Glass.corner - 5, style: .continuous)
                            .fill(Color.white.opacity(0.15))
                            .overlay(
                                RoundedRectangle(cornerRadius: Glass.corner - 5, style: .continuous)
                                    .strokeBorder(Color.white.opacity(0.28), lineWidth: 1)
                            )
                            .padding(5)
                            .matchedGeometryEffect(id: "navPill", in: pill)
                    }
                }
                .contentShape(Rectangle())
                .onTapGesture {
                    guard i != selected else { return }
                    withAnimation(.easeOut(duration: 0.22)) { selected = i }
                }
            }
        }
        .frame(height: 72)
        .glassPanel(radius: Glass.corner)
    }
}

// MARK: - 单选组（对应 Android GlassRadioButton）

struct GlassRadioGroup: View {
    let options: [String]
    @Binding var selected: Int

    var body: some View {
        VStack(spacing: 0) {
            ForEach(options.indices, id: \.self) { i in
                Button {
                    withAnimation(.easeOut(duration: 0.18)) { selected = i }
                } label: {
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .strokeBorder(selected == i ? Glass.accent : Color.white.opacity(0.35), lineWidth: 1.5)
                                .frame(width: 20, height: 20)
                            if selected == i {
                                Circle().fill(Glass.accent).frame(width: 10, height: 10)
                            }
                        }
                        Text(options[i])
                            .font(.system(size: 15, weight: selected == i ? .semibold : .regular))
                            .foregroundStyle(selected == i ? Glass.accent : Color.white.opacity(0.88))
                        Spacer(minLength: 0)
                    }
                    .contentShape(Rectangle())
                    .padding(.vertical, 14)
                }
                .buttonStyle(.plain)

                if i != options.count - 1 {
                    Rectangle()
                        .fill(Color.white.opacity(0.08))
                        .frame(height: 1)
                        .padding(.leading, 32)
                }
            }
        }
        .padding(.horizontal, 18)
        .glassPanel()
    }
}

// MARK: - 对话框（对应 Android GlassDialog）

struct GlassDialog<Content: View>: View {
    let title: String
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(title)
                .font(.system(size: 18, weight: .semibold))
                .foregroundStyle(.white)
            content
        }
        .padding(22)
        .frame(maxWidth: 340, alignment: .leading)
        .glassPanel()
    }
}
