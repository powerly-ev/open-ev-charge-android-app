package com.powerly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.powerly.navigation.CONSTANTS.POWER_SOURCE_ID
import com.powerly.shared.App
import com.powerly.shared.PushNotifications
import com.powerly.stripe.initPayment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initPayment(this)
        PushNotifications.onNotificationOpened(intent.getStringExtra(POWER_SOURCE_ID))
        intent.removeExtra(POWER_SOURCE_ID)

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
