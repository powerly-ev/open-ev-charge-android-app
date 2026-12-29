plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.common.navigation)
            api(projects.common.resources)
            implementation(projects.core.domain)
            implementation(projects.core.network)
            implementation(projects.common.logging)

            api(libs.navigation.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.compose.materialIconsExtended)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
            implementation(libs.compottie)
            implementation(libs.webview)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
        }
    }
}
