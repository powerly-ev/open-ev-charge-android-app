import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.powerly.library
import com.powerly.libs
import com.powerly.moduleNamespace
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * `powerly.kmp.library` plus Compose Multiplatform.
 *
 * Files in `composeResources` are read through `<module namespace>.resources.Res`. Modules without that
 * folder get no `Res`.
 */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("powerly.kmp.library")
            pluginManager.apply("org.jetbrains.compose")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.getByType<ComposeExtension>().extensions.configure<ResourcesExtension> {
                packageOfResClass = "$moduleNamespace.resources"
                publicResClass = true
                generateResClass =
                    if (file("src/commonMain/composeResources").isDirectory) always else never
            }

            extensions.configure<KotlinMultiplatformExtension> {
                targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                    // packs composeResources into the Android app
                    androidResources { enable = true }
                }

                sourceSets.commonMain.dependencies {
                    implementation(libs.library("compose-runtime"))
                    implementation(libs.library("compose-foundation"))
                    implementation(libs.library("compose-material3"))
                    implementation(libs.library("compose-ui"))
                    implementation(libs.library("compose-components-resources"))
                    implementation(libs.library("compose-uiToolingPreview"))
                    implementation(libs.library("lifecycle-viewmodelCompose"))
                    implementation(libs.library("lifecycle-runtimeCompose"))
                }
            }

            // renders @Preview in the IDE
            dependencies.add("androidRuntimeClasspath", libs.library("compose-uiTooling"))
        }
    }
}
