package com.example.packagist.environment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale
import java.util.Locale as JavaLocale

actual object LocalAppLocale {

    private val systemLocale: JavaLocale = JavaLocale.getDefault()

    private val localLocale = staticCompositionLocalOf {
        systemLocale.toLanguageTag()
    }

    actual val current: String
        @Composable
        get() = localLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val newLocale = value?.let { JavaLocale.forLanguageTag(it) } ?: systemLocale
        JavaLocale.setDefault(newLocale)

        return localLocale.provides(newLocale.toLanguageTag())
    }
}
