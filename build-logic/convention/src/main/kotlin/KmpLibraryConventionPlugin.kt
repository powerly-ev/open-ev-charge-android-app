import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.powerly.jvmTarget
import com.powerly.library
import com.powerly.libs
import com.powerly.moduleNamespace
import com.powerly.versionInt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Base setup of every shared module: the Android, iOS and Wasm targets.
 *
 * `core` and `feature` modules hold common code only, in `src/main/java` and `src/test/java`.
 * `core` tests run on every target. `feature` tests use MockK, so they run on the JVM only.
 * Modules with a `src/androidTest/java` folder also get tests that run on an Android device.
 * Other modules use the `commonMain`, `androidMain`, `iosMain` and `wasmJsMain` folders.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    @OptIn(ExperimentalWasmDsl::class)
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.multiplatform")
            pluginManager.apply("com.android.kotlin.multiplatform.library")

            val hasDeviceTests = file("src/androidTest/java").isDirectory

            extensions.configure<KotlinMultiplatformExtension> {
                iosArm64()
                iosSimulatorArm64()

                wasmJs {
                    browser()
                }

                targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                    namespace = moduleNamespace
                    compileSdk {
                        version = release(libs.versionInt("android-compileSdk")) {
                            minorApiLevel = libs.versionInt("android-compileSdkMinor")
                        }
                    }
                    minSdk = libs.versionInt("android-minSdk")
                    compilerOptions.jvmTarget.set(libs.jvmTarget)
                    // runs commonTest on the JVM
                    withHostTest { isReturnDefaultValues = true }
                    if (hasDeviceTests) {
                        withDeviceTest {
                            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                        }
                    }
                }

                if (path.startsWith(":core:") || path.startsWith(":feature:")) {
                    sourceSets.commonMain.configure { kotlin.srcDir("src/main/java") }
                }
                if (path.startsWith(":core:")) {
                    sourceSets.commonTest.configure { kotlin.srcDir("src/test/java") }
                }
                if (path.startsWith(":feature:")) {
                    sourceSets.matching { it.name == "androidHostTest" }.configureEach {
                        kotlin.srcDir("src/test/java")
                        dependencies {
                            implementation(project(":common:testing"))
                            implementation(libs.library("mockk"))
                        }
                    }
                }

                if (hasDeviceTests) {
                    sourceSets.matching { it.name == "androidDeviceTest" }.configureEach {
                        kotlin.srcDir("src/androidTest/java")
                        dependencies {
                            implementation(libs.library("junit"))
                            implementation(libs.library("androidx-activity-compose"))
                            implementation(libs.library("androidx-composeUiTestManifest"))
                            implementation(libs.library("androidx-testJunit"))
                            implementation(libs.library("androidx-testRunner"))
                            implementation(libs.library("compose-uiTestJunit4"))
                        }
                    }
                }

                sourceSets.commonTest.dependencies {
                    implementation(libs.library("kotlin-test"))
                    implementation(libs.library("kotlinx-coroutines-test"))
                    implementation(libs.library("turbine"))
                }
            }
        }
    }
}
