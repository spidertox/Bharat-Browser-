# Add project specific ProGuard rules here.
# You can control the accessibility of applied ProGuard rules in proguard-rules.pro.

# Keep line numbers for crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Annotations and Signatures (needed for Retrofit, Gson, Room, Hilt)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Room Entities, DAOs, and Databases
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * {
    @androidx.room.ColumnInfo <fields>;
    @androidx.room.PrimaryKey <fields>;
}

# Retrofit & OkHttp
-keepattributes Exceptions
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.Platform$Java8

# Retrofit & Gson Models
-keep class com.bharat.browser.data.remote.** { *; }
-keep class com.bharat.browser.data.model.** { *; }
-keep class com.bharat.browser.domain.model.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Gson
-keep class com.google.gson.stream.** { *; }
-keep class com.google.gson.** { *; }

# WebView JavaScript Interface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.flow.**

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.net.ssl.**
