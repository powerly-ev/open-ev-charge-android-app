import com.powerly.AppBuildType
import com.powerly.GenerateBuildInfo
import com.powerly.appBuildType
import com.powerly.appId
import com.powerly.appStoreId
import com.powerly.appVersionCode
import com.powerly.appVersionName
import com.powerly.libs
import com.powerly.moduleNamespace
import com.powerly.secrets
import com.powerly.themeColors
import com.powerly.versionInt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Adds the generated `BuildInfo` object to a shared module, in the module's namespace. */
class BuildInfoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val type = appBuildType

            val generateBuildInfo = tasks.register<GenerateBuildInfo>("generateBuildInfo") {
                group = "build"
                description = "Writes BuildInfo.kt, the build facts and secrets common code needs."
                packageName.set(moduleNamespace)
                applicationId.set(appId)
                buildType.set(type.id)
                debug.set(type != AppBuildType.RELEASE)
                test.set(type == AppBuildType.DEBUG)
                versionName.set(appVersionName)
                versionCode.set(appVersionCode)
                appType.set(libs.versionInt("project-appType"))
                appStoreId.set(target.appStoreId)
                themeColors.set(target.themeColors)
                secrets.set(target.secrets(type))
                outputDir.set(layout.buildDirectory.dir("generated/buildInfo/kotlin"))
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
                extensions.configure<KotlinMultiplatformExtension> {
                    sourceSets.commonMain.configure {
                        kotlin.srcDir(generateBuildInfo.map { it.outputDir })
                    }
                }
            }
        }
    }
}
