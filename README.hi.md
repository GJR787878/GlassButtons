# GlassButtons

[English](README.md) · [简体中文](README.zh-CN.md) · [Русский](README.ru.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Português](README.pt.md) · **हिन्दी**

[![Build](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml/badge.svg)](https://github.com/GJR787878/GlassButtons/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

Android / Jetpack Compose के लिए **लिक्विड-ग्लास नेविगेशन लाइब्रेरी**। फ़ोन पर नेविगेशन एक निचली बार है जो अपने पीछे के पेज को रिफ़्रैक्ट करती है; टैबलेट और खुले फ़ोल्डेबल पर वही आइटम सूची एक खुलने वाली साइड रेल बन जाती है। Compose न इस्तेमाल करने वाले प्रोजेक्ट्स के लिए शुद्ध Java में ग्लास बटन का सेट भी साथ आता है।

प्लेट, ज़ूम करने वाला कैप्सूल और ड्रैग जेस्चर **जैसे हैं वैसे ही [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) से पोर्ट किए गए हैं** (Apache-2.0); ब्लर, बैकड्रॉप और AGSL शेडर [COUI](https://github.com/suqi8/coui) (`io.github.suqi8.coui.kmp`) से आते हैं। न कोई खुद का शेडर, न जेस्चर दोबारा लिखा गया।

![अनुकूली नेविगेशन: फ़ोन / फ़ोल्डेबल / टैबलेट](docs/images/adaptive-navigation.png)

## अंदर क्या है

- **`FloatingBottomBar`** — फ़ोन की बार: ग्लास प्लेट, नीचे के कंटेंट को बड़ा कर रिफ़्रैक्ट करने वाला कैप्सूल, स्प्रिंग-बैक के साथ ड्रैग, डिवाइस झुकाव पर चलने वाली चमक। 3 / 4 / 5 / N आइटम चौड़ाई अपने आप बाँट लेते हैं।
- **`LiquidNavigationRail`** — टैबलेट और फ़ोल्डेबल की रेल: एक बटन संकरी (आइकन ऊपर, लेबल नीचे) और चौड़ी (आइकन बगल में) के बीच बदलता है, हर कोऑर्डिनेट इंटरपोलेट होता है इसलिए लेबल फीका नहीं होता, खिसकता है। RTL में मिरर, स्प्रिंग बीच में रोकी जा सकती है।
- **`rememberIsWideScreenLayout()`** — एक कॉल तय करती है बार या रेल: विंडो ≥ 600dp, खुला `FoldingFeature`, या `smallestScreenWidthDp ≥ 600dp`।
- **16 और कंपोनेंट** — बैज (डॉट / संख्या / टेक्स्ट), तीन अवस्थाओं वाला ग्लास बटन (सामान्य, बंद, लोडिंग), इनलाइन संदेश, स्नैकबार, कार्ड, सूची पंक्ति, स्विच, सेगमेंटेड कंट्रोल, सर्च फ़ील्ड, टॉप बार, बॉटम शीट, डायलॉग।
- **`GlassTheme` + `GlassTokens`** — सारे आकार, अवधि, पारदर्शिता और बॉर्डर एक बदले जा सकने वाले टोकन सेट में, हल्के और गहरे के अलग डिफ़ॉल्ट के साथ। एक जगह बदलें, पूरा ट्री बदल जाता है।
- **`:glassbutton`** — वही ग्लास रूप बिना androidx और Compose के: शुद्ध Java `View`, minSdk 26।
- **Glass UI Demo** — केवल सार्वजनिक API पर लिखा संदर्भ ऐप, 8 भाषाओं में, और इस रेपो की हर स्क्रीनशॉट की जाँच का मैदान।

## आवश्यकताएँ

| मद | मान |
| --- | --- |
| minSdk | 33 (`:liquid-compose`, AGSL `RuntimeShader` की न्यूनतम सीमा); `:glassbutton` के लिए 26 |
| compileSdk / targetSdk | 37 |
| JDK / jvmTarget | 17 |
| Kotlin / Compose कंपाइलर प्लगइन | 2.4.10 |
| Compose Multiplatform | 1.11.1 (Android पर androidx compose 1.11.2 में हल होता है) |
| AGP / Gradle | 8.13.2 / 8.14.3 |
| होस्ट प्रोजेक्ट | `android.useAndroidX=true`, और ट्री `COUITheme` के अंदर होना चाहिए |

## इंस्टॉल

तीन तरीके, आज की जाँच के स्तर के क्रम में।

**1. सोर्स (अभी काम करता है)**

```groovy
// settings.gradle
include ':liquid-compose'
```

```groovy
// app/build.gradle
implementation project(':liquid-compose')
```

**2. लोकल Maven (हर CI रन में जाँचा जाता है)**

```bash
./gradlew :liquid-compose:publishToMavenLocal
```

```kotlin
implementation("com.github.GJR787878:liquid-compose:1.0.0")
```

**3. JitPack कोऑर्डिनेट (कॉन्फ़िगर है, वहाँ अभी बिल्ड नहीं हुआ)**

पब्लिकेशन JitPack शैली में सेट है (`com.github.GJR787878:liquid-compose`, sources jar सहित)। `compileSdk 37` JitPack की बिल्ड इमेज के SDK से आगे हो सकता है, इसलिए इसे "पब्लिश के लिए तैयार" मानें, "पब्लिश्ड" नहीं: JitPack या अपने रेपो पर भेजें, आर्टिफ़ैक्ट पहले से सही हैं।

आइकन लाइब्रेरी की `api` डिपेंडेंसी में **नहीं** हैं — `LiquidNavItem` `ImageVector` लेता है, इसलिए `androidx.compose.material:material-icons-core` या अपने आइकन जोड़ें।

## मॉड्यूल

![मॉड्यूल निर्भरता](docs/images/modules.png)

| मॉड्यूल | सामग्री | निर्भर |
| --- | --- | --- |
| `:glassbutton` | शुद्ध Java व्यू: `GlassCapsuleButton`, `GlassRadioButton`, `GlassNavBar`, `GlassDialog` | कुछ नहीं, androidx रहित |
| `:liquid-compose` | लाइब्रेरी: नेविगेशन, 16 कंपोनेंट, थीम टोकन, विंडो हेल्पर | COUI 2.1.0, Compose 1.11.1, androidx.window |
| `:sample` | **Glass UI Demo**, संदर्भ ऐप | `:liquid-compose` |

## दस्तावेज़

- **[प्रोजेक्ट अवलोकन](docs/overview.en.md)** — किसलिए है, क्या जानबूझकर नहीं करता, कैसे बना है (अंग्रेज़ी)।
- **[UI प्रकार के अनुसार कंपोनेंट](docs/components.md)** — जो बनाना है उससे शुरू करें, हर प्रविष्टि में न्यूनतम कॉल (चीनी)।
- **[API संदर्भ](docs/api.md)** — हर सार्वजनिक सिंबल और पैरामीटर का अर्थ (चीनी)।
- **[इंटीग्रेशन](docs/integration.md)** — कोऑर्डिनेट, होस्ट आवश्यकताएँ, कंज़्यूमर जाँच कैसे चलाएँ (चीनी)।
- **[AGENTS.md](AGENTS.md)** — रेपो नक्शा और AI एजेंट के लिए इनवेरिएंट (अंग्रेज़ी)।

विस्तृत संदर्भ अभी चीनी में हैं; README बहुभाषी प्रवेश द्वार हैं।

## उदाहरण

```kotlin
val tabs = listOf(
    LiquidNavItem(Icons.Filled.Home, label = "होम"),
    LiquidNavItem(Icons.Filled.Star, label = "पसंदीदा"),
)

COUITheme(colors = if (dark) darkColorScheme() else lightColorScheme()) {
    GlassTheme {
        if (rememberIsWideScreenLayout()) {
            LiquidNavigationRail(
                items = tabs,
                selectedIndex = selected,
                onSelected = { selected = it },
                expanded = expanded,
                onExpandedChange = { expanded = it },
            )
        } else {
            FloatingBottomBar(
                selectedIndex = selected,
                onSelected = { selected = it },
                backdrop = backdrop,
                tabsCount = tabs.size,          // आइटम की संख्या के बराबर होना चाहिए
            ) { /* हर टैब के लिए एक FloatingBottomBarItem */ }
        }
    }
}
```

बाकी सब — बैज, बटन, डायलॉग, शीट, संदेश — एक ही composable कॉल है; देखें [कैटलॉग](docs/components.md)।

## डिज़ाइन नोट्स

![बार की ज्यामिति](docs/images/bottom-bar-metrics.png)

- प्लेट ठीक अपने आइटम जितनी चौड़ी होती है (`IntrinsicSize.Min`), स्क्रीन तक नहीं फैलती; चौड़ाई `rememberBottomBarItemWidth()` से दें।
- कैप्सूल चौड़ाई `(प्लेट चौड़ाई - 8dp) / tabsCount`, ड्रैग रेंज `0..tabsCount-1`, छोड़ने पर `round()` पर स्नैप। ऊँचाई 64dp, भीतरी पैडिंग 4dp, दोनों आकृतियाँ `CircleShape`।

![रेल का खुलना](docs/images/rail-expand.png)

- रेल 78dp → 178dp, आइकन 16dp से, लेबल 48dp से, सब रैखिक इंटरपोलेशन; प्रगति एक `animateFloatAsState` चलाता है, सिर्फ़ ड्रॉ परत बदलती है।
- हल्का और गहरा फ़िल्टर नहीं है। `GlassTokensLight` पतला गहरा बॉर्डर और अधिक घना सेकंडरी टेक्स्ट रखता है: गहरे में सही दिखने वाला "सफ़ेद काँच सफ़ेद पेज पर" हल्के में गायब हो जाता है।

## डेमो

`:sample` केवल सार्वजनिक API इस्तेमाल करता है और स्वीकृति का मैदान है: तीन पेज, 3 / 4 / 5 टैब तुरंत पुनर्लेआउट के साथ, सारे कंपोनेंट, भाषा बटन English → 简体中文 → Русский → … (डिफ़ॉल्ट अंग्रेज़ी) और एक इन-ऐप डिबग पैनल (बैज, आइटम संख्या, हैप्टिक, हल्का थीम, RTL पूर्वावलोकन)।

```bash
./gradlew :sample:assembleDebug
./gradlew :sample:assembleRelease   # R8 बिल्ड, लगभग 2.2 MB
```

JDK 17 और Android SDK 37 पर्याप्त हैं; `local.properties` में `sdk.dir` लिखें। हस्ताक्षरित बिल्ड [Releases](https://github.com/GJR787878/GlassButtons/releases) में लगी है।

## सत्यापन

- **CI** (`.github/workflows/build.yml`) हर push पर: R8 के साथ `:sample:assembleRelease`, और एक "कंज़्यूमर" जॉब जो लाइब्रेरी को लोकल Maven में पब्लिश करके उस AAR के विरुद्ध अलग प्रोजेक्ट कंपाइल करता है।
- **कंज़्यूमर जाँच** (`tools/consumer-smoke`): "मेरे यहाँ बनता है" का मतलब "कोई निर्भर कर सकेगा" नहीं होता। यह छूटी ट्रांज़िटिव डिपेंडेंसी, टूटे API सिग्नेचर और `android.useAndroidX` जैसी होस्ट शर्तें पकड़ती है।
- **API सतह** (`tools/api_surface.py`): 47 सार्वजनिक सिंबल, संख्या `AGENTS.md` से मिलाई जाती है।

## दायरा

जो यह प्रोजेक्ट जानबूझकर नहीं करता:

- Maven Central पर नहीं है, JitPack ने अभी बिल्ड नहीं किया — देखें [इंस्टॉल](#इंस्टॉल)।
- विस्तृत संदर्भ केवल चीनी में।
- instrumentation या स्क्रीनशॉट टेस्ट नहीं हैं; जेस्चर, TalkBack क्रम और 2.0× फ़ॉन्ट डिवाइस पर हाथ से जाँचे जाते हैं।
- minSdk 33 कठोर सीमा है: AGSL के बिना काँच पारभासी सतह बन जाता है, इसलिए पुराने डिवाइस को सपाट रूप मिलता है, गलत दिखने वाला नहीं।

## लाइसेंस

Apache-2.0। बार और लिक्विड-ग्लास रेंडरिंग [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket) से व्युत्पन्न; ब्लर, बैकड्रॉप और शेडर COUI देता है। देखें [LICENSE](LICENSE)।
