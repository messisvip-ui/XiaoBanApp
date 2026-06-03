# 小伴 App ProGuard 规则
# ================================================

# --- Kotlin ---
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# --- Retrofit + Gson ---
-keepattributes Signature
-keepattributes Exceptions
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class com.xiaoban.app.remote.dto.** { *; }
-keep class com.xiaoban.app.remote.dto.Message { *; }
-keep class com.xiaoban.app.remote.dto.ChatRequest { *; }
-keep class com.xiaoban.app.remote.dto.ChatResponse { *; }
-keep class com.xiaoban.app.remote.dto.StreamChunk { *; }

# --- Room ---
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# --- Hilt ---
-dontwarn dagger.**

# --- Compose ---
-dontwarn androidx.compose.**

# --- Lottie ---
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }

# --- 保留 Domain 模型（Gson 序列化需要） ---
-keep class com.xiaoban.app.domain.model.** { *; }
