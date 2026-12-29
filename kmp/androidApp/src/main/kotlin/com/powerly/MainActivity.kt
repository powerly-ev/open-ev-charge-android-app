package com.powerly

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.powerly.navigation.CONSTANTS.POWER_SOURCE_ID
import com.powerly.shared.App
import com.powerly.shared.PushNotifications
import com.powerly.stripe.initPayment

class MainActivity : ComponentActivity() {

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initPayment(this)
        PushNotifications.onNotificationOpened(intent.getStringExtra(POWER_SOURCE_ID))
        intent.removeExtra(POWER_SOURCE_ID)

        setContent {
            App()
        }
        //force portrait orientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    override fun attachBaseContext(base: Context) {
        val config = base.resources.configuration.apply {
            fontScale = 1f
        }
        val ctx = base.createConfigurationContext(config)
        super.attachBaseContext(ctx)
    }
}
