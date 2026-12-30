import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    // skikoMain: code shared by iOS and web
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("skiko") {
                withIos()
                withWasmJs()
            }
        }
    }

    sourceSets {
        // mobileMain: code shared by Android and iOS
        val mobileMain = create("mobileMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.kmpMaps.compose)
            }
        }
        androidMain.get().dependsOn(mobileMain)
        iosMain.get().dependsOn(mobileMain)

        commonMain.dependencies {
            api(projects.common.navigation)
            api(projects.common.resources)
            implementation(projects.core.config)
            implementation(projects.core.domain)
            implementation(projects.core.managers)
            implementation(projects.core.network)
            implementation(projects.common.platform)

            api(libs.navigation.compose)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.compose.materialIconsExtended)
            implementation(libs.compose.uiBackhandler)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
            implementation(libs.compottie)
            implementation(libs.webview)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.coil.gif)
        }
        wasmJsMain.dependencies {
            implementation(libs.maplibre.compose)
        }
    }
}
