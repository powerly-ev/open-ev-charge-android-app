package com.powerly.splash.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.powerly.resources.Res
import com.powerly.resources.app_name
import com.powerly.resources.app_slogan
import com.powerly.resources.logo
import com.powerly.ui.components.rememberGifPainter
import com.powerly.ui.containers.MyColumn
import com.powerly.ui.extensions.isPreview
import com.powerly.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
private fun SplashScreenPreview() {
    AppTheme {
        SplashScreenContent(
            onLogoLoaded = {}
        )
    }
}

@Composable
internal fun SplashScreenContent(
    onLogoLoaded: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    // show slogan by default for preview mode
    val preview = isPreview()
    var showSlogan by remember { mutableStateOf(preview) }

    Scaffold(
        containerColor = Color.White
    ) {
        Box(
            Modifier
                .padding(it)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedLogo(
                    gif = "files/splash_animation.gif",
                    placeholder = Res.drawable.logo,
                    modifier = Modifier.size(200.dp),
                    onDone = onLogoLoaded,
                    onStarted = {
                        coroutineScope.launch {
                            delay(1000)
                            showSlogan = true
                        }
                    }
                )
                AppSlogan(show = { showSlogan })
            }
            /*Text(
                text = stringResource(Res.string.app_powered_by),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )*/
        }
    }
}

@Composable
private fun AppSlogan(show: () -> Boolean) {
    MyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (show()) 1f else 0f),
        horizontalAlignment = Alignment.CenterHorizontally,
        spacing = 8.dp
    ) {
        Text(
            text = stringResource(Res.string.app_slogan),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.tertiary
        )
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun AnimatedLogo(
    gif: String,
    placeholder: DrawableResource,
    modifier: Modifier = Modifier,
    duration: Long = 3000,
    onStarted: () -> Unit,
    onDone: () -> Unit
) {
    val gifBytes by produceState<ByteArray?>(null) { value = Res.readBytes(gif) }
    val gifPainter = rememberGifPainter(gifBytes)

    LaunchedEffect(Unit) {
        delay(200)
        onStarted()
        delay(duration)
        onDone()
    }

    Image(
        painter = if (isPreview()) painterResource(placeholder)
        else gifPainter,
        contentDescription = null,
        modifier = modifier,
    )
}
