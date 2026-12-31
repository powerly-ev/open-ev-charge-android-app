import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.powerly.kmp.feature)
}

// the iosApp-Google target of app/ios builds with -PiosGoogle=true
val iosGoogle = providers.gradleProperty("iosGoogle").orNull.toBoolean()

kotlin {
    // the framework app/ios links
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
            // app/ios implements its StripeBridge
            export(projects.common.platform)
        }
    }

    sourceSets {
        commonMain.dependencies {
            // core
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.managers)

            // common
            api(projects.common.navigation)
            api(projects.common.platform)
            // PowerlyApp gives its nav controller to the apps
            api(libs.navigation.compose)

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
        iosMain.configure {
            kotlin.srcDir(if (iosGoogle) "src/iosGoogle/kotlin" else "src/iosDefault/kotlin")
            dependencies {
                if (iosGoogle) implementation(projects.common.google)
            }
        }
    }
}
