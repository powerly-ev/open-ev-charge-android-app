package com.powerly

import com.android.build.api.variant.VariantOutput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Names the APK after its variant and the date, ex: `open-powerly-test-20-Mar.apk`. */
fun appBuildName(variantName: String, variantOutput: VariantOutput) {
    val name = variantName.lowercase()
        .replace("default", "")
        .replace("gms", "")
        .replace("debug", "test")
        .replace("release", "production")
    val date = SimpleDateFormat("dd-MMM", Locale.US).format(Date())
    variantOutput.outputFileName.set("open-powerly-$name-$date.apk")
}
