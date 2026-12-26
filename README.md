# Tic Tac Toe (A1)

Assignment 1 of Mobile Application Development (681180), Colman College.
A two-player Tic Tac Toe game in Jetpack Compose and Material 3: X starts, the screen shows whose turn it is, then the result (X wins, O wins or a draw) and a **Play again** button. The board survives rotation.

See [SPEC.md](SPEC.md) for the behaviour and acceptance checks, [CLAUDE.md](CLAUDE.md) for the agent's rules and [REVIEW_LOG.md](REVIEW_LOG.md) for what was caught in review.

## Screen recording
▶ **[1–3 minute demo](ADD-LINK-HERE)**: a game to a win, a draw, rotating mid-game, dark mode and Hebrew.

## Run it
1. Android Studio (current stable) with an emulator or phone on **API 33 or newer**.
2. Open this folder, let Gradle sync, press **Run ▶**.

From a terminal:
```
./gradlew assembleDebug   # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew test            # unit tests for the game rules
./gradlew connectedDebugAndroidTest   # plays the app on a running emulator or phone (also: right-click androidTest › Run in Android Studio)
```

## Try every configuration
```
adb shell cmd uimode night yes                                          # dark mode
adb shell settings put system font_scale 2.0                            # font 200%
adb shell cmd locale set-app-locales dev.yoav7000.tictactoe --locales he  # Hebrew, this app only
```
Undo: `night no`, `font_scale 1.0`, `--locales en-US`.

## How it is built
| Part | Where |
|---|---|
| Game rules (pure Kotlin, unit tested) | `app/src/main/java/.../game/Board.kt`, `app/src/test/.../BoardTest.kt` |
| Screen, state that survives rotation | `ui/GameScreen.kt` (`rememberSaveable` + `BoardSaver`) |
| Board and cells (48 dp targets, TalkBack labels) | `ui/BoardGrid.kt` |
| Theme: colours light/dark, spacing, shapes | `ui/theme/` |
| Six-configuration previews | `ui/preview/ThemePreviews.kt` |
| On-device tests: turns, win, draw, Play again, rotation; screenshots | `app/src/androidTest/.../GameFlowTest.kt`, `ScreenshotTest.kt` |
| CI: unit tests and the debug APK | `.github/workflows/android.yml` |
| Strings in English and Hebrew | `res/values/strings.xml`, `res/values-he/strings.xml` |

## Submission
Public repo, tag `a1` on the submitted commit, link on Moodle. See [AI_DECLARATION.md](AI_DECLARATION.md).
