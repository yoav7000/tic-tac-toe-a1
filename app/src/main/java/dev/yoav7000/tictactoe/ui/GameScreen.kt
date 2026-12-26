package dev.yoav7000.tictactoe.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import dev.yoav7000.tictactoe.R
import dev.yoav7000.tictactoe.game.Board
import dev.yoav7000.tictactoe.game.GameResult
import dev.yoav7000.tictactoe.game.Mark
import dev.yoav7000.tictactoe.ui.preview.ThemePreviews
import dev.yoav7000.tictactoe.ui.theme.ContentMaxWidth
import dev.yoav7000.tictactoe.ui.theme.MinTouchTarget
import dev.yoav7000.tictactoe.ui.theme.TicTacToeTheme
import dev.yoav7000.tictactoe.ui.theme.spacing

/**
 * The game screen. It owns the only piece of state: the board.
 * rememberSaveable + BoardSaver keeps it through rotation, theme or language changes and process death.
 */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var board by rememberSaveable(stateSaver = BoardSaver) { mutableStateOf(Board()) }
    GameContent(
        board = board,
        onCellClick = { index -> board = board.play(index) },
        onPlayAgain = { board = Board() },
        modifier = modifier,
    )
}

/** Stateless: draws [board] and reports taps. Portrait stacks the parts; landscape puts the board on the start side. */
@Composable
fun GameContent(
    board: Board,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(spacing.l),
        contentAlignment = Alignment.Center,
    ) {
        if (maxWidth > maxHeight) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.xl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BoardGrid(
                    board = board,
                    onCellClick = onCellClick,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f, matchHeightConstraintsFirst = true),
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.xl),
                ) {
                    GameStatus(board)
                    if (board.isOver) PlayAgainButton(onPlayAgain)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.xl),
            ) {
                GameStatus(board)
                BoardGrid(
                    board = board,
                    onCellClick = onCellClick,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (board.isOver) PlayAgainButton(onPlayAgain)
            }
        }
    }
}

/** Whose turn it is, or the result. TalkBack announces each change. */
@Composable
fun GameStatus(board: Board, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (text, color) = when (val result = board.result) {
        null -> stringResource(R.string.status_turn, markLabel(board.nextPlayer)) to markColor(board.nextPlayer)
        is GameResult.Win -> stringResource(R.string.status_win, markLabel(result.mark)) to markColor(result.mark)
        GameResult.Draw -> stringResource(R.string.status_draw) to colors.onSurface
    }
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun PlayAgainButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = MinTouchTarget),
    ) {
        Text(stringResource(R.string.play_again))
    }
}

@Composable
fun markLabel(mark: Mark): String = stringResource(
    when (mark) {
        Mark.X -> R.string.mark_x
        Mark.O -> R.string.mark_o
    },
)

@Composable
fun markColor(mark: Mark) = when (mark) {
    Mark.X -> MaterialTheme.colorScheme.primary
    Mark.O -> MaterialTheme.colorScheme.tertiary
}

private fun boardOf(vararg moves: Int): Board = moves.fold(Board()) { board, index -> board.play(index) }

@ThemePreviews
@Composable
private fun NewGamePreview() {
    TicTacToeTheme { Surface { GameContent(Board(), onCellClick = {}, onPlayAgain = {}) } }
}

@ThemePreviews
@Composable
private fun MidGamePreview() {
    TicTacToeTheme { Surface { GameContent(boardOf(4, 0, 2), onCellClick = {}, onPlayAgain = {}) } }
}

@ThemePreviews
@Composable
private fun XWinsPreview() {
    TicTacToeTheme { Surface { GameContent(boardOf(0, 3, 4, 5, 8), onCellClick = {}, onPlayAgain = {}) } }
}

@ThemePreviews
@Composable
private fun DrawPreview() {
    TicTacToeTheme {
        Surface { GameContent(boardOf(0, 1, 2, 4, 3, 5, 7, 6, 8), onCellClick = {}, onPlayAgain = {}) }
    }
}
