plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.domain)
            api(projects.common.location)
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.network)
            implementation(projects.common.logging)
            implementation(projects.common.notifications)
            implementation(projects.common.resources)

            implementation(libs.compose.components.resources)
            implementation(libs.ktor.client.websockets)
        }
    }
}
