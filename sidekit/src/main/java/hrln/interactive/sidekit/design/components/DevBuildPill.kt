package hrln.interactive.sidekit.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hrln.interactive.sidekit.design.R
import hrln.interactive.sidekit.design.theme.SidekitTheme
import hrln.interactive.sidekit.design.theme.contentColorFor

/**
 * The dev build's marker: a small "DEV" pill in the corner of a landing header.
 *
 * The label comes from `sk_build_label`; stable builds leave it empty (the library default) and
 * draw nothing, so recorded screenshots stay unchanged. It is a marker, not a control: no click,
 * no focus (it stays out of the D-pad order), and a single spoken label rather than spelling out
 * the letters.
 */
@Composable
fun DevBuildPill(label: String, modifier: Modifier = Modifier) {
    val background = SidekitTheme.colors.surfaceA4
    val description = stringResource(R.string.sk_build_pill_description)
    Box(
        modifier
            .clip(SidekitTheme.shapes.control)
            .background(background)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = description }
    ) {
        SidekitText(
            text = label,
            // `tiny` with a little tracking reads as a tag rather than as a word in the header.
            style = SidekitTheme.typography.tiny.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp
            ),
            color = SidekitTheme.colors.contentColorFor(background)
        )
    }
}

/**
 * Draws [DevBuildPill] when the app overrode `sk_build_label`, and nothing in a stable build.
 * Custom headers call this directly because the SDK cannot draw their title; a shared title
 * header is handled by `SidekitScaffold(landing = true)`.
 */
@Composable
fun DevBuildPill(modifier: Modifier = Modifier) {
    val label = stringResource(R.string.sk_build_label)
    if (label.isNotEmpty()) DevBuildPill(label, modifier)
}
