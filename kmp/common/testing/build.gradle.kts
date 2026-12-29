plugins {
    alias(libs.plugins.powerly.kmp.library)
}

kotlin {
    sourceSets {
        // JUnit and MockK run on the JVM only
        androidMain.dependencies {
            api(libs.junit)
            api(libs.kotlinx.coroutines.test)
        }
    }
}
