# REVIEW_LOG

What the agent (Claude Code) got wrong while building A1, how it was noticed and fixed, and the rule that prevents it next time.
Format from the course: Generated / Why wrong / Found by / Fix / Rule.

## 1 · Library versions that do not belong together
- **Generated:** a plan to take the newest Compose BOM from the Android docs (`2026.12.00`) and pair it with AGP 8.13 and compileSdk 36.
- **Why wrong:** a BOM that new expects a newer Android Gradle Plugin and compileSdk; mixing generations is a common cause of "minCompileSdk" and sync errors on a clean clone.
- **Found by:** reading the AGP release list next to the BOM page before writing `libs.versions.toml`.
- **Fix:** one coherent set from the same period (AGP 8.13.0, Kotlin 2.2.20, Compose BOM 2025.08.00, Gradle 8.14.3). Android Studio's AGP Upgrade Assistant can move them all forward together.
- **Rule:** CLAUDE.md, Don't: no library outside the version catalog; versions change together, never one at a time.

## 2 · Dead code in the game model
- **Generated:** `val Mark.other` ("the other player") in `game/Board.kt`.
- **Why wrong:** nothing used it; whose turn it is comes from counting marks on the board. Unused code is one more thing to explain at the walkthrough and can drift from the real rule.
- **Found by:** reading `Board.kt` line by line against SPEC.md before the first commit of code.
- **Fix:** removed it; `nextPlayer` is the only source of the turn.
- **Rule:** CLAUDE.md, State rules: derived values are computed from the board, never stored or duplicated.

## 3 · A resource qualifier copied from the template
- **Generated:** launcher icons in `res/mipmap-anydpi-v26/`.
- **Why wrong:** `-v26` means "API 26 and up", but minSdk is 33, so the qualifier says nothing and only adds noise (lint flags it as an obsolete SDK_INT qualifier).
- **Found by:** checking every res folder name against minSdk in `app/build.gradle.kts`.
- **Fix:** renamed to `res/mipmap-anydpi/`.
- **Rule:** review generated resource folders against minSdk; template habits are not requirements.

## 4 · Text marks that would clip at font 200%
- **Generated:** the first cell design drew X and O as `Text` in a large display style.
- **Why wrong:** text is sized in sp and grows with the user's font setting, but a cell's size comes from the board's width. On a 320 dp phone at 200%, a 45 sp glyph (about 90 dp) does not fit an ~80 dp cell, so the mark is cut.
- **Found by:** the "Font 200%" and "Small phone" configurations in the acceptance list, worked through before writing `BoardGrid.kt`.
- **Fix:** `MarkGlyph` draws X and O on a `Canvas` that scales with the cell; TalkBack still hears the mark through the cell's content description.
- **Rule:** CLAUDE.md, UI rules: no fixed height on anything that holds text; check Font 200% and Small phone previews.

<!-- Add your own findings from the emulator check below: rotation, Hebrew, dark, font 200%, TalkBack. -->
