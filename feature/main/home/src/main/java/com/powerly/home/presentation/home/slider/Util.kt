package com.powerly.home.presentation.home.slider

import androidx.compose.runtime.Composable
import com.powerly.resources.Res
import com.powerly.resources.slide1
import com.powerly.resources.slider_message
import com.powerly.resources.slider_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringArrayResource

internal data class SliderItem(
    val title: String,
    val message: String,
    val image: DrawableResource
)

@Composable
internal fun initSlides(): List<SliderItem> {
    val titles = stringArrayResource(Res.array.slider_title)
    val messages = stringArrayResource(Res.array.slider_message)
    val images = listOf(Res.drawable.slide1)
    return images.zip(titles.zip(messages)) { image, (title, message) ->
        SliderItem(title = title, message = message, image = image)
    }
}
