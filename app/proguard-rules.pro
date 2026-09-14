# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile


# Menjaga agar fungsi Composable tidak hilang atau rusak saat optimasi
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
    @androidx.compose.runtime.ReadOnlyComposable *;
}

# Hilt / Dagger (Penting agar Dependency Injection tidak error)
-keep class * extends java.lang.annotation.Annotation { *; }
-keep interface dagger.hilt.InstallIn { *; }
-keep class **_HiltComponents* { *; }

# Firebase & Push Notifications (Tassty pakai FCM kan?)
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Lottie (Jika ada animasi loading)
-keep class com.airbnb.lottie.** { *; }

# Coil (Untuk loading gambar menu makanan)
-keep class coil.** { *; }
-dontwarn coil.**

# Supaya kalau ada crash, Logcat masih kasih tahu nomor baris kodenya
-keepattributes SourceFile,LineNumberTable