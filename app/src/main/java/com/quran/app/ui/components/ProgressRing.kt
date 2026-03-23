package com.quran.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.app.ui.theme.IslamicGold
import com.quran.app.ui.theme.neu

/**
 * Circular progress ring with animated arc, completion label, and item label.
 *
 * @param current   Items completed (e.g. 5)
 * @param total     Total items (e.g. 5)
 * @param label     Short label underneath (e.g. "Prayer")
 * @param accentColor Arc colour (defaults to Islamic gold)
 * @param size      Diameter of the ring
 * @param strokeWidth Width of the arc stroke
 */
@Composable
fun ProgressRing(
    current: Int,
    total: Int,
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = IslamicGold,
    size: Dp = 72.dp,
    strokeWidth: Dp = 6.dp,
) {
    val neu = MaterialTheme.neu
    val fraction = if (total == 0) 0f else current.toFloat() / total.toFloat()

    val animatedFraction by animateFloatAsState(
        targetValue    = fraction,
        animationSpec  = tween(durationMillis = 800),
        label          = "progress_ring"
    )

    Column(
        modifier             = modifier,
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(size)) {
                val strokePx = strokeWidth.toPx()
                val inset    = strokePx / 2f
                val arcRect  = Size(this.size.width - strokePx, this.size.height - strokePx)
                val topLeft  = Offset(inset, inset)

                // Track
                drawArc(
                    color       = neu.darkShadow.copy(alpha = 0.25f),
                    startAngle  = -90f,
                    sweepAngle  = 360f,
                    useCenter   = false,
                    topLeft     = topLeft,
                    size        = arcRect,
                    style       = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                // Filled arc
                drawArc(
                    color       = accentColor,
                    startAngle  = -90f,
                    sweepAngle  = 360f * animatedFraction,
                    useCenter   = false,
                    topLeft     = topLeft,
                    size        = arcRect,
                    style       = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
            Text(
                text       = "$current/$total",
                fontSize   = 12.sp,
                fontWeight = FontWeight.Bold,
                color      = neu.textPrimary,
            )
        }
        Text(
            text     = label,
            fontSize = 11.sp,
            color    = neu.textSecondary,
        )
    }
}
