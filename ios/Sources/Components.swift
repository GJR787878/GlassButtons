import SwiftUI

// MARK: - 玻璃按钮 / 卡片 / 列表 / 开关 / 分段 / 搜索 / 提示

struct LiquidGlassButton: View {
    @EnvironmentObject var theme: Theme
    let text: String
    var enabled: Bool = true
    var loading: Bool = false
    let action: () -> Void

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: 28, style: .continuous)
        Button(action: { if enabled && !loading { action() } }) {
            HStack {
                if loading { ProgressView().tint(theme.primary) }
                Text(text)
                    .font(.system(size: 17))
            }
            .foregroundStyle(enabled ? theme.labelPrimary : theme.contentSecondary.opacity(0.5))
            .frame(maxWidth: .infinity)
            .padding(.vertical, 18)
            .background(shape.fill(theme.surface()))
            .overlay(shape.strokeBorder(theme.stroke, lineWidth: 1))
            .opacity(enabled ? 1 : 0.55)
        }
        .buttonStyle(.plain)
    }
}

struct GlassCard<Content: View>: View {
    @EnvironmentObject var theme: Theme
    @ViewBuilder var content: Content
    var body: some View {
        content.padding(18).frame(maxWidth: .infinity, alignment: .leading).glassSurface(radius: 24)
    }
}

struct TopBar: View {
    @EnvironmentObject var theme: Theme
    let title: String
    let subtitle: String
    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title).font(.system(size: 18, weight: .semibold)).foregroundStyle(theme.labelPrimary)
            Text(subtitle).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(18)
        .glassSurface(radius: 24)
    }
}

struct ListItem: View {
    @EnvironmentObject var theme: Theme
    let title: String
    let subtitle: String
    let leading: String
    let action: () -> Void

    var body: some View {
        HStack(spacing: 14) {
            Image(systemName: leading).font(.system(size: 22)).foregroundStyle(theme.contentSecondary)
            VStack(alignment: .leading, spacing: 2) {
                Text(title).font(.system(size: 16)).foregroundStyle(theme.labelPrimary)
                Text(subtitle).font(.system(size: 12)).foregroundStyle(theme.contentSecondary)
            }
            Spacer(minLength: 0)
            Text("›").font(.system(size: 18)).foregroundStyle(theme.contentSecondary)
        }
        .padding(16)
        .glassSurface(radius: 24)
        .contentShape(Rectangle())
        .onTapGesture(perform: action)
    }
}

struct SwitchRow: View {
    @EnvironmentObject var theme: Theme
    let label: String
    let on: Bool
    let onChange: (Bool) -> Void

    var body: some View {
        HStack {
            Text(label).font(.system(size: 16)).foregroundStyle(theme.labelPrimary)
            Spacer()
            Toggle("", isOn: Binding(get: { on }, set: onChange)).labelsHidden().tint(theme.primary)
        }
        .padding(16)
        .glassSurface(radius: 24)
    }
}

struct Segmented: View {
    @EnvironmentObject var theme: Theme
    let options: [String]
    let selected: Int
    let onSelect: (Int) -> Void

    var body: some View {
        HStack(spacing: 6) {
            ForEach(options.indices, id: \.self) { i in
                Text(options[i])
                    .font(.system(size: 13, weight: selected == i ? .semibold : .regular))
                    .foregroundStyle(selected == i ? theme.primary : theme.contentSecondary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .background {
                        if selected == i {
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .fill(theme.primary.opacity(0.16))
                        }
                    }
                    .contentShape(Rectangle())
                    .onTapGesture { onSelect(i) }
            }
        }
        .padding(6)
        .glassSurface(radius: 20)
    }
}

struct SearchField: View {
    @EnvironmentObject var theme: Theme
    @Binding var text: String
    let placeholder: String

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass").foregroundStyle(theme.contentSecondary)
            TextField(placeholder, text: $text)
                .font(.system(size: 16))
                .foregroundStyle(theme.labelPrimary)
        }
        .padding(.horizontal, 16).padding(.vertical, 12)
        .glassSurface(radius: 18)
    }
}

struct InlineMessage: View {
    @EnvironmentObject var theme: Theme
    let text: String
    enum Tone { case error, empty }
    let tone: Tone

    var color: Color { tone == .error ? Color(red: 1, green: 0.42, blue: 0.42) : theme.contentSecondary }
    var icon: String { tone == .error ? "exclamationmark.triangle.fill" : "tray" }

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: icon).foregroundStyle(color)
            Text(text).font(.system(size: 13)).foregroundStyle(color)
            Spacer(minLength: 0)
        }
        .padding(14)
        .glassSurface(radius: 18, shadow: false)
    }
}

struct Sheet: View {
    @EnvironmentObject var theme: Theme
    let title: String
    let onClose: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(title).font(.system(size: 18, weight: .semibold)).foregroundStyle(theme.labelPrimary)
            Text(Str.t("card_body")).font(.system(size: 13)).foregroundStyle(theme.contentSecondary)
            LiquidGlassButton(text: Str.t("ok")) { onClose() }
        }
        .padding(22)
        .frame(maxWidth: .infinity, alignment: .leading)
        .glassSurface(radius: 24)
        .padding(20)
    }
}

struct DialogView: View {
    @EnvironmentObject var theme: Theme
    let title: String
    let onClose: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text(title).font(.system(size: 18, weight: .semibold)).foregroundStyle(theme.labelPrimary)
            Text(Str.t("card_body")).font(.system(size: 13)).foregroundStyle(theme.contentSecondary)
            LiquidGlassButton(text: Str.t("ok")) { onClose() }
        }
        .padding(22)
        .frame(maxWidth: 340, alignment: .leading)
        .glassSurface(radius: 24)
    }
}

// MARK: - 弹窗

struct ChoiceDialog: View {
    @EnvironmentObject var theme: Theme
    let current: Int
    let onPick: (Int) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text(Str.t("dlg_title")).font(.system(size: 18, weight: .medium)).foregroundStyle(theme.labelPrimary).padding(.bottom, 6)
            ForEach(0..<5, id: \.self) { i in
                Text(choiceKey(i))
                    .font(.system(size: 16))
                    .foregroundStyle(i == current ? theme.primary : theme.labelPrimary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, 14).padding(.vertical, 12)
                    .background {
                        if i == current {
                            RoundedRectangle(cornerRadius: 14, style: .continuous).fill(theme.primary.opacity(0.16))
                        }
                    }
                    .contentShape(Rectangle())
                    .onTapGesture { onPick(i) }
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(theme.backgroundElevated, in: RoundedRectangle(cornerRadius: 24, style: .continuous))
        .padding(28)
    }

    private func choiceKey(_ i: Int) -> String { i < 3 ? "opt\(i + 1)" : "opt\(i + 1)i" }
}

struct InputDialog: View {
    @EnvironmentObject var theme: Theme
    let initial: String
    let onConfirm: (String) -> Void
    @State private var value: String

    init(initial: String, onConfirm: @escaping (String) -> Void) {
        self.initial = initial
        self.onConfirm = onConfirm
        _value = State(initialValue: initial)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(Str.t("input_title")).font(.system(size: 18)).foregroundStyle(theme.labelPrimary)
            ZStack(alignment: .leading) {
                if value.isEmpty {
                    Text(Str.t("input_hint")).font(.system(size: 16)).foregroundStyle(theme.contentSecondary)
                }
                TextField("", text: $value)
                    .font(.system(size: 16)).foregroundStyle(theme.labelPrimary)
            }
            .padding(.horizontal, 16).padding(.vertical, 12)
            .glassSurface(radius: 16)
            HStack(spacing: 12) {
                CapsuleRow(text: Str.t("cancel")) {}
                CapsuleRow(text: Str.t("ok"), active: true) { onConfirm(value) }
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(theme.backgroundElevated, in: RoundedRectangle(cornerRadius: 22, style: .continuous))
        .padding(28)
    }
}
