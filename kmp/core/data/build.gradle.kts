plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.core.network)
            implementation(projects.core.database)
            implementation(projects.common.logging)
            implementation(projects.common.platform)
        }
        commonTest.dependencies {
            implementation(projects.common.storage)
            implementation(libs.ktor.client.mock)
            implementation(libs.settings.test)
        }
    }
}
