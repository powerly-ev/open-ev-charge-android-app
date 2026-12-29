package com.powerly.platform

import java.text.DateFormatSymbols
import java.util.Locale

actual fun localizedAmPm(isPm: Boolean): String =
    DateFormatSymbols.getInstance(Locale.getDefault()).amPmStrings[if (isPm) 1 else 0]
