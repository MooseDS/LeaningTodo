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

# Kotlin Serialization
-keepattributes *Annotation*, Enums
-keepclassmembers class kotlinx.serialization.json.** { *; }

# Supabase 데이터 모델 보존 (패키지명에 맞게 수정 필요)
-keep class com.example.minitodo.data.model.** { *; }

# Ktor & OkHttp (Supabase 내부 통신 라이브러리)
-keepattributes Signature
-keepattributes InnerClasses