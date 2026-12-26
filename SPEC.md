# SPEC: Tic Tac Toe (A1)

**Course:** Mobile Application Development (681180), Colman College. Assignment 1, stands alone.

## What it is
A two-player Tic Tac Toe game on one Android phone. Two people pass the phone between them.

## Features
- A 3×3 board. Tapping an empty cell places the current player's mark.
- **X always goes first**, then turns alternate X, O, X…
- A status line always says whose turn it is ("X's turn" / "O's turn").
- The game ends on three in a row (row, column or diagonal) or on a full board.
- When the game ends: the status line shows the result (**X wins**, **O wins** or **It's a draw**), the winning line is highlighted, the board stops taking moves, and a **Play again** button appears.
- **Play again** clears the board; X starts again.
- Rotating the phone, switching to dark mode or changing the language mid-game keeps the board, the turn and the result exactly as they were.

## Look and feel
- Jetpack Compose + Material 3 only. No XML layouts, no View Binding.
- Colours, type, shapes and spacing come from the app theme (light and dark, no dynamic colour).
- Every string in resources, in English and Hebrew; the layout mirrors in Hebrew.
- Cells are at least 48 dp touch targets and say their row, column and content to TalkBack.
- Portrait: status, board, button stacked. Landscape: board on the start side, status and button beside it. Content at most 600 dp wide on tablets.

## Out of scope
Playing against the computer, scores across games, online play, saving a game after the app is closed.

## Acceptance
1. X moves first; marks alternate; a taken cell ignores taps.
2. Each of the 8 lines wins for the player who completes it; a full board with no line is a draw.
3. After a result, taps on the board do nothing until **Play again**.
4. Rotate mid-game and after a result: nothing is lost.
5. Light, dark, Hebrew, font 200%, 320 dp phone and tablet: readable, nothing cut.
6. `./gradlew assembleDebug` and `./gradlew test` pass on a clean clone.
