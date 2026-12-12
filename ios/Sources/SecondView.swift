import SwiftUI

/// 全屏二级界面：标题 + 说明 + 三个互斥选项 + 返回（对应 SecondActivity）
struct SecondView: View {
    @EnvironmentObject var theme: Theme
    @Environment(\.dismiss) private var dismiss
    @AppStorage("second_radio") private var selected = 0

    var body: some View {
        ZStack {
            theme.background.ignoresSafeArea()
            VStack(alignment: .leading, spacing: 12) {
                Text(Str.t("second_title"))
                    .font(.system(size: 22, weight: .medium))
                    .foregroundStyle(theme.labelPrimary)
                Text(Str.t("second_sub"))
                    .font(.system(size: 14))
                    .foregroundStyle(theme.contentSecondary)
                    .padding(.bottom, 8)

                ForEach(0..<3, id: \.self) { i in
                    RadioLine(text: Str.t("radio\(i + 1)"), selected: selected == i) { selected = i }
                }

                Spacer()

                CapsuleRow(text: Str.t("back")) { dismiss() }
            }
            .padding(.horizontal, 24).padding(.top, 56).padding(.bottom, 32)
        }
    }
}
