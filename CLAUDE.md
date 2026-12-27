# CLAUDE.md: Tic Tac Toe (A1)

Rules for the coding agent in this repo. Read SPEC.md first; it is the source of truth for behaviour.

## Stack
- Kotlin, Jetpack Compose, Material 3 (`androidx.compose.material3` only, never `androidx.compose.material`).
- One Activity (`MainActivity`). No XML layouts, no View Binding, no `findViewById`, no Fragments.
- minSdk 33. Gradle Kotlin DSL with the version catalog in `gradle/libs.versions.toml`.

## Structure
- `game/`: pure Kotlin game logic (`Board`, `Mark`, `GameResult`). No Android or Compose imports. Every rule has a unit test in `app/src/test`.
- `ui/`: composables. Screens are stateless (`GameContent(board, onCellClick, onPlayAgain)`); `GameScreen` owns the state.
- `ui/theme/`: the only place colours, type, shapes and spacing are defined.

## UI rules
- Colours, type and shapes from `MaterialTheme` only. `Color(0x…)` only in `ui/theme/Color.kt`. Dynamic colour stays off.
- Spacing from `MaterialTheme.spacing`; no invented dp gaps, no fixed height on anything that holds text.
- Every user-facing string in `res/values/strings.xml` with its Hebrew in `res/values-iw/strings.xml`. Use placeholders, never glue sentences in Kotlin.
- `start`/`end`, never `left`/`right`.
- Modifier order: size, then `clickable`, then padding. Touch targets at least 48 dp.
- Each component has `@ThemePreviews` (light, dark, Hebrew, font 200%, 320 dp phone, tablet), wrapped in `TicTacToeTheme` and a `Surface`.

## State rules
- Say how long each value must live before choosing the API.
- The board must survive rotation and process death: `rememberSaveable` with `BoardSaver`, which stores it as a String. Never put a non-Bundle type in `rememberSaveable` without a Saver.
- Derived values (whose turn, the result, the winning line) are computed from the board, never stored separately.
- No ViewModel yet (lecture 7), no Navigation (lecture 6): this app has one screen.

## Don't
- Don't add libraries that are not in the version catalog without asking.
- Don't put game rules in composables.
- Don't commit secrets, `local.properties` or build output.
- Don't change SPEC.md acceptance criteria to make code pass.

## Before you say done
`./gradlew test` and `./gradlew assembleDebug` pass, `connectedDebugAndroidTest` passes on an emulator (CI runs the first two; the emulator run is done locally), and you list what still needs a human check on a device.
