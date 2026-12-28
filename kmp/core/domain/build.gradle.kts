plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // exposed by the repository and manager interfaces
            api(libs.kotlinx.coroutines.core)
            api(libs.paging.common)

            implementation(projects.common.platform)
            implementation(libs.kotlinx.datetime)
        }
    }
}
