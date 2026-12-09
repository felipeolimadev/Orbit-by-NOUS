# ProGuard rules for NOUS-Orbit

# Keep the application class
-keep class com.nous.customtabs.NousApplication { *; }

# Keep RedirectActivity (referenced in manifest)
-keep class com.nous.customtabs.RedirectActivity { *; }

# Keep data classes used with DataStore/Parcelize
-keep class com.nous.customtabs.BrowserInfo { *; }

# Keep PreferencesRepository
-keep class com.nous.customtabs.PreferencesRepository { *; }

# Keep UrlCleaner
-keep class com.nous.customtabs.UrlCleaner { *; }

# Keep BrowserRepository
-keep class com.nous.customtabs.BrowserRepository { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep RxJava3
-keep class io.reactivex.rxjava3.** { *; }

# Keep AndroidX libraries
-keep class androidx.** { *; }

# Keep Material3
-keep class com.google.android.material.** { *; }

# Keep Haze library
-keep class dev.chrisbanes.haze.** { *; }

# Keep Custom Tabs
-keep class androidx.browser.customtabs.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }