plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.common.logging)
            implementation(projects.common.platform)
            implementation(projects.common.storage)
        }
        commonTest.dependencies {
            implementation(libs.settings.test)
        }
    }
}
