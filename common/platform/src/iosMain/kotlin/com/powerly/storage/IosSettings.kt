package com.powerly.storage

import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import org.koin.core.annotation.Single
import platform.Foundation.NSUserDefaults

@Single(binds = [Settings::class])
internal class IosSettings : Settings by NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
