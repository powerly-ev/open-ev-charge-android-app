import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.powerly.kmp.feature)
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
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.managers)

            // common
            api(projects.common.stripe)
            implementation(projects.common.location)
            implementation(projects.common.notifications)
            implementation(projects.common.storage)

            // features
            implementation(projects.feature.main)
            implementation(projects.feature.main.account)
            implementation(projects.feature.main.home)
            implementation(projects.feature.main.orders)
            implementation(projects.feature.main.scan)
            implementation(projects.feature.payment)
            implementation(projects.feature.powerSource.charging)
            implementation(projects.feature.powerSource.details)
            implementation(projects.feature.splash)
            implementation(projects.feature.user)
            implementation(projects.feature.vehicles)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
    }
}
