plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.config)
            implementation(projects.common.resources)

            api(libs.kotlinx.coroutines.core)
            api(libs.ktor.client.core)
            api(libs.settings.core)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.google.places)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.play.services.location)
            implementation(libs.stripe.android)
            implementation(libs.stripe.cardScan)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
    }
}
