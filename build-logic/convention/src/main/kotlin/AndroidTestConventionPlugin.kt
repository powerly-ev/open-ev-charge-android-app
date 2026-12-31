import com.android.build.api.dsl.TestExtension
import com.powerly.libs
import com.powerly.version
import com.powerly.versionInt
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** A module that tests the installed Android app, with the flavors of `app:android`. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.test")

            extensions.configure<TestExtension> {
                compileSdk {
                    version = release(libs.versionInt("android-compileSdk")) {
                        minorApiLevel = libs.versionInt("android-compileSdkMinor")
                    }
                }
                defaultConfig {
                    minSdk = libs.versionInt("android-minSdk")
                    targetSdk = libs.versionInt("android-targetSdk")
                }
                compileOptions {
                    val javaVersion = JavaVersion.toVersion(libs.version("java-version"))
                    sourceCompatibility = javaVersion
                    targetCompatibility = javaVersion
                }
                flavorDimensions += "services"
                productFlavors {
                    create("default") { dimension = "services" }
                    create("gms") { dimension = "services" }
                }
            }
        }
    }
}
