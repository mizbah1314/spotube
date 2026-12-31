/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.core.ui.theming

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composeunstyled.Text

/**
 * Mizbah fork ("ekdom new modern", Phase 1): every fork-only visual constant lives here so
 * upstream merges stay survivable. Shell files only reference these tokens; changing the
 * fork look means editing this one file (plus the baked-in default theme values in
 * BuiltInThemes.kt, which mirror the same palette for component-level styling).
 */
object ForkStyle {
    /** Gap between the window edge and the floating shell panels. */
    val ShellPadding = 12.dp

    /** Gap between floating shell panels (sidebar / content / player). */
    val PanelGap = 12.dp

    val PanelShape: RoundedCornerShape = RoundedCornerShape(24.dp)
    val PlayerShape: RoundedCornerShape = RoundedCornerShape(28.dp)
    val PillShape: RoundedCornerShape = RoundedCornerShape(999.dp)
    val ArtworkShape: RoundedCornerShape = RoundedCornerShape(16.dp)

    val Violet = Color(0xFF8B5CFF)
    val Cyan = Color(0xFF38BDF8)

    /** Violet -> cyan, the fork's signature accent gradient. */
    val AccentGradient: Brush = Brush.linearGradient(listOf(Violet, Cyan))

    // Phase 2 content-surface tokens.
    val CardShape: RoundedCornerShape = RoundedCornerShape(20.dp)
    val CardArtworkShape: RoundedCornerShape = RoundedCornerShape(16.dp)
    val TrackArtworkShape: RoundedCornerShape = RoundedCornerShape(12.dp)
    val TrackArtworkSize = 56.dp
    val CollectionArtworkSize = 240.dp
    val CollectionCompactArtworkSize = 128.dp
    val CarouselHeight = 360.dp
    val CarouselCompactHeight = 240.dp
    /** Minimum coverflow tilt; the slot default (12) reads almost flat. */
    const val CarouselMinAngle = 26f
    val CardHoverLift = (-6).dp
    const val CardHoverScale = 1.03f
    val CardRingWidth = 1.5.dp

    /** Bottom scrim over card artwork so overlaid actions stay legible. */
    val ArtworkScrimBrush: Brush = Brush.verticalGradient(
        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
    )

    // Phase 3 motion / player / chip tokens.
    /** Slightly bouncy spring for card hover lift/scale (Phase 3). */
    val HoverSpringFloat = spring<Float>(
        dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
    val HoverSpringDp = spring<Dp>(
        dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
    /** One full nebula hue-drift leg; slow on purpose (Phase 3). */
    const val BackgroundDriftMillis = 36_000
    val ProgressRingWidth = 4.dp
    val ProgressRingInset = 12.dp

    /** Gradient wash behind the currently playing track row. */
    val PlayingRowBrush: Brush = Brush.horizontalGradient(
        listOf(Violet.copy(alpha = 0.28f), Cyan.copy(alpha = 0.12f), Color.Transparent)
    )
}

/** Full-window violet-nebula backdrop behind the floating shell panels. */
@Composable
fun forkBackgroundBrush(): Brush {
    val light = isLightAppearance()
    return remember(light) {
        if (light) {
            Brush.radialGradient(
                colors = listOf(Color(0xFFC4B5FD), Color(0xFFE9E4FB), Color(0xFFF6F2FF)),
                center = Offset(0f, 0f),
                radius = 1600f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xFF4C1D95), Color(0xFF1E1445), Color(0xFF070512)),
                center = Offset(0f, 0f),
                radius = 1600f
            )
        }
    }
}

/** Translucent glass fill for floating panels; the nebula backdrop reads through it. */
@Composable
fun forkGlassBrush(): Brush {
    val light = isLightAppearance()
    return remember(light) {
        if (light) {
            Brush.linearGradient(listOf(Color(0xCCFFFFFF), Color(0x99EDE9FE)))
        } else {
            Brush.linearGradient(listOf(Color(0xD9241547), Color(0xCC120C2A)))
        }
    }
}

@Composable
fun forkGlassBorderColor(): Color =
    if (isLightAppearance()) Color(0x66FFFFFF) else Color(0x40A78BFA)

/**
 * Detached glass panel: clipped to [shape], glass fill, hairline violet border.
 * Apply before padding inside the panel; outer margins come from the caller.
 */
@Composable
fun Modifier.forkGlassPanel(shape: RoundedCornerShape = ForkStyle.PanelShape): Modifier {
    val borderColor = forkGlassBorderColor()
    return this
        .clip(shape)
        .background(forkGlassBrush())
        // Border drawn after the content: screens/player paint their own opaque
        // background inside the panel and would otherwise cover a modifier border.
        .drawWithContent {
            drawContent()
            val radius = shape.topStart.toPx(size, this)
            drawRoundRect(
                color = borderColor,
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = 1.dp.toPx())
            )
        }
}

/**
 * Phase 3 animated nebula backdrop: the violet glow slowly drifts toward cyan and back.
 * The animated phase is read only inside [drawBehind], so each frame invalidates the draw
 * phase of this one box instead of recomposing the shell. One leg takes
 * [ForkStyle.BackgroundDriftMillis]; the gradient itself is a single radial draw.
 */
@Composable
fun Modifier.forkAnimatedBackground(): Modifier {
    val light = isLightAppearance()
    val transition = rememberInfiniteTransition(label = "fork-nebula")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(ForkStyle.BackgroundDriftMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fork-nebula-phase"
    )
    return this.drawBehind {
        val drift = phase.value
        val colors = if (light) {
            listOf(
                lerp(Color(0xFFC4B5FD), Color(0xFFA5F3FC), drift),
                Color(0xFFE9E4FB),
                Color(0xFFF6F2FF)
            )
        } else {
            listOf(
                lerp(Color(0xFF4C1D95), Color(0xFF155E75), drift),
                lerp(Color(0xFF1E1445), Color(0xFF1E1B4B), drift),
                Color(0xFF070512)
            )
        }
        drawRect(
            brush = Brush.radialGradient(
                colors = colors,
                center = Offset(size.width * 0.25f * drift, size.height * 0.15f * drift),
                radius = maxOf(size.width, size.height) * 1.15f
            )
        )
    }
}

/**
 * Phase 3 glass filter chip (search type tabs / library tabs): gradient pill when
 * selected, translucent glass otherwise, spring scale on selection. Presentation only;
 * callers keep their existing state and callbacks.
 */
@Composable
fun ForkGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val light = isLightAppearance()
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = ForkStyle.HoverSpringFloat,
        label = "fork-chip-scale"
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(ForkStyle.PillShape)
            .background(if (selected) ForkStyle.AccentGradient else forkGlassBrush())
            .border(1.dp, forkGlassBorderColor(), ForkStyle.PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = when {
                selected -> Color.White
                light -> Color(0xFF2E1065)
                else -> Color(0xFFEDE9FE)
            }
        )
    }
}
