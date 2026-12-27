package dev.yoav7000.tictactoe

import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Android looks Hebrew up as "iw". In a values-he folder the strings are never found, and the app stays in English. */
@RunWith(AndroidJUnit4::class)
class HebrewStringsTest {
    @Test
    fun hebrewPhoneGetsHebrewStrings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val hebrew = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("he"))
        }
        assertEquals("תיקו", context.createConfigurationContext(hebrew).getString(R.string.status_draw))
    }
}
