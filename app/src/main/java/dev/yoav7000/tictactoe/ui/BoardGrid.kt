package dev.yoav7000.tictactoe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import dev.yoav7000.tictactoe.R
import dev.yoav7000.tictactoe.game.Board
import dev.yoav7000.tictactoe.game.GameResult
import dev.yoav7000.tictactoe.game.Mark
import dev.yoav7000.tictactoe.ui.preview.ThemePreviews
import dev.yoav7000.tictactoe.ui.theme.MinTouchTarget
import dev.yoav7000.tictactoe.ui.theme.TicTacToeTheme
import dev.yoav7000.tictactoe.ui.theme.spacing

/** The 3×3 grid. Always square; the caller decides how wide or tall it may be. */
@Composable
fun BoardGrid(
    board: Board,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val winningLine = (board.result as? GameResult.Win)?.line.orEmpty()
    Surface(
        modifier = modifier.aspectRatio(1f),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(spacing.s),
            verticalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            repeat(Board.SIZE) { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    repeat(Board.SIZE) { column ->
                        val index = row * Board.SIZE + column
                        BoardCell(
                            mark = board.cells[index],
                            row = row,
                            column = column,
                            isWinning = index in winningLine,
                            enabled = board.canPlay(index),
                            nextPlayer = board.nextPlayer,
                            onClick = { onCellClick(index) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

/** One cell: a 48 dp minimum touch target that draws its mark and tells TalkBack where it is and what it holds. */
@Composable
fun BoardCell(
    mark: Mark?,
    row: Int,
    column: Int,
    isWinning: Boolean,
    enabled: Boolean,
    nextPlayer: Mark,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val description = cellDescription(mark, row, column, isWinning)
    val clickLabel = stringResource(R.string.cell_action_place, markLabel(nextPlayer))
    Box(
        modifier = modifier
            .sizeIn(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .background(if (isWinning) colors.secondaryContainer else colors.surfaceContainerLowest)
            .clickable(enabled = enabled, onClickLabel = clickLabel, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(MaterialTheme.spacing.m),
        contentAlignment = Alignment.Center,
    ) {
        if (mark != null) MarkGlyph(mark = mark, color = markColor(mark), modifier = Modifier.fillMaxSize())
    }
}

/** X or O drawn as shapes, so it scales with the cell and never clips at large font sizes. */
@Composable
fun MarkGlyph(mark: Mark, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val stroke = size.minDimension * 0.12f
        val inset = stroke / 2
        when (mark) {
            Mark.X -> {
                drawLine(color, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
                drawLine(color, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
            }
            Mark.O -> drawCircle(color, radius = size.minDimension / 2 - inset, style = Stroke(width = stroke))
        }
    }
}

@Composable
private fun cellDescription(mark: Mark?, row: Int, column: Int, isWinning: Boolean): String {
    val content = if (mark == null) stringResource(R.string.cell_empty) else markLabel(mark)
    val base = stringResource(R.string.cell_description, row + 1, column + 1, content)
    return if (isWinning) stringResource(R.string.cell_winning, base) else base
}

@ThemePreviews
@Composable
private fun BoardGridPreview() {
    val board = listOf(0, 3, 4, 5, 8).fold(Board()) { b, i -> b.play(i) }
    TicTacToeTheme {
        Surface { BoardGrid(board, onCellClick = {}, modifier = Modifier.padding(MaterialTheme.spacing.l)) }
    }
}
