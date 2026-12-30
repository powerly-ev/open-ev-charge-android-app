plugins {
    alias(libs.plugins.powerly.kmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.main.account)
            implementation(projects.feature.main.home)
            implementation(projects.feature.main.orders)
            implementation(projects.feature.main.scan)
        }
    }
}
