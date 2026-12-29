plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            implementation(projects.core.config)
            implementation(projects.common.logging)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.google.places)
            implementation(libs.play.services.location)
        }
        iosMain.dependencies {
            implementation(projects.common.http)
        }
    }
}
