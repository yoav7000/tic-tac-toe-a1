package dev.yoav7000.tictactoe

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.services.storage.TestStorage
import dev.yoav7000.tictactoe.game.Board
import dev.yoav7000.tictactoe.ui.GameContent
import dev.yoav7000.tictactoe.ui.theme.TicTacToeTheme
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Renders the game in the configurations the course checks and saves a PNG of each.
 * The images land in the build's additional test output and are uploaded by CI for a human (or agent) to look at.
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val won = listOf(0, 3, 4, 5, 8).fold(Board()) { b, i -> b.play(i) }
    private val midGame = listOf(4, 0, 2).fold(Board()) { b, i -> b.play(i) }

    @Test fun lightWon() = shoot("light-won") { Screen(won) }
    @Test fun lightMidGame() = shoot("light-midgame") { Screen(midGame) }
    @Test fun darkWon() = shoot("dark-won") { Screen(won, dark = true) }
    @Test fun hebrewWon() = shoot("hebrew-won") { Screen(won, hebrew = true) }
    @Test fun font200Won() = shoot("font200-won") { Screen(won, fontScale = 2f) }
    @Test fun smallPhoneFont200() = shoot("small320-font200-won") {
        Box(Modifier.size(320.dp, 640.dp)) { Screen(won, fontScale = 2f) }
    }
    @Test fun landscapeWon() = shoot("landscape-won") { Box(Modifier.size(780.dp, 360.dp)) { Screen(won) } }

    @Composable
    private fun Screen(board: Board, dark: Boolean = false, hebrew: Boolean = false, fontScale: Float? = null) {
        val baseConfig = LocalConfiguration.current
        val baseContext = LocalContext.current
        val config = Configuration(baseConfig).apply { if (hebrew) setLocale(Locale.forLanguageTag("he")) }
        val context = if (hebrew) baseContext.createConfigurationContext(config) else baseContext
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides config,
            LocalLayoutDirection provides if (hebrew) LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalDensity provides Density(density.density, fontScale ?: density.fontScale),
        ) {
            TicTacToeTheme(darkTheme = dark) {
                Surface { GameContent(board, onCellClick = {}, onPlayAgain = {}) }
            }
        }
    }

    private fun shoot(name: String, content: @Composable () -> Unit) {
        rule.setContent(content)
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        TestStorage().openOutputFile("screens/$name.png").use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
