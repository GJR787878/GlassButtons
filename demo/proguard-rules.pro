# Compose / Kotlin 基础（官方 consumer rules 已覆盖大部分，这里补反射入口）
-keepattributes SourceFile,LineNumberTable

# kotlinx.serialization（COUI KMP 内部使用）
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.gjr.**$$serializer { *; }
-keepclassmembers class com.gjr.** {
    *** Companion;
}
-keepclasseswithmembers class com.gjr.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# COUI 主题用到的枚举/伴生对象
-keepclassmembers enum io.github.suqi8.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 保留入口 Activity 与 Compose 预览入口
-keep class com.gjr.glassbutton.demo.MainActivity { *; }
-keep class com.gjr.glassbutton.demo.SecondScreenActivity { *; }
-keep class com.gjr.liquid.component.** { *; }

-dontwarn org.jetbrains.annotations.**
-dontwarn kotlinx.serialization.**
