import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.powerly.kmp.compose)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    // the framework iosApp links
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
            // iosApp implements its StripeBridge
            export(projects.common.stripe)
        }
    }

    sourceSets {
        commonMain.dependencies {
            // core
            implementation(projects.core.config)
            implementation(projects.core.managers)

            // common
            api(projects.common.stripe)
            implementation(projects.common.logging)
            implementation(projects.common.ui)
        }
    }
}
