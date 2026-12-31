package com.powerly.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.powerly.resources.Res
import com.powerly.resources.ic_baseline_star_24
import com.powerly.resources.outline_star_24
import com.powerly.resources.outline_star_half_24
import com.powerly.ui.containers.MyColumn
import com.powerly.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import kotlin.math.ceil
import kotlin.math.floor


@Preview(locale = "ar")
@Composable
fun DynamicRatingPreview() {
    AppTheme {
        var rating by remember { mutableDoubleStateOf(0.0) }
        MyColumn {
            Text("rating = $rating")
            DynamicRatingBar(
                rating = 4.0,
                modifier = Modifier.scale(0.8f),
                onRate = { rating = it }
            )
        }
    }
}


/** A rating bar the user sets with a tap or a drag, in steps of [stepSize] stars. */
@Composable
fun DynamicRatingBar(
    modifier: Modifier = Modifier,
    rating: Double = 0.0,
    stars: Int = 5,
    stepSize: Float = 1.0f,
    color: Color = MaterialTheme.colorScheme.primary,
    onRate: (Double) -> Unit = {}
) {
    var value by remember { mutableDoubleStateOf(rating) }
    val currentOnRate by rememberUpdatedState(onRate)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    RatingBar(
        modifier = modifier.pointerInput(stars, stepSize, isRtl) {
            fun rateAt(x: Float) {
                val start = if (isRtl) size.width - x else x
                val steps = ceil(start / size.width * stars / stepSize)
                val newValue = (steps * stepSize).toDouble().coerceIn(0.0, stars.toDouble())
                if (newValue != value) {
                    value = newValue
                    currentOnRate(newValue)
                }
            }
            awaitEachGesture {
                val down = awaitFirstDown()
                rateAt(down.position.x)
                drag(down.id) {
                    rateAt(it.position.x)
                    it.consume()
                }
            }
        },
        rating = value,
        stars = stars,
        starsColor = color,
        starSize = 48.dp
    )
}

@Preview(locale = "en")
@Composable
fun RatingPreviewFull() {
    RatingBar(rating = 4.5, starSize = 30.dp)
}

@Composable
fun RatingBar(
    modifier: Modifier = Modifier,
    rating: Double = 0.0,
    stars: Int = 5,
    starsColor: Color = MaterialTheme.colorScheme.primary,
    showLabel: Boolean = false,
    labelColor: Color = Color.Black,
    starSize: Dp = 28.dp,
) {
    val filledStars = floor(rating).toInt()
    val unfilledStars = (stars - ceil(rating)).toInt()
    val halfStar = !(rating.rem(1).equals(0.0))
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(filledStars) {
            Icon(
                painter = painterResource(Res.drawable.ic_baseline_star_24),
                contentDescription = null,
                tint = starsColor,
                modifier = Modifier.size(starSize)
            )
        }
        if (halfStar) {
            Icon(
                painter = painterResource(Res.drawable.outline_star_half_24),
                contentDescription = null,
                tint = starsColor,
                modifier = Modifier.size(starSize),
            )
        }
        repeat(unfilledStars) {
            Icon(
                painter = painterResource(Res.drawable.outline_star_24),
                contentDescription = null,
                tint = starsColor,
                modifier = Modifier.size(starSize)
            )
        }

        if (showLabel) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = rating.toString(), color = labelColor)
        }
    }
}
