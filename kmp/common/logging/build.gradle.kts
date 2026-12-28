plugins {
    alias(libs.plugins.powerly.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.config)
        }
    }
}
