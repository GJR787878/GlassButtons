import SwiftUI

// MARK: - 第一页：导航数量 / 开关 / 弹窗 / 二级 / 语言 / 单选 / 透明度 / 输入 / 颜色

struct PageOne: View {
    @EnvironmentObject var theme: Theme
    @Binding var tabCount: Int
    let onPush: () -> Void
    let onOpenSecond: () -> Void

    @AppStorage("lang") private var lang = -1
    @AppStorage("choice") private var choice = 0
    @AppStorage("radio") private var radio = 0
    @AppStorage("opacity") private var opacity = 50
    @AppStorage("text") private var savedText = ""
    @AppStorage("color") private var colorIndex = 0

    @State private var showChoice = false
    @State private var showInput = false

    init(tabCount: Binding<Int>, onPush: @escaping () -> Void, onOpenSecond: @escaping () -> Void) {
        self._tabCount = tabCount
        self.onPush = onPush
        self.onOpenSecond = onOpenSecond
    }
    @State private var onStates = [false, false, false]

    var body: some View {
        ScrollViewReader { proxy in
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Caption(Str.t("tabs"))
                    HStack(spacing: 12) {
                        ForEach(3...5, id: \.self) { n in
                            CapsuleRow(text: "\(n)", active: tabCount == n) { tabCount = n }
                        }
                    }

                    ForEach(0..<3, id: \.self) { i in
                        Caption(Str.t("sw\(i + 1)"))
                        CapsuleRow(text: Str.t(onStates[i] ? "on" : "off"), active: onStates[i]) {
                            onStates[i].toggle()
                        }
                    }

                    CapsuleRow(text: Str.t("opt4") + " · " + choiceKey(choice)) { showChoice = true }
                    CapsuleRow(text: Str.t("open_second")) { onOpenSecond() }
                    CapsuleRow(text: Str.t("detail")) { onPush() }
                    CapsuleRow(text: Str.t("lang") + Str.langName) { cycleLanguage() }

                    Caption(Str.t("opt7"))
                    ForEach(0..<3, id: \.self) { i in
                        RadioLine(text: Str.t("radio\(i + 1)"), selected: radio == i) { radio = i }
                    }

                    Caption(Str.t("opt8"))
                    Text(Str.t("opacity_now") + "\(opacity)%")
                        .font(.system(size: 15))
                        .foregroundStyle(theme.primary)
                        .frame(maxWidth: .infinity)
                    Slider(value: Binding(get: { Double(opacity) },
                                          set: { opacity = Int($0) }), in: 0...100)
                        .tint(theme.primary)
                    CapsuleRow(text: Str.t("opacity_preview"))
                        .opacity(Double(opacity) / 100)

                    CapsuleRow(text: savedText.isEmpty ? Str.t("tap_input") : savedText) { showInput = true }

                    Caption(Str.t("opt10"))
                    let palette = [Color(red: 1, green: 0.23, blue: 0.19),
                                   Color(red: 0.20, green: 0.78, blue: 0.35),
                                   Color(red: 0.04, green: 0.52, blue: 1.0)]
                    HStack(spacing: 24) {
                        ForEach(0..<3, id: \.self) { i in
                            Circle().fill(palette[i])
                                .frame(width: 56, height: 56)
                                .overlay(Circle().strokeBorder(.white, lineWidth: colorIndex == i ? 4 : 0))
                                .onTapGesture { colorIndex = i }
                        }
                    }
                    .frame(maxWidth: .infinity)

                    Color.clear.frame(height: 130)
                }
                .padding(.horizontal, 24)
                .padding(.top, 16)
                .padding(.top, 44)
            }
            .onReceive(NotificationCenter.default.publisher(for: .scrollToTop)) { note in
                guard let t = note.object as? Int, t == 0 else { return }
                withAnimation { proxy.scrollTo("top0", anchor: .top) }
            }
        }
        .id("page0")
        .sheet(isPresented: $showChoice) {
            ChoiceDialog(current: choice) { choice = $0; showChoice = false }
                .environmentObject(theme)
        }
        .sheet(isPresented: $showInput) {
            InputDialog(initial: savedText) { savedText = $0; showInput = false }
                .environmentObject(theme)
        }
    }

    private func choiceKey(_ i: Int) -> String { i < 3 ? "opt\(i + 1)" : "opt\(i + 1)i" }

    private func cycleLanguage() {
        let next = ((Str.index) + 1) % Str.count
        Str.setIndex(next)
        lang = next
    }
}

// MARK: - 第二页：20 个开关 + 版本

struct PageTwo: View {
    @EnvironmentObject var theme: Theme
    @State private var states: [Bool] = Array(repeating: false, count: 20)
    private var version: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? ""
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                ForEach(0..<20, id: \.self) { i in
                    Caption(Str.t("sw_prefix") + "\(i + 1)")
                    CapsuleRow(text: Str.t(states[i] ? "on" : "off"), active: states[i]) { states[i].toggle() }
                }
                HStack(spacing: 12) {
                    CapsuleRow(text: Str.t("version") + version)
                    CapsuleRow(text: Str.t("check")) { /* toast 等价：snackbar 不可用，保持空 */ }
                }
                Color.clear.frame(height: 130)
            }
            .padding(.horizontal, 24)
            .padding(.top, 44)
        }
        .id("page1")
    }
}

// MARK: - 第三页：状态 + 玻璃家族 + 10 组说明

struct PageThree: View {
    @EnvironmentObject var theme: Theme
    let onShowSnackbar: (String) -> Void
    let onPush: () -> Void

    @State private var loading = false
    @State private var listClicks = 0
    @State private var switchOn = true
    @State private var segment = 0
    @State private var query = ""
    @State private var showSheet = false
    @State private var showDialog = false
    @State private var switches: [Bool] = Array(repeating: false, count: 10)

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Caption(Str.t("states"))
                LiquidGlassButton(text: Str.t("state_normal")) { onShowSnackbar(Str.t("snackbar_text")) }
                LiquidGlassButton(text: Str.t("state_disabled"), enabled: false) {}
                LiquidGlassButton(text: Str.t("state_loading"), loading: loading) {
                    loading = true
                    DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                        loading = false
                        onShowSnackbar(Str.t("snackbar_text"))
                    }
                }
                LiquidGlassButton(text: Str.t("show_snackbar")) { onShowSnackbar(Str.t("snackbar_text")) }
                InlineMessage(text: Str.t("error_example"), tone: .error)
                InlineMessage(text: Str.t("empty_state"), tone: .empty)

                Caption(Str.t("family"))
                TopBar(title: Str.t("card_title"), subtitle: Str.t("card_body"))
                GlassCard { Text(Str.t("card_body")).font(.system(size: 14)).foregroundStyle(theme.labelPrimary) }

                ListItem(
                    title: Str.t("list_title"),
                    subtitle: Str.t("list_sub") + (listClicks > 0 ? " · ×\(listClicks)" : ""),
                    leading: "star.fill"
                ) { listClicks += 1; onShowSnackbar(Str.t("snackbar_text")) }

                SwitchRow(label: Str.t("haptic"), on: switchOn) { switchOn = $0 }

                Segmented(options: [Str.t("state_normal"), Str.t("state_disabled"), Str.t("state_loading")],
                          selected: segment) { segment = $0 }

                SearchField(text: $query, placeholder: Str.t("search_hint"))

                LiquidGlassButton(text: Str.t("open_sheet")) { showSheet = true }
                LiquidGlassButton(text: Str.t("open_dialog")) { showDialog = true }

                Caption(Str.t("nav3"))
                ForEach(0..<10, id: \.self) { i in
                    Caption(Str.t("desc_prefix") + "\(i + 1)")
                    CapsuleRow(text: Str.t(switches[i] ? "on" : "off"), active: switches[i]) { switches[i].toggle() }
                }

                Color.clear.frame(height: 130)
            }
            .padding(.horizontal, 24)
            .padding(.top, 44)
        }
        .id("page2")
        .sheet(isPresented: $showSheet) {
            Sheet(title: Str.t("sheet_title")) { showSheet = false }
                .environmentObject(theme)
        }
        .sheet(isPresented: $showDialog) {
            DialogView(title: Str.t("dialog_title")) { showDialog = false }
                .environmentObject(theme)
        }
    }
}

// MARK: - 页内二级 / 溢出占位

struct DetailPage: View {
    @EnvironmentObject var theme: Theme
    let depth: Int
    let onBack: () -> Void
    let onPush: () -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Caption(Str.t("detail") + " · \(depth)")
                GlassCard { Text(Str.t("detail") + " · \(depth)").font(.system(size: 15)).foregroundStyle(theme.labelPrimary) }
                LiquidGlassButton(text: Str.t("back")) { onBack() }
                LiquidGlassButton(text: Str.t("detail")) { onPush() }
            }
            .padding(.horizontal, 24).padding(.top, 44)
        }
    }
}

struct ExtraPage: View {
    let index: Int
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                Caption(tabLabel(index))
                CapsuleRow(text: tabLabel(index))
            }
            .padding(.horizontal, 24).padding(.top, 44)
        }
    }
}
