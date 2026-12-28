import com.powerly.library
import com.powerly.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Setup of a feature module: Compose, Koin, serialization and navigation.
 *
 * Other project modules a feature uses are declared in its own build file.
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
                    implementation(project(":common:logging"))
                    implementation(libs.library("navigation-compose"))
                    implementation(libs.library("koin-compose"))
                    implementation(libs.library("koin-compose-viewmodel"))
                    implementation(libs.library("koin-compose-viewmodel-navigation"))
                }
            }
        }
    }
}
