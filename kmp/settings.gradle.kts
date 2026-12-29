pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()

        // tools the Kotlin/Wasm plugin downloads for the web app
        ivy("https://nodejs.org/dist") {
            patternLayout { artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("org.nodejs", "node") }
        }
        ivy("https://github.com/yarnpkg/yarn/releases/download") {
            patternLayout { artifact("v[revision]/[artifact](-v[revision]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.yarnpkg", "yarn") }
        }
        ivy("https://github.com/WebAssembly/binaryen/releases/download") {
            patternLayout { artifact("version_[revision]/[module]-version_[revision]-[classifier].[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.github.webassembly", "binaryen") }
        }
    }
}

rootProject.name = "open-ev-charge"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// apps
include(":androidApp")
include(":webApp")
include(":shared")

// core
include(":core:config")
include(":core:data")
include(":core:database")
include(":core:domain")
include(":core:managers")
include(":core:network")

// common
include(":common:http")
include(":common:location")
include(":common:logging")
include(":common:navigation")
include(":common:notifications")
include(":common:platform")
include(":common:resources")
include(":common:storage")
include(":common:stripe")
include(":common:testing")
include(":common:ui")

// features
include(":feature:main")
include(":feature:main:account")
include(":feature:main:home")
include(":feature:main:orders")
include(":feature:main:scan")
include(":feature:payment")
include(":feature:power-source:charging")
include(":feature:power-source:details")
include(":feature:splash")
include(":feature:user")
include(":feature:vehicles")
