package com.example.youtubefeed.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp

/**
 * A quiet, deliberate design language. Generous negative space, a single calm accent, and motion
 * that eases rather than snaps — the interface should recede so the content can breathe.
 */

/** Spacing scale. `screen` is the standard horizontal margin used on every screen edge. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 48.dp
    val screen = 20.dp
}

/** Motion durations and easing — slow enough to feel composed, never bouncy. */
object Motion {
    const val quick = 180
    const val medium = 300
    const val slow = 420

    /** Material 3 "emphasized" curve: a gentle settle. */
    val easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

/**
 * A soft breathing pulse for loading placeholders — calmer than a sweeping shimmer, in keeping
 * with the restrained feel. Draws the surface dimmed and slowly eased between two alphas.
 */
@Composable
fun Modifier.breathing(): Modifier {
    val transition = rememberInfiniteTransition(label = "breathing")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = Motion.easing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathing-alpha",
    )
    val color = MaterialTheme.colorScheme.surfaceContainerHighest
    return this.drawWithContent {
        drawRect(color = color, alpha = alpha)
    }
}
