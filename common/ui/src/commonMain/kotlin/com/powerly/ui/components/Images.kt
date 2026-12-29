package com.powerly.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil3.compose.rememberAsyncImagePainter
import com.powerly.resources.Res
import com.powerly.resources.logo
import com.powerly.ui.extensions.thenIf
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun MyIconButton(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    iconModifier: Modifier = modifier,
    enabled: () -> Boolean = { true },
    tint: Color = MaterialTheme.colorScheme.secondary,
    description: String = "",
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled(),
        modifier = modifier
    ) {
        MyIcon(
            icon = icon,
            tint = tint,
            description = description,
            modifier = iconModifier
        )
    }

}

@Composable
fun MyIcon(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.secondary,
    description: String = ""
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = description,
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun NetworkImage(
    src: Any,
    modifier: Modifier = Modifier,
    placeHolder: DrawableResource = Res.drawable.logo,
    error: DrawableResource = placeHolder,
    description: String = "",
    scale: ContentScale = ContentScale.Fit,
    onClick: (() -> Unit)? = null
) {
    Image(
        modifier = modifier.thenIf(
            onClick != null,
            Modifier.clickable { onClick?.invoke() }
        ),
        contentScale = scale,
        painter = rememberAsyncImagePainter(
            model = src,
            placeholder = painterResource(placeHolder),
            error = painterResource(error)
        ),
        contentDescription = description,
    )
}
