plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.settings.core)
        }
    }
}
