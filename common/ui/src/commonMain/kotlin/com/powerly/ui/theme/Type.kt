package com.powerly.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.powerly.resources.Res
import com.powerly.resources.exo2_black
import com.powerly.resources.exo2_bold
import com.powerly.resources.exo2_italic
import com.powerly.resources.exo2_light
import com.powerly.resources.exo2_medium
import com.powerly.resources.exo2_regular
import com.powerly.resources.exo2_thin
import com.powerly.resources.noto_kufi_bold
import com.powerly.resources.noto_kufi_light
import com.powerly.resources.noto_kufi_medium
import com.powerly.resources.noto_kufi_regular
import org.jetbrains.compose.resources.Font


val myBorder = BorderStroke(1.dp, color = MyColors.borderColor)


/**
 * Body - Regular - 12,14,16
 */
private val bodySmall = TextStyle(
    color = MyColors.grey900,
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal
)

private val bodyMedium = bodySmall.copy(
    fontSize = 14.sp,
)

private val bodyLarge = bodySmall.copy(
    fontSize = 16.sp,
)

/**
 * Label - Medium - 11,12,14
 */

private val labelSmall = TextStyle(
    color = MyColors.grey900,
    fontSize = 11.sp,
    fontWeight = FontWeight.Medium
)
private val labelMedium = labelSmall.copy(
    fontSize = 12.sp,
)
private val labelLarge = labelSmall.copy(
    fontSize = 14.sp,
)

/**
 * Label - Medium - 16,18,22
 */

private val titleSmall = TextStyle(
    color = MyColors.grey900,
    fontSize = 16.sp,
    fontWeight = FontWeight.Medium
)
private val titleMedium = titleSmall.copy(
    fontSize = 18.sp,
)
private val titleLarge = titleSmall.copy(
    fontSize = 22.sp,
)


/** The text styles of the app, in the Arabic or the Latin font. */
@Composable
fun myTypography(isArabic: Boolean): Typography {
    val fontFamily = Fonts.appFont(isArabic)
    return remember(fontFamily) {
        Typography(
            bodySmall = bodySmall.copy(fontFamily = fontFamily),
            bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
            bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
            labelSmall = labelSmall.copy(fontFamily = fontFamily),
            labelMedium = labelMedium.copy(fontFamily = fontFamily),
            labelLarge = labelLarge.copy(fontFamily = fontFamily),
            titleSmall = titleSmall.copy(fontFamily = fontFamily),
            titleMedium = titleMedium.copy(fontFamily = fontFamily),
            titleLarge = titleLarge.copy(fontFamily = fontFamily)
        )
    }
}

object Fonts {

    private val arabicFont: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.noto_kufi_light, FontWeight.Light),
            Font(Res.font.noto_kufi_regular, FontWeight.Normal),
            Font(Res.font.noto_kufi_regular, FontWeight.Normal, FontStyle.Italic),
            Font(Res.font.noto_kufi_medium, FontWeight.Medium),
            Font(Res.font.noto_kufi_bold, FontWeight.Bold)
        )


    private val latinFont: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.exo2_thin, FontWeight.Thin),
            Font(Res.font.exo2_light, FontWeight.Light),
            Font(Res.font.exo2_regular, FontWeight.Normal),
            Font(Res.font.exo2_italic, FontWeight.Normal, FontStyle.Italic),
            Font(Res.font.exo2_medium, FontWeight.Medium),
            Font(Res.font.exo2_bold, FontWeight.Bold),
            Font(Res.font.exo2_black, FontWeight.Black),
        )

    @Composable
    fun appFont(isArabic: Boolean): FontFamily {
        return if (isArabic) arabicFont else latinFont
    }
}
