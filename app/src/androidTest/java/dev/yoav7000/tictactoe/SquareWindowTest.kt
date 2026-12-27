package dev.yoav7000.tictactoe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.yoav7000.tictactoe.game.Board
import dev.yoav7000.tictactoe.ui.GameContent
import dev.yoav7000.tictactoe.ui.theme.MinTouchTarget
import dev.yoav7000.tictactoe.ui.theme.TicTacToeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** A window slightly wider than tall (split screen, an unfolded foldable) uses the side-by-side layout. */
@RunWith(AndroidJUnit4::class)
class SquareWindowTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun resultAndPlayAgainKeepTheirSpace() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val won = listOf(0, 3, 1, 4, 2).fold(Board()) { board, index -> board.play(index) }
        rule.setContent {
            TicTacToeTheme {
                Box(Modifier.size(width = 380.dp, height = 360.dp)) {
                    GameContent(won, onCellClick = {}, onPlayAgain = {})
                }
            }
        }
        val result = context.getString(R.string.status_win, context.getString(R.string.mark_x))
        rule.onNodeWithText(result).assertIsDisplayed().assertWidthIsAtLeast(MinTouchTarget)
        rule.onNodeWithText(context.getString(R.string.play_again)).assertIsDisplayed().assertWidthIsAtLeast(MinTouchTarget)
    }
}
