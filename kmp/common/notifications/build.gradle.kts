import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget

plugins {
    alias(libs.plugins.powerly.kmp.library)
    alias(libs.plugins.powerly.koin)
}

kotlin {
    targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        // packs the notification icon in androidMain/res
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.common.logging)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
        }
    }
}
