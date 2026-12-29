plugins {
    alias(libs.plugins.powerly.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
            implementation(libs.kotlinx.datetime)
        }
    }
}
