# Koin
-keep class org.koin.** { *; }

# Google Places
-keep class com.google.android.libraries.places.** { *; }

# Removes Android logs from release builds
-assumenosideeffects class android.util.Log {
    public static *** *(...);
}
