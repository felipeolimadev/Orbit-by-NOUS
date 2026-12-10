plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val nousPin = groovy.json.JsonSlurper().parse(rootProject.file("gradle/nous-design-system.lock.json")) as Map<*, *>
val nousVersion = nousPin["version"] as String

val isCi = providers.environmentVariable("GITHUB_ACTIONS").orNull == "true"
val runNumber = providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toLongOrNull()
val runAttempt = providers.environmentVariable("GITHUB_RUN_ATTEMPT").orNull?.toLongOrNull()
val buildSha = providers.environmentVariable("ORBIT_BUILD_SHA").orNull ?: "local"
val signingPath = providers.environmentVariable("NOUS_SIGNING_KEYSTORE_PATH").orNull
val signingPassword = providers.environmentVariable("NOUS_SIGNING_STORE_PASSWORD").orNull
val signingAlias = providers.environmentVariable("NOUS_SIGNING_KEY_ALIAS").orNull
val signingKeyPassword = providers.environmentVariable("NOUS_SIGNING_KEY_PASSWORD").orNull
val signingType = "PKCS12"
val signingEnabled = listOf(signingPath, signingPassword, signingAlias, signingKeyPassword).all { !it.isNullOrBlank() }
val signingRequired = isCi || gradle.startParameter.taskNames.any { it.substringAfterLast(':').let { name -> name.startsWith("assemble") || name.startsWith("bundle") || name.startsWith("install") || name.startsWith("package") || name == "build" } }
require(!signingRequired || signingEnabled) { "NOUS unified signing credentials required for APK builds" }
require(!signingEnabled || file(requireNotNull(signingPath)).isFile) { "NOUS signing keystore missing" }
val ciVersionCode = if (isCi) {
    require(runNumber != null && runNumber in 1L..2_099_999L && runAttempt != null && runAttempt in 1L..999L)
    require(buildSha.matches(Regex("[0-9a-f]{40}")))
    (requireNotNull(runNumber) * 1000 + requireNotNull(runAttempt)).toInt()
} else providers.gradleProperty("nousLocalVersionCode").orNull?.toInt() ?: 1
val buildLabel = if (isCi) "$runNumber.$runAttempt" else "local"
val ciVersionName = if (isCi) "1.0.0-ci.$buildLabel" else "1.0.0-local"
fun quoted(value: String): String {
    require(value.matches(Regex("[A-Za-z0-9._-]+")))
    return "\"" + value + "\""
}

android {
    namespace = "com.nous.customtabs"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.nous.customtabs.lab"
        minSdk = 31
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = ciVersionCode
        versionName = ciVersionName
        buildConfigField("String", "BUILD_COMMIT", quoted(buildSha))
        buildConfigField("String", "CI_BUILD", quoted(buildLabel))
        buildConfigField("String", "DESIGN_SYSTEM_VERSION", quoted(nousVersion))
        buildConfigField("String", "DESIGN_SYSTEM_COMMIT", quoted(nousPin["source_sha"] as String))

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    if (signingEnabled) {
        signingConfigs.create("orbitCi") {
            storeFile = file(requireNotNull(signingPath))
            storePassword = signingPassword
            keyPassword = signingKeyPassword
            keyAlias = signingAlias
            storeType = signingType
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (signingEnabled) signingConfig = signingConfigs.getByName("orbitCi")
        }
        debug {
            if (signingEnabled) signingConfig = signingConfigs.getByName("orbitCi")
            isDebuggable = true
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }


    buildFeatures {
        compose = true
        buildConfig = true
    }


    packaging {
        resources {
            excludes += "/META-INF/*"
        }
    }
}


dependencies {
    implementation("com.google.zxing:core:3.5.3") // Apache-2.0, offline QR encoding only
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Compose BOM - manages all Compose library versions
    implementation(platform(libs.androidx.compose.bom))

    // Material3
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // UI Tooling (debug only)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.tooling.preview)

    // Shared NOUS visual foundations and materials
    implementation("com.felipeserver.nous:designsystem:$nousVersion")

    // DataStore Preferences
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.datastore.preferences.core)

    // Browser / Custom Tabs
    implementation(libs.androidx.browser)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.ui.test.manifest)
    androidTestImplementation(libs.truth)
}
