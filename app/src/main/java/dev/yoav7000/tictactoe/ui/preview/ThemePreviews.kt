package dev.yoav7000.tictactoe.ui.preview

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.content.res.Configuration.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview

/** Six configurations on one annotation: light, dark, Hebrew, font 200%, a 320 dp phone and a tablet. */
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL, showBackground = true)
@Preview(name = "Hebrew", locale = "he", showBackground = true)
@Preview(name = "Font 200%", fontScale = 2f, showBackground = true)
@Preview(name = "Small phone", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "Tablet", device = "spec:width=1280dp,height=800dp,dpi=240", showBackground = true)
annotation class ThemePreviews
