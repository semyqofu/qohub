-keep class com.semyqofu.qohub.data.model.** { *; }
-keep class com.semyqofu.qohub.data.remote.DeviceCodeResponse { *; }
-keep class com.semyqofu.qohub.data.remote.AccessTokenResponse { *; }
-keep enum com.semyqofu.qohub.ui.theme.ThemeMode { *; }
-keep enum com.semyqofu.qohub.ui.theme.ThemePalette { *; }
-keep enum com.semyqofu.qohub.ui.i18n.AppLanguage { *; }
-keep enum com.semyqofu.qohub.ui.i18n.ResolvedLanguage { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers class * extends com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.TypeAdapter { *; }
