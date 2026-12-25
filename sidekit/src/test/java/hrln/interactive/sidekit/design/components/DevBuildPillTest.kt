package hrln.interactive.sidekit.design.components

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hrln.interactive.sidekit.design.R
import hrln.interactive.sidekit.design.theme.SidekitTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [31])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DevBuildPillTest {
    @get:Rule val compose = createComposeRule()

    private val description get() = "Development build"

    @Test
    fun stableBuildsCarryNoMarker() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("", context.getString(R.string.sk_build_label))
    }

    @Test
    fun thePillIsSpokenAsOneLabel() {
        compose.setContent { SidekitTheme { DevBuildPill("DEV") } }
        compose.onNodeWithContentDescription(description).assertIsDisplayed()
    }

    @Test
    fun theMarkerDrawsNothingWithoutALabel() {
        compose.setContent { SidekitTheme { DevBuildPill() } }
        compose.onAllNodesWithContentDescription(description).assertCountEquals(0)
    }
}
