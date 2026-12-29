plugins {
    alias(libs.plugins.powerly.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.powerSource.charging)
            implementation(libs.paging.compose)
        }
    }
}
