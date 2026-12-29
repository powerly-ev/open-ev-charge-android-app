package com.powerly.powersource.details.presentation.boarding

import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.powerly.resources.Res
import com.powerly.resources.calendar
import com.powerly.resources.charge
import com.powerly.resources.location_enable
import com.powerly.resources.onboarding1
import com.powerly.resources.onboarding1_description
import com.powerly.resources.onboarding1_title1
import com.powerly.resources.onboarding1_title2
import com.powerly.resources.onboarding2
import com.powerly.resources.onboarding2_description1
import com.powerly.resources.onboarding2_description2
import com.powerly.resources.onboarding2_description3
import com.powerly.resources.onboarding2_title
import com.powerly.resources.onboarding3
import com.powerly.resources.onboarding3_description1
import com.powerly.resources.onboarding3_description2
import com.powerly.resources.onboarding3_description3
import com.powerly.resources.onboarding3_description4
import com.powerly.resources.onboarding3_title
import com.powerly.resources.onboarding4
import com.powerly.resources.onboarding4_description
import com.powerly.resources.onboarding4_title1
import com.powerly.resources.onboarding4_title2
import com.powerly.resources.scan
import com.powerly.ui.extensions.isArabic
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource


internal data class OnBoardingItem(
    val index: Int,
    val title: AnnotatedString,
    val description: AnnotatedString,
    val image: DrawableResource,
    val titleIcons: List<DrawableResource> = emptyList(),
    val innerIcons: List<DrawableResource> = emptyList()
)

@Composable
internal fun onBoardingItems(): List<OnBoardingItem> = listOf(
    OnBoardingItem(
        index = 0,
        title = buildAnnotatedString {
            if (isArabic()) {
                pushStyle(SpanStyle(color = MaterialTheme.colorScheme.primary))
                append(stringResource(Res.string.onboarding1_title2))
                appendInlineContent("icon1")
                pushStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary))
                append("\n")
                append(stringResource(Res.string.onboarding1_title1))
            } else {
                pushStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary))
                append(stringResource(Res.string.onboarding1_title1))
                appendInlineContent("icon1")
                pushStyle(SpanStyle(color = MaterialTheme.colorScheme.primary))
                append(stringResource(Res.string.onboarding1_title2))
            }
        },
        description = buildAnnotatedString {
            append(stringResource(Res.string.onboarding1_description))
        },
        image = Res.drawable.onboarding1,
        titleIcons = listOf(Res.drawable.location_enable)
    ),
    OnBoardingItem(
        index = 1,
        title = buildAnnotatedString {
            append(stringResource(Res.string.onboarding2_title))
        },
        description = buildAnnotatedString {
            append(stringResource(Res.string.onboarding2_description1))
            appendInlineContent("icon1")
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.primary))
            append(stringResource(Res.string.onboarding2_description2))
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary))
            append(" ")
            append(stringResource(Res.string.onboarding2_description3))
        },
        image = Res.drawable.onboarding2,
        innerIcons = listOf(Res.drawable.calendar)
    ),
    OnBoardingItem(
        index = 2,
        title = buildAnnotatedString {
            append(stringResource(Res.string.onboarding3_title))
        },
        description = buildAnnotatedString {
            append(stringResource(Res.string.onboarding3_description1))
            appendInlineContent("icon1")
            append(stringResource(Res.string.onboarding3_description2))
            appendInlineContent("icon2")
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.primary))
            append(stringResource(Res.string.onboarding3_description3))
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary))
            append(" ")
            append(stringResource(Res.string.onboarding3_description4))
        },
        image = Res.drawable.onboarding3,
        innerIcons = listOf(Res.drawable.scan, Res.drawable.charge)
    ),
    OnBoardingItem(
        index = 3,
        title = buildAnnotatedString {
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.primary))
            append(stringResource(Res.string.onboarding4_title1))
            append(" ")
            pushStyle(SpanStyle(color = MaterialTheme.colorScheme.secondary))
            append(stringResource(Res.string.onboarding4_title2))
        },
        description = buildAnnotatedString {
            append(stringResource(Res.string.onboarding4_description))
        },
        image = Res.drawable.onboarding4
    )
)
