plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.config)
            implementation(projects.common.logging)
            implementation(projects.common.resources)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.stripe.android)
            implementation(libs.stripe.cardScan)
        }
    }
}
