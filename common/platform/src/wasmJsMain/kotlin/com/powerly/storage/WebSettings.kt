package com.powerly.storage

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings
import org.koin.core.annotation.Single

@Single(binds = [Settings::class])
internal class WebSettings : Settings by StorageSettings()
