# --- SQLCipher (Database Encryption) ---
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.** { *; }
-dontwarn net.sqlcipher.**

# --- Google Tink (Secure Preferences/Encryption) ---
-keep class com.google.crypto.tink.** { *; }
-keep class com.google.crypto.tink.subtle.** { *; }
-dontwarn com.google.crypto.tink.**

# --- Room Database ---
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# --- Kotlin Serialization & Ktor (Supabase) ---
-keepattributes Signature, *Annotation*, InnerClasses
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# --- Retrofit / OkHttp ---
-keep @retrofit2.http.* interface * { *; }
-dontwarn okio.**
-dontwarn javax.annotation.**

# --- Stream Chat (Penting karena kamu pakai Stream) ---
-keep class io.getstream.chat.android.** { *; }
-keep class com.getstream.** { *; }

# --- Hilt (Dependency Injection) ---
-keep class * extends java.lang.annotation.Annotation { *; }
-keep interface dagger.hilt.InstallIn { *; }