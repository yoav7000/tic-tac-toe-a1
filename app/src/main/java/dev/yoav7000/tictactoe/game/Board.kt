package dev.yoav7000.tictactoe.game

/** A player's mark. X always moves first. */
enum class Mark { X, O }

/** How a finished game ended. */
sealed interface GameResult {
    data class Win(val mark: Mark, val line: List<Int>) : GameResult
    data object Draw : GameResult
}

/**
 * An immutable 3×3 board. Cells are indexed 0..8, row by row:
 * ```
 * 0 1 2
 * 3 4 5
 * 6 7 8
 * ```
 * Everything else (whose turn, the result) is derived from [cells], so it can never go out of sync.
 */
data class Board(val cells: List<Mark?> = List(SIZE * SIZE) { null }) {

    init {
        require(cells.size == SIZE * SIZE) { "A board has ${SIZE * SIZE} cells, got ${cells.size}" }
        val xs = cells.count { it == Mark.X }
        val os = cells.count { it == Mark.O }
        require(xs == os || xs == os + 1) { "X moves first and turns alternate: $xs X, $os O" }
    }

    /** The player who moves next. Meaningful only while [result] is null. */
    val nextPlayer: Mark
        get() = if (cells.count { it == Mark.X } > cells.count { it == Mark.O }) Mark.O else Mark.X

    /** The result, or null while the game is still in progress. */
    val result: GameResult? by lazy {
        LINES.firstNotNullOfOrNull { line ->
            val first = cells[line[0]]
            if (first != null && line.all { cells[it] == first }) GameResult.Win(first, line) else null
        } ?: if (cells.all { it != null }) GameResult.Draw else null
    }

    val isOver: Boolean get() = result != null

    /** Whether [index] can be played now: the cell is empty and the game is not over. */
    fun canPlay(index: Int): Boolean = index in cells.indices && cells[index] == null && !isOver

    /** Places [nextPlayer]'s mark at [index]. Returns this board unchanged if the move is not allowed. */
    fun play(index: Int): Board {
        if (!canPlay(index)) return this
        return Board(cells.toMutableList().also { it[index] = nextPlayer })
    }

    /** A 9-character form such as `"X.O......"`, small enough for a saved-state Bundle. */
    fun encode(): String = cells.joinToString("") { it?.name ?: EMPTY.toString() }

    companion object {
        const val SIZE = 3
        private const val EMPTY = '.'

        /** The 8 winning lines: 3 rows, 3 columns, 2 diagonals. */
        val LINES: List<List<Int>> = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6),
        )

        /** Reads a board written by [encode]. Returns an empty board if the text is not a valid board. */
        fun decode(text: String): Board {
            if (text.length != SIZE * SIZE) return Board()
            val cells = text.map { ch ->
                when (ch) {
                    'X' -> Mark.X
                    'O' -> Mark.O
                    EMPTY -> null
                    else -> return Board()
                }
            }
            return runCatching { Board(cells) }.getOrDefault(Board())
        }

        fun rowOf(index: Int): Int = index / SIZE
        fun columnOf(index: Int): Int = index % SIZE
    }
}
