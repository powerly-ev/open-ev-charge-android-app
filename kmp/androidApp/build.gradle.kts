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

// the google services plugins need google-services.json, so they only run for the gms flavor
if (gradle.startParameter.taskNames.any { it.contains("gms", ignoreCase = true) }) {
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
    }

    flavorDimensions += "services"
    productFlavors {
        create("default") {
            isDefault = true
            dimension = "services"
        }
        // adds firebase messaging and crashlytics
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
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(javaVersion)
    }
}

dependencies {
    implementation(projects.shared)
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
}
