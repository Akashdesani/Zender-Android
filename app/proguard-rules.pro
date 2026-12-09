-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class com.desani.zender.domain.model.** { *; }
-keep class com.desani.zender.database.entity.** { *; }
-dontwarn org.bouncycastle.**
