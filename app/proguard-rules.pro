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

# --- Pocket Git release rules ---
# Preserve source/line info in stack traces.
-keepattributes SourceFile,LineNumberTable

# JGit and JSch are used heavily via reflection / ServiceLoader
# (transports, SSH session factories); keep them intact for now.
-keep class org.eclipse.jgit.** { *; }
-keep class com.jcraft.jsch.** { *; }

# Legacy dialogs library (pre-AndroidX, jetified) uses reflection.
-keep class com.afollestad.materialdialogs.** { *; }

# Guard against R8 warnings for optional desktop-only dependencies
# referenced by JGit/JSch on Android.
-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn org.slf4j.**
-dontwarn org.apache.commons.**
-dontwarn com.jcraft.jsch.jce.**
-dontwarn org.ietf.jgss.**
-dontwarn org.eclipse.jgit.**