import SwiftUI

@main
struct GlassDemoApp: App {
    var body: some Scene {
        WindowGroup {
            RootView()
                .preferredColorScheme(.dark)
        }
    }
}

struct RootView: View {
    @State private var tab = 0
    @State private var fps = FPSMonitor()

    var body: some View {
        ZStack {
            // 演示用背景：深色 + 两团彩色辉光，玻璃才有可折射的层次
            Color(red: 0.04, green: 0.04, blue: 0.05).ignoresSafeArea()
            Circle()
                .fill(Color(red: 0.05, green: 0.45, blue: 0.95).opacity(0.45))
                .frame(width: 420, height: 420)
                .blur(radius: 90)
                .offset(x: -120, y: -260)
            Circle()
                .fill(Color(red: 0.65, green: 0.25, blue: 0.95).opacity(0.35))
                .frame(width: 380, height: 380)
                .blur(radius: 100)
                .offset(x: 140, y: 60)

            TabView(selection: $tab) {
                ButtonsPage().tag(0)
                ComponentsPage().tag(1)
                LiquidPage().tag(2)
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .ignoresSafeArea(edges: .bottom)

            VStack {
                Spacer()
                GlassNavBar(selected: $tab, items: [
                    ("square.grid.2x2.fill", "按钮"),
                    ("slider.horizontal.3", "组件"),
                    ("drop.fill", "液态")
                ])
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
            }
        }
        // 左上角常驻帧率
        .overlay(alignment: .topLeading) {
            FPSBadge(monitor: fps)
                .padding(.leading, 16)
                .padding(.top, 8)
        }
    }
}
