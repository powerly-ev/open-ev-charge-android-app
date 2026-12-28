plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            implementation(projects.core.config)
            implementation(projects.core.database)
            implementation(projects.common.http)
            implementation(projects.common.logging)
            implementation(projects.common.platform)

            api(libs.ktor.client.core)
            implementation(libs.ktor.serialization.json)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.client.logging)
        }
        commonTest.dependencies {
            implementation(projects.common.storage)
            implementation(libs.ktor.client.mock)
            implementation(libs.settings.test)
        }
    }
}
