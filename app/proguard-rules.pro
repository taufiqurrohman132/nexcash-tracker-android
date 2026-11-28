# ===================================================================
# ProGuard / R8 Rules for Monic (NexCashApplication)
# ===================================================================

# Preserve source file & line numbers for crash reporting (Play Console Stacktraces)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Annotations, Signatures & InnerClasses
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature

# -------------------------------------------------------------------
# AndroidX & Jetpack Compose
# -------------------------------------------------------------------
-dontwarn androidx.compose.**

# -------------------------------------------------------------------
# Room Database
# -------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.TypeConverter *;
}
-keep class com.monic.app.core.datasource.local.model.** { *; }
-dontwarn androidx.room.paging.**

# -------------------------------------------------------------------
# KotlinX Serialization (Navigation 3 & DTOs)
# -------------------------------------------------------------------
-keepattributes *Annotation*,Descriptor
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,allowobfuscation,allowoptimization class * {
    @kotlinx.serialization.Serializable class *;
}
-keepclassmembers class com.monic.app.core.navigations.** { *; }
-dontnote kotlinx.serialization.SerializationKt

# -------------------------------------------------------------------
# Gson
# -------------------------------------------------------------------
-keepattributes Signature
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# -------------------------------------------------------------------
# Hilt / Dagger
# -------------------------------------------------------------------
-dontwarn dagger.hilt.**

# -------------------------------------------------------------------
# Third-Party Libraries (Vico, Coil, Telephoto, WorkManager)
# -------------------------------------------------------------------
-dontwarn com.patrykandpatrick.vico.**
-dontwarn me.saket.telephoto.**
-dontwarn coil.**
-dontwarn kotlinx.coroutines.**
-keep class androidx.work.** { *; }
