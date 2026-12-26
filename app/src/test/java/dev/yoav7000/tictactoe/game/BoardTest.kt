package dev.yoav7000.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {

    private fun Board.playAll(vararg moves: Int): Board = moves.fold(this) { board, index -> board.play(index) }

    @Test
    fun `X moves first`() {
        val board = Board()
        assertEquals(Mark.X, board.nextPlayer)
        assertEquals(Mark.X, board.play(4).cells[4])
    }

    @Test
    fun `turns alternate`() {
        val board = Board().playAll(0, 1, 2)
        assertEquals(listOf(Mark.X, Mark.O, Mark.X), board.cells.take(3))
        assertEquals(Mark.O, board.nextPlayer)
    }

    @Test
    fun `a taken cell ignores the tap and the turn does not change`() {
        val board = Board().play(4)
        val again = board.play(4)
        assertSame(board, again)
        assertEquals(Mark.O, again.nextPlayer)
    }

    @Test
    fun `out of range index is ignored`() {
        val board = Board()
        assertSame(board, board.play(-1))
        assertSame(board, board.play(9))
    }

    @Test
    fun `new board is in progress`() {
        assertNull(Board().result)
        assertFalse(Board().isOver)
    }

    @Test
    fun `every line wins for X`() {
        for (line in Board.LINES) {
            // X plays the line; O plays the first two cells off the line that do not complete anything.
            val others = (0..8).filter { it !in line }
            val board = Board().playAll(line[0], others[0], line[1], others[1], line[2])
            assertEquals("line $line", GameResult.Win(Mark.X, line), board.result)
        }
    }

    @Test
    fun `O can win`() {
        // X: 0, 1, 8   O: 3, 4, 5 (middle row)
        val board = Board().playAll(0, 3, 1, 4, 8, 5)
        assertEquals(GameResult.Win(Mark.O, listOf(3, 4, 5)), board.result)
    }

    @Test
    fun `full board without a line is a draw`() {
        // X O X
        // X O O
        // O X X
        val board = Board().playAll(0, 1, 2, 4, 3, 5, 7, 6, 8)
        assertEquals(GameResult.Draw, board.result)
    }

    @Test
    fun `a win on the last move is a win, not a draw`() {
        // X O X
        // O X O
        // O X X  (X completes the diagonal 0-4-8 on the 9th move)
        val board = Board().playAll(0, 1, 2, 3, 4, 5, 7, 6, 8)
        assertEquals(GameResult.Win(Mark.X, listOf(0, 4, 8)), board.result)
    }

    @Test
    fun `no moves after the game is over`() {
        val won = Board().playAll(0, 3, 1, 4, 2)
        assertTrue(won.isOver)
        assertFalse(won.canPlay(8))
        assertSame(won, won.play(8))
    }

    @Test
    fun `encode and decode round trip`() {
        val board = Board().playAll(4, 0, 8)
        assertEquals("O...X...X", board.encode())
        assertEquals(board, Board.decode(board.encode()))
        assertEquals(Board(), Board.decode(Board().encode()))
    }

    @Test
    fun `decode rejects invalid text`() {
        assertEquals(Board(), Board.decode(""))
        assertEquals(Board(), Board.decode("XXXXXXXXX")) // impossible: too many X
        assertEquals(Board(), Board.decode("O........")) // impossible: O moved first
        assertEquals(Board(), Board.decode("X.?......"))
    }

    @Test
    fun `row and column of an index`() {
        assertEquals(0, Board.rowOf(2))
        assertEquals(2, Board.columnOf(2))
        assertEquals(2, Board.rowOf(7))
        assertEquals(1, Board.columnOf(7))
    }
}
