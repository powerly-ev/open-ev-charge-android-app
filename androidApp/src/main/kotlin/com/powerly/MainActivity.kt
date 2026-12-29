package com.powerly

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.powerly.MainScreen.getMainDestination
import com.powerly.navigation.CONSTANTS.POWER_SOURCE_ID
import com.powerly.shared.App
import com.powerly.shared.AppLinks
import com.powerly.shared.PushNotifications
import com.powerly.stripe.initPayment

class MainActivity : ComponentActivity() {

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initPayment(this)
        if (savedInstanceState == null) openPowerSource(intent)

        val startDestination = intent.getMainDestination()
        setContent {
            App(startDestination)
        }
        //force portrait orientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openPowerSource(intent)
    }

    /** Opens the station of a tapped notification or web link. */
    private fun openPowerSource(intent: Intent) {
        // reopened from the recent apps, with the old intent
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        PushNotifications.onNotificationOpened(intent.getStringExtra(POWER_SOURCE_ID))
        intent.dataString?.let { AppLinks.onLinkOpened(it) }
    }

    override fun attachBaseContext(base: Context) {
        val config = base.resources.configuration.apply {
            fontScale = 1f
        }
        val ctx = base.createConfigurationContext(config)
        super.attachBaseContext(ctx)
    }
}
