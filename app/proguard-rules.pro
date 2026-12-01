# ===================================================================
# ProGuard / R8 Rules for Monic (NexCashApplication)
# ===================================================================

# Preserve source file & line numbers for crash reporting (Play Console Stacktraces)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Annotations, Signatures & InnerClasses
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature,RuntimeVisibleAnnotations,AnnotationDefault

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
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep the NAMES of all @Serializable classes (routes, arguments, DTOs).
# Navigation looks them up by fully qualified name via reflection.
-keepnames @kotlinx.serialization.Serializable class *

# Keep enums used as route arguments (e.g. TypeCategory)
-keep enum com.monic.app.** { *; }

# Keep navigation routes: names and members
-keep class com.monic.app.core.navigations.** { *; }

-dontnote kotlinx.serialization.SerializationKt

# -------------------------------------------------------------------
# Gson
# -------------------------------------------------------------------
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