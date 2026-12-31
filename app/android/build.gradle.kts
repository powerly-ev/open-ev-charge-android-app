import com.powerly.appBuildName
import com.powerly.appId
import com.powerly.appVersionCode
import com.powerly.appVersionName
import com.powerly.mapsApiKey
import com.powerly.signingCredentials
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.powerly.koin)
}

// the Google services plugins need google-services.json. Without it the gms flavor has no Firebase
val hasFirebase = file("src/gms/google-services.json").isFile
if (hasFirebase && gradle.startParameter.taskNames.any { it.contains("gms", ignoreCase = true) }) {
    pluginManager.apply(libs.plugins.google.services.get().pluginId)
    pluginManager.apply(libs.plugins.firebase.crashlytics.get().pluginId)
}

val javaVersion = libs.versions.java.version.get()
val debugSigning = signingCredentials("DEBUG")
val releaseSigning = signingCredentials("RELEASE")

android {
    namespace = libs.versions.project.packageName.get()
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = appId
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
        manifestPlaceholders["PLACES_API_KEY"] = mapsApiKey
        // starts TestApp, which replaces the repositories and managers with fakes
        testInstrumentationRunner = "com.powerly.PowerlyTestRunner"
    }

    signingConfigs {
        debugSigning?.let { credentials ->
            getByName("debug") {
                storeFile = credentials.storeFile
                storePassword = credentials.storePassword
                keyAlias = credentials.keyAlias
                keyPassword = credentials.keyPassword
            }
        }
        releaseSigning?.let { credentials ->
            create("release") {
                storeFile = credentials.storeFile
                storePassword = credentials.storePassword
                keyAlias = credentials.keyAlias
                keyPassword = credentials.keyPassword
            }
        }
    }

    buildTypes {
        // test version
        debug {
            applicationIdSuffix = ".test"
            signingConfig = signingConfigs.getByName("debug")
        }
        // production version
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // falls back to the debug key when no release key is set
            signingConfig = signingConfigs.getByName(if (releaseSigning != null) "release" else "debug")
        }
        // debuggable and un-minified, on the production server
        create("preRelease") {
            initWith(getByName("release"))
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = true
            matchingFallbacks += "release"
        }
        // the version the benchmark module measures
        create("benchmark") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
        }
    }

    flavorDimensions += "services"
    productFlavors {
        create("default") {
            isDefault = true
            dimension = "services"
        }
        // google maps and places, firebase messaging and crashlytics
        create("gms") {
            dimension = "services"
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.toVersion(javaVersion)
        targetCompatibility = JavaVersion.toVersion(javaVersion)
    }

    buildFeatures {
        compose = true
    }

    packaging {
        jniLibs {
            // compresses the native files in the APK
            useLegacyPackaging = true
            // old 32-bit emulators
            excludes += "**/x86/*.so"
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            // duplicated in the libraries of the on-device tests
            excludes += "/META-INF/{LICENSE.md,LICENSE-notice.md}"
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { appBuildName(variant.name, it) }
        // Google Maps replaces MapLibre
        if (variant.flavorName == "gms" && mapsApiKey.isNotBlank()) {
            variant.packaging.jniLibs.excludes.add("**/libmaplibre-native-*.so")
        }
    }
    // the production app doesn't run on emulators
    onVariants(selector().withBuildType("release")) { variant ->
        variant.packaging.jniLibs.excludes.add("**/x86_64/*.so")
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(javaVersion)
    }
}

dependencies {
    implementation(projects.app.shared)
    implementation(projects.common.navigation)
    implementation(projects.common.platform)

    implementation(libs.androidx.activity.compose)
    implementation(libs.material)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // gms
    "gmsImplementation"(platform(libs.firebase.bom))
    "gmsImplementation"(libs.firebase.messaging)
    "gmsImplementation"(libs.firebase.crashlytics)
    "gmsImplementation"(projects.common.google)

    // on-device tests
    androidTestImplementation(projects.common.resources)
    androidTestImplementation(projects.core.domain)
    androidTestImplementation(projects.core.managers)
    androidTestImplementation(projects.feature.user)
    androidTestImplementation(libs.androidx.testJunit)
    androidTestImplementation(libs.androidx.testRunner)
    androidTestImplementation(libs.compose.components.resources)
    androidTestImplementation(libs.compose.uiTestJunit4)
    androidTestImplementation(libs.mockk.android)
}

// androidx.test.ext:junit needs a newer version than the app's test classpath allows
configurations.matching { it.name.contains("AndroidTest") }.configureEach {
    resolutionStrategy.force(
        "androidx.concurrent:concurrent-futures:1.2.0",
        "androidx.concurrent:concurrent-futures-ktx:1.2.0",
    )
}
