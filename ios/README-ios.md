# GlassDemo（iOS / SwiftUI）

GlassButtons 的 iOS 等效 demo：同一套玻璃视觉语言（统一 24pt 圆角、1pt 淡白描边、上实下透渐变、深色投影），三页演示胶囊按钮 / 单选卡片 / 液态表面，**左上角常驻帧率**。

## 目录

- `Sources/GlassDemoApp.swift` — 入口、背景辉光、导航栏装配
- `Sources/FPSOverlay.swift` — `CADisplayLink` 帧率监控 + 左上角小胶囊（>=55 绿 / >=40 黄 / 否则红）
- `Sources/GlassStyle.swift` — 玻璃外观（圆角/渐变/描边/投影）
- `Sources/Components.swift` — 胶囊按钮、导航栏（内缩滑动指示胶囊）、单选组、对话框
- `Sources/Pages.swift` — 三个演示页

## 本地出包（需 macOS + Xcode 15+）

```bash
brew install xcodegen
cd ios && xcodegen generate
open GlassDemo.xcodeproj   # 选你的开发者账号直接跑真机
```

未签名 ipa（侧载用，例：AltStore / Sideloadly 自签）：

```bash
xcodebuild -project GlassDemo.xcodeproj -scheme GlassDemo \
  -sdk iphoneos -configuration Release -derivedDataPath build \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO
mkdir -p out/Payload && cp -R build/Build/Products/Release-iphoneos/GlassDemo.app out/Payload/
cd out && zip -qry GlassDemo-unsigned.ipa Payload
```

`.github/workflows/ios.yml` 已经把上面这套跑在 `macos-14` 上，产物是 Artifact 里的 `GlassDemo-unsigned.ipa`。
