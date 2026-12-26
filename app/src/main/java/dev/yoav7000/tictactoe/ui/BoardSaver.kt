package dev.yoav7000.tictactoe.ui

import androidx.compose.runtime.saveable.Saver
import dev.yoav7000.tictactoe.game.Board

/**
 * Lets `rememberSaveable` keep a [Board] across rotation and process death.
 * A Bundle cannot hold a Board, so it is saved as its 9-character String form.
 */
val BoardSaver: Saver<Board, String> = Saver(
    save = { it.encode() },
    restore = { Board.decode(it) },
)
