# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · **हिन्दी**

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

> Requires commit `355b98c` or later: earlier revisions call `ScrollState.animateScrollTo`, which crashes under R8 (`Float cannot be cast to kotlin.Unit`) when the rail scrolls the selected item into view.

Android / Jetpack Compose के लिए **लिक्विड ग्लास नेविगेशन** लाइब्रेरी: फ़ोन पर यह नीचे की बार है जो पीछे की सामग्री को रिफ़्रैक्ट करती है, टैबलेट और खुले फ़ोल्डेबल पर यह खुलने वाली साइड रेल बन जाती है। साथ में शुद्ध Java में ग्लास बटन का सेट भी है।

बार की ड्रॉइंग और एनिमेशन **[HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)** (Apache-2.0) से जैसे-के-तैसे पोर्ट किए गए हैं — कोई खुद का शेडर नहीं, कोई नया जेस्चर नहीं।

![अनुकूली नेविगेशन: फ़ोन / फ़ोल्डेबल / टैबलेट](docs/images/adaptive-navigation.png)

## विशेषताएँ

- **नीचे की बार** `FloatingBottomBar`: ग्लास प्लेट + बड़ा करने वाला रिफ़्रैक्टिंग कैप्सूल + स्प्रिंग के साथ ड्रैग + डिवाइस झुकाव पर हाइलाइट, COUI के backdrop / AGSL शेडर पर
- **टैबलेट और फ़ोल्डेबल रेल** `LiquidNavigationRail`: एक बटन संकरी रेल (आइकन ऊपर, टेक्स्ट नीचे) और चौड़ी रेल (आइकन बाएँ, टेक्स्ट दाएँ) के बीच बदलता है; चौड़ाई और सभी निर्देशांक रैखिक रूप से इंटरपोलेट होते हैं
- **अनुकूली पहचान** `rememberIsWideScreenLayout()`: विंडो चौड़ाई ≥ 600dp, खुला फ़ोल्डेबल (`FoldingFeature` FLAT / HALF_OPENED) या `smallestScreenWidthDp ≥ 600dp` — कोई एक मिलने पर रेल
- **कितने भी टैब**: 3 / 4 / 5 / N आइटम चौड़ाई बराबर बाँटते हैं, बशर्ते `tabsCount` असली आइटम संख्या के बराबर हो; `rememberBottomBarItemWidth()` हर आइटम की चौड़ाई निकालता है
- **शुद्ध Java कंपोनेंट**: `:glassbutton` में ग्लास कैप्सूल बटन, रेडियो, डायलॉग और नेविगेशन बार — androidx और Compose के बिना
- **डेमो ऐप** `Glass UI Demo`: तीन पेज, 8 भाषाएँ (डिफ़ॉल्ट अंग्रेज़ी), 3 / 4 / 5 टैब का तुरंत स्विच

## मॉड्यूल

![मॉड्यूल निर्भरताएँ](docs/images/modules.png)

| मॉड्यूल | सामग्री | निर्भर |
| --- | --- | --- |
| `:glassbutton` | शुद्ध Java ग्लास व्यू (`GlassCapsuleButton` / `GlassRadioButton` / `GlassNavBar` / `GlassDialog`) | कुछ नहीं, androidx रहित |
| `:liquid-compose` | `FloatingBottomBar`, `LiquidNavigationRail`, `rememberIsWideScreenLayout()`, `rememberBottomBarItemWidth()` | COUI 2.1.0, Compose, androidx.window |
| `:sample` | **Glass UI Demo**, इस README का संदर्भ ऐप | `:liquid-compose` |

टूलचेन: AGP 8.13.2 / Gradle 8.14.3 / compileSdk 37 / Kotlin 2.4.10 / Compose Multiplatform 1.11.1.
`:glassbutton` minSdk 26; `:liquid-compose` and `:sample` minSdk 33 (COUI और `RuntimeShader` की निचली सीमा)।

## तुरंत शुरू करें

लाइब्रेरी Maven पर नहीं है — मॉड्यूल शामिल करें:

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

### फ़ोन: लिक्विड ग्लास नीचे की बार

```kotlin
val scheme = COUITheme.colorScheme
val backdrop = rememberLayerBackdrop {
    drawRect(scheme.background)   // प्लेट जो रंग सैंपल करती है
    drawContent()                 // पेज सामग्री backdrop में जाती है
}

Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)      // ज़रूरी, वरना रिफ़्रैक्ट करने को कुछ नहीं
            .verticalScroll(rememberScrollState()),
    ) { /* पेज सामग्री */ }

    FloatingBottomBar(
        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, bottom = 16.dp),
        selectedIndex = selected,
        onSelected = { selected = it },
        backdrop = backdrop,
        tabsCount = tabs.size,            // आइटम संख्या के बराबर होना चाहिए
        isBlurEnabled = true,
    ) {
        tabs.forEachIndexed { index, tab ->
            FloatingBottomBarItem(
                modifier = Modifier.defaultMinSize(minWidth = rememberBottomBarItemWidth(tabs.size)),
                selected = selected == index,
                onClick = { selected = index },
            ) {
                val color = LocalContentColor.current   // COUI का CompositionLocal, Material वाला काम नहीं करता
                Icon(tab.icon, null, Modifier.size(22.dp), tint = color)
                Text(tab.label, fontSize = 11.sp, maxLines = 1, softWrap = false, color = color)
            }
        }
    }
}
```

### टैबलेट / फ़ोल्डेबल: खुलने वाली रेल

```kotlin
var expanded by rememberSaveable { mutableStateOf(false) }

LiquidNavigationRail(
    items = tabs.map { LiquidNavItem(it.icon, it.label) },
    selectedIndex = selected,
    onSelected = { selected = it },
    expanded = expanded,
    onExpandedChange = { expanded = it },
)
```

### अनुकूली: एक ही टैब सूची

```kotlin
if (rememberIsWideScreenLayout()) {
    Row(Modifier.fillMaxSize()) {
        LiquidNavigationRail(/* ऊपर जैसा */)
        Content(Modifier.weight(1f))
    }
} else {
    Box(Modifier.fillMaxSize()) {
        Content(Modifier.layerBackdrop(backdrop))
        FloatingBottomBar(/* ऊपर जैसा */)
    }
}
```

## पैरामीटर

### `FloatingBottomBar`

| पैरामीटर | प्रकार | विवरण |
| --- | --- | --- |
| `selectedIndex` | `Int` | मौजूदा आइटम, `0..tabsCount-1` में सीमित |
| `onSelected` | `(Int) -> Unit` | टैप और ड्रैग खत्म होने पर |
| `backdrop` | `Backdrop` | `rememberLayerBackdrop { ... }`, पेज सामग्री सैंपल स्रोत |
| `tabsCount` | `Int` | **आइटम संख्या के बराबर होना चाहिए**; कैप्सूल चौड़ाई और ड्रैग रेंज तय करता है, बदलने पर `key(tabsCount)` जेस्चर फिर बनाता है |
| `modifier` | `Modifier` | स्थिति और बाहरी मार्जिन |
| `isBlurEnabled` | `Boolean` | `false` पर ठोस कैप्सूल, बिना सैंपलिंग |

### `LiquidNavigationRail`

| पैरामीटर | डिफ़ॉल्ट | विवरण |
| --- | --- | --- |
| `items` | — | `List<LiquidNavItem>`, कोई भी संख्या |
| `selectedIndex` / `onSelected` | — | चयन और क्लिक कॉलबैक |
| `expanded` / `onExpandedChange` | — | खुली स्थिति और ऊपरी बटन |
| `collapsedWidth` | `78.dp` | सिकुड़ी चौड़ाई |
| `expandedWidth` | `178.dp` | खुली चौड़ाई |
| `itemHeight` | `64.dp` | आइटम ऊँचाई |
| `animationDurationMillis` | `280` | एनिमेशन अवधि, `LinearEasing` |
| `showDivider` | `true` | दाएँ 1dp विभाजक |

### सहायक फ़ंक्शन

| फ़ंक्शन | विवरण |
| --- | --- |
| `rememberIsWideScreenLayout()` | चौड़ा नेविगेशन चाहिए या नहीं (600dp / `FoldingFeature` / sw600dp) |
| `rememberBottomBarItemWidth(tabsCount, …)` | सुझाई चौड़ाई = `(विंडो चौड़ाई - 20dp - 8dp) / tabsCount`, 48dp से कम नहीं |

## डिज़ाइन विवरण

![बार की ज्यामिति](docs/images/bottom-bar-metrics.png)

- प्लेट की चौड़ाई आइटमों की चौड़ाई का योग है (`Modifier.width(IntrinsicSize.Min)`), यह स्क्रीन तक **नहीं** खिंचती; चौड़ाई `rememberBottomBarItemWidth()` या अपने हिसाब से पूरी करें
- कैप्सूल चौड़ाई = `(प्लेट चौड़ाई - 8dp) / tabsCount`; रेंज `0..tabsCount-1`; छोड़ने पर `round()` से स्नैप
- बार ऊँचाई 64dp, भीतरी पैडिंग 4dp, प्लेट और कैप्सूल दोनों `CircleShape`

![रेल खुलना](docs/images/rail-expand.png)

- चौड़ाई 78dp → 178dp; आइकन 16dp से, टेक्स्ट 48dp से, रैखिक इंटरपोलेशन — टेक्स्ट फ़ेड नहीं, खिसकता है
- सिकुड़ा: आइकन बीच में, टेक्स्ट नीचे। खुला: दोनों साथ
- प्रगति `animateFloatAsState(LinearEasing)` से चलती है, सिर्फ़ ड्रॉ परत बदलती है

## Java ग्लास कंपोनेंट (`:glassbutton`)

Compose रहित व्यू सेट; दृश्य स्थिरांक `GlassButtonDrawable.java` के ऊपर हैं:

- `GlassCapsuleButton`: कैप्सूल बटन, सामान्य / चयनित / दबी हुई तीन ग्लास परतें
- `GlassRadioButton` / `GlassNavBar` / `GlassDialog`: रेडियो, नीचे की नेविगेशन, ग्लास डायलॉग

## Glass UI Demo (`:sample`)

सिर्फ़ सार्वजनिक API पर शून्य से लिखा संदर्भ ऐप। तीन पेज (टैब 1–3): 3 / 4 / 5 टैब, तीन स्विच, पाँच विकल्पों वाला डायलॉग जो चयन लौटाता है, पूर्ण-स्क्रीन दूसरा पेज, भाषा बटन चक्र **English → 简体中文 → Русский → Français → Deutsch → Español → Português → हिन्दी** (डिफ़ॉल्ट अंग्रेज़ी), रेडियो समूह, प्रतिशत और पूर्वावलोकन वाला अपारदर्शिता स्लाइडर, टेक्स्ट इनपुट और रंग चयनकर्ता। पेज 2: 20 स्विच और संस्करण पंक्ति; पेज 3: 10 विवरण और पूरी चौड़ाई के स्विच।

```bash
./gradlew :sample:assembleDebug     # डीबग
./gradlew :sample:assembleRelease   # R8 बिल्ड, लगभग 2.1 MB
```

JDK 17 + Android SDK 37 काफ़ी है, `local.properties` में `sdk.dir` लिखें।

## संस्करण और लाइसेंस

मौजूदा संस्करण **1.0.0** (`versionCode 1`), बदलाव [CHANGELOG.md](CHANGELOG.md) में।

बार और लिक्विड ग्लास [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) (Apache-2.0) से हैं, ब्लर और शेडर `io.github.suqi8.coui.kmp` (COUI) से। यह प्रोजेक्ट भी Apache-2.0 के अंतर्गत है।
