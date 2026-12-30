import com.powerly.library
import com.powerly.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.koin.compiler.plugin.KoinGradleExtension

/** Koin and its compiler plugin, for shared modules and for the Android app. */
class KoinConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("io.insert-koin.compiler.plugin")

            // definitions are provided across modules, so a single module's graph is never complete
            extensions.configure<KoinGradleExtension> {
                compileSafety.set(false)
            }

            val bom = dependencies.platform(libs.library("koin-bom"))

            pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
                extensions.configure<KotlinMultiplatformExtension> {
                    sourceSets.commonMain.dependencies {
                        implementation(bom)
                        implementation(libs.library("koin-core"))
                        implementation(libs.library("koin-annotations"))
                    }
                }
            }

            pluginManager.withPlugin("com.android.application") {
                dependencies.add("implementation", bom)
                dependencies.add("implementation", libs.library("koin-core"))
                dependencies.add("implementation", libs.library("koin-annotations"))
                dependencies.add("implementation", libs.library("koin-android"))
            }
        }
    }
}
