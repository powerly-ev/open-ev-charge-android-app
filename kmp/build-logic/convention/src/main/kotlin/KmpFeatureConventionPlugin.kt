import com.powerly.library
import com.powerly.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Setup of a feature module: Compose, Koin, serialization, navigation, and the project modules every
 * feature uses.
 *
 * Other project modules are declared in the feature's own build file.
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("powerly.kmp.compose")
            pluginManager.apply("powerly.koin")
            pluginManager.apply("powerly.serialization")

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets.commonMain.dependencies {
                    implementation(project(":core:config"))
                    implementation(project(":core:domain"))
                    implementation(project(":core:network"))
                    implementation(project(":common:platform"))
                    implementation(project(":common:ui"))
                    implementation(libs.library("navigation-compose"))
                    implementation(libs.library("koin-compose"))
                    implementation(libs.library("koin-compose-viewmodel"))
                    implementation(libs.library("koin-compose-viewmodel-navigation"))
                }
            }
        }
    }
}
