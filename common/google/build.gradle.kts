plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
    alias(libs.plugins.powerly.serialization)
}

kotlin {
    applyDefaultHierarchyTemplate()

    sourceSets {
        // mobileMain: code shared by Android and iOS. The module is empty on web
        val mobileMain = create("mobileMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.kmpMaps.compose)
            }
        }
        androidMain.get().dependsOn(mobileMain)
        iosMain.get().dependsOn(mobileMain)

        commonMain.dependencies {
            implementation(projects.common.platform)
            implementation(projects.common.resources)
            implementation(projects.common.ui)
            implementation(projects.core.config)
            implementation(projects.core.domain)
        }
        androidMain.dependencies {
            implementation(libs.google.places)
        }
    }
}
