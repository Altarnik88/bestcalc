# Keep metadata R8 needs for Kotlin, Room, Compose, and coroutines.
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault
-keepattributes *Annotation*

-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}
-keep class kotlin.reflect.** { *; }
-dontwarn kotlin.reflect.**

# Jetpack Compose: compiler lambdas and snapshot state used at runtime.
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.runtime.internal.** { *; }
-keep class androidx.compose.runtime.snapshots.** { *; }
-keepclassmembers class androidx.compose.runtime.SnapshotMutableStateImpl {
    synthetic <methods>;
}
-dontwarn androidx.compose.**

# Kotlin coroutines (volatile continuation fields + service loaders).
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class kotlinx.coroutines.** { *; }
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepclassmembers class kotlin.coroutines.SafeContinuation {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**
-dontwarn java.lang.instrument.ClassFileTransformer
-dontwarn sun.misc.SignalHandler

# Room: entity / dao / _Impl / Database resolved by name at runtime.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class **_Impl { *; }
-keep class **_Impl$* { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class com.altarnik88.calculator.data.local.HistoryEntity { *; }
-keep class com.altarnik88.calculator.data.local.HistoryDao { *; }
-keep class com.altarnik88.calculator.data.local.HistoryDao_Impl { *; }
-keep class com.altarnik88.calculator.data.local.CalculatorDatabase { *; }
-keep class com.altarnik88.calculator.data.local.CalculatorDatabase_Impl { *; }
-dontwarn androidx.room.paging.**

# DataStore Preferences (protobuf lite field names).
-keep class androidx.datastore.** { *; }
-keep class androidx.datastore.preferences.** { *; }
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
-dontwarn androidx.datastore.preferences.protobuf.**
-dontwarn com.google.protobuf.**

# Engine JVM module: public evaluate/preview/formatNumber API and error codes.
-keep class com.altarnik88.calculator.engine.** { *; }

# ThemeMode.name is persisted in DataStore; keep enum constant names.
-keepclassmembers enum com.altarnik88.calculator.data.ThemeMode { *; }
-keepclassmembers enum com.altarnik88.calculator.engine.AngleUnit { *; }

# ViewModel factory constructs this class by Class<*>.
-keep class com.altarnik88.calculator.ui.calculator.CalculatorViewModel { *; }
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
