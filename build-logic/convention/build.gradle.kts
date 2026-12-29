import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.powerly.buildlogic"

val javaVersion = libs.versions.java.version.get()

java {
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(javaVersion)
    }
}

dependencies {
    compileOnly(libs.gradlePlugin.android)
    compileOnly(libs.gradlePlugin.kotlin)
    compileOnly(libs.gradlePlugin.compose)
    compileOnly(libs.gradlePlugin.koin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "powerly.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "powerly.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("kmpFeature") {
            id = "powerly.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
        register("buildInfo") {
            id = "powerly.buildinfo"
            implementationClass = "BuildInfoConventionPlugin"
        }
        register("androidTest") {
            id = "powerly.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("koin") {
            id = "powerly.koin"
            implementationClass = "KoinConventionPlugin"
        }
        register("serialization") {
            id = "powerly.serialization"
            implementationClass = "SerializationConventionPlugin"
        }
    }
}
