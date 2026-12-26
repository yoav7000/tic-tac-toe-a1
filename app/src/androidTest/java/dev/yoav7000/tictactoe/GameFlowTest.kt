package dev.yoav7000.tictactoe

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Plays the real app on a device: turns, results, Play again, and the board surviving rotation. */
@RunWith(AndroidJUnit4::class)
class GameFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private fun str(id: Int, vararg args: Any) = context.getString(id, *args)

    private val x get() = str(R.string.mark_x)
    private val o get() = str(R.string.mark_o)

    /** The cell's TalkBack text starts with "Row r, column c, <content>". */
    private fun cellText(index: Int, content: String) =
        str(R.string.cell_description, index / 3 + 1, index % 3 + 1, content)

    private fun cell(index: Int, content: String = str(R.string.cell_empty)) =
        rule.onNodeWithContentDescription(cellText(index, content), substring = true)

    private fun play(vararg moves: Int) {
        for (index in moves) {
            cell(index).performClick()
            rule.waitForIdle()
        }
    }

    private fun assertStatus(text: String) = rule.onNodeWithText(text).assertIsDisplayed()

    @Test
    fun xGoesFirstAndTurnsAlternate() {
        assertStatus(str(R.string.status_turn, x))
        play(4)
        cell(4, x).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, o))
        play(0)
        cell(0, o).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, x))
    }

    @Test
    fun tappingATakenCellDoesNothing() {
        play(4)
        cell(4, x).performClick()
        rule.waitForIdle()
        cell(4, x).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, o))
    }

    @Test
    fun playAgainIsHiddenDuringTheGame() {
        play(0, 1)
        rule.onNodeWithText(str(R.string.play_again)).assertDoesNotExist()
    }

    @Test
    fun xWinsThenBoardLocksThenPlayAgainResets() {
        play(0, 3, 1, 4, 2) // X takes the top row
        assertStatus(str(R.string.status_win, x))
        cell(0, x).assertIsDisplayed()
        rule.onNodeWithContentDescription(str(R.string.cell_winning, cellText(0, x))).assertIsDisplayed()
        cell(8).assertIsNotEnabled()

        rule.onNodeWithText(str(R.string.play_again)).assertIsDisplayed().performClick()
        rule.waitForIdle()
        assertStatus(str(R.string.status_turn, x))
        for (i in 0..8) cell(i).assertIsEnabled()
        rule.onNodeWithText(str(R.string.play_again)).assertDoesNotExist()
    }

    @Test
    fun oCanWin() {
        play(0, 3, 1, 4, 8, 5) // O takes the middle row
        assertStatus(str(R.string.status_win, o))
        rule.onNodeWithText(str(R.string.play_again)).assertIsDisplayed()
    }

    @Test
    fun fullBoardWithoutALineIsADraw() {
        play(0, 1, 2, 4, 3, 5, 7, 6, 8)
        assertStatus(str(R.string.status_draw))
        rule.onNodeWithText(str(R.string.play_again)).assertIsDisplayed()
    }

    @Test
    fun recreatingTheActivityKeepsTheBoard() {
        play(0, 4, 8)
        rule.activityRule.scenario.recreate()
        rule.waitForIdle()
        cell(0, x).assertIsDisplayed()
        cell(4, o).assertIsDisplayed()
        cell(8, x).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, o))
    }

    @Test
    fun rotatingMidGameKeepsTheBoardAndTheTurn() {
        play(0, 4)
        rotate(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        cell(0, x).assertIsDisplayed()
        cell(4, o).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, x))
        play(8) // still playable in landscape
        cell(8, x).assertIsDisplayed()
        rotate(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        cell(8, x).assertIsDisplayed()
        assertStatus(str(R.string.status_turn, o))
    }

    @Test
    fun rotatingAfterAWinKeepsTheResult() {
        play(0, 3, 1, 4, 2)
        rotate(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        assertStatus(str(R.string.status_win, x))
        rule.onNodeWithText(str(R.string.play_again)).assertIsDisplayed()
        cell(8).assertIsNotEnabled()
        rotate(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        assertStatus(str(R.string.status_win, x))
    }

    private fun rotate(orientation: Int) {
        rule.activityRule.scenario.onActivity { it.requestedOrientation = orientation }
        // The rotation recreates the Activity; give the new one time to start and compose.
        rule.waitUntil(timeoutMillis = 10_000) {
            var done = false
            rule.activityRule.scenario.onActivity { done = it.resources.configuration.orientation == expected(orientation) }
            done
        }
        rule.waitForIdle()
    }

    private fun expected(orientation: Int) =
        if (orientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) android.content.res.Configuration.ORIENTATION_LANDSCAPE
        else android.content.res.Configuration.ORIENTATION_PORTRAIT
}
