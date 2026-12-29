plugins {
    alias(libs.plugins.powerly.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.managers)
            implementation(projects.feature.powerSource.details)
        }
    }
}
