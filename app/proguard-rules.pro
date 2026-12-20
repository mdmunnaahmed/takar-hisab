# TakaFlow ProGuard / R8 Keep Rules for Data Models, Serialization & Room

-keep class com.example.data.backup.** { *; }
-keep class com.example.data.local.** { *; }
-keep class com.example.data.model.** { *; }
-keep class com.example.data.preferences.** { *; }
-keep class com.example.data.repository.DatabaseSnapshot { *; }

-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
