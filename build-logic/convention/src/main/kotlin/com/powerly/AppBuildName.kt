package com.powerly

import com.android.build.api.variant.VariantOutput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Names the APK after its variant and the date, ex: `open-powerly-test-20-Mar.apk`.
 * The production APK has no date: `open-powerly-production.apk`.
 */
fun appBuildName(variantName: String, variantOutput: VariantOutput) {
    val name = variantName.lowercase()
        .replace("default", "")
        .replace("gms", "")
        .replace("debug", "test")
        .replace("release", "production")
    val date = SimpleDateFormat("dd-MMM", Locale.US).format(Date())
    val suffix = if (name == "production") "" else "-$date"
    variantOutput.outputFileName.set("open-powerly-$name$suffix.apk")
}
