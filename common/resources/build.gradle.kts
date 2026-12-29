plugins {
    alias(libs.plugins.powerly.kmp.compose)
}

compose.resources {
    // read as com.powerly.resources.Res
    packageOfResClass = "com.powerly.resources"
}
