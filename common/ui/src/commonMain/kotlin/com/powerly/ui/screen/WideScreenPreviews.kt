package com.powerly.ui.screen

import androidx.compose.ui.tooling.preview.Preview

/** Shows a preview on a tablet and on a desktop window. */
@Preview(name = "Tablet", device = "spec:width=768dp,height=1024dp,dpi=160")
@Preview(name = "Desktop", device = "spec:width=1280dp,height=800dp,dpi=160")
annotation class WideScreenPreviews
