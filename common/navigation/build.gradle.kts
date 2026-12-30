plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(libs.navigation.compose)
            api(libs.kotlinx.coroutines.core)
        }
    }
}
