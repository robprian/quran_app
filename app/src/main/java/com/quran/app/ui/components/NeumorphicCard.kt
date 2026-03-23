package com.quran.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quran.app.ui.theme.neu

/**
 * Draws a neumorphic shadow behind a composable.
 *
 * Uses [android.graphics.BlurMaskFilter] for true soft-shadow blur.
 * Draws a light shadow (top-left) and a dark shadow (bottom-right),
 * then fills the background to reveal only the peaking shadow edges.
 *
 * @param cornerRadius   Corner radius of the rounded rect
 * @param isPressed      If true, inverts shadow (debossed / pressed state)
 * @param shadowBlur     Blur radius of both shadows
 * @param shadowOffset   Offset of both shadows
 * @param backgroundColor Background colour of the card surface
 * @param lightShadow    Light shadow colour
 * @param darkShadow     Dark shadow colour
 */
fun Modifier.neumorphicShadow(
    cornerRadius: Dp = 16.dp,
    isPressed: Boolean = false,
    shadowBlur: Dp = 12.dp,
    shadowOffset: Dp = 8.dp,
    backgroundColor: Color,
    lightShadow: Color,
    darkShadow: Color,
): Modifier = this.drawBehind {
    val blurPx   = shadowBlur.toPx()
    val offsetPx = if (isPressed) -(shadowOffset.toPx() * 0.5f) else shadowOffset.toPx()
    val radPx    = cornerRadius.toPx()

    drawIntoCanvas { canvas ->
        // ── Dark shadow (bottom-right in normal, top-left when pressed) ──
        val darkPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color       = darkShadow.toArgb()
            maskFilter  = android.graphics.BlurMaskFilter(
                blurPx,
                android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }
        canvas.nativeCanvas.drawRoundRect(
            offsetPx, offsetPx,
            size.width + offsetPx, size.height + offsetPx,
            radPx, radPx,
            darkPaint
        )

        // ── Light shadow (top-left in normal, bottom-right when pressed) ──
        val lightPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color       = lightShadow.toArgb()
            maskFilter  = android.graphics.BlurMaskFilter(
                blurPx,
                android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }
        canvas.nativeCanvas.drawRoundRect(
            -offsetPx, -offsetPx,
            size.width - offsetPx, size.height - offsetPx,
            radPx, radPx,
            lightPaint
        )
    }

    // ── Solid background fill covers the center, leaving only edges ──
    val bgPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color       = backgroundColor.toArgb()
    }
    drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawRoundRect(
            0f, 0f, size.width, size.height,
            radPx, radPx,
            bgPaint
        )
    }
}

/**
 * A card composable with a neumorphic (soft-shadow) appearance.
 *
 * @param modifier       Layout modifier
 * @param cornerRadius   Corner radius (16–24dp recommended)
 * @param isPressed      Draws an inward (debossed) shadow when true
 * @param shadowBlur     Blur spread of shadows
 * @param shadowOffset   Distance of shadows
 * @param content        Content inside the card
 */
@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    isPressed: Boolean = false,
    shadowBlur: Dp = 12.dp,
    shadowOffset: Dp = 8.dp,
    innerPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val bg    = MaterialTheme.neu.background
    val light = MaterialTheme.neu.lightShadow
    val dark  = MaterialTheme.neu.darkShadow

    Box(
        modifier = modifier
            .neumorphicShadow(
                cornerRadius    = cornerRadius,
                isPressed       = isPressed,
                shadowBlur      = shadowBlur,
                shadowOffset    = shadowOffset,
                backgroundColor = bg,
                lightShadow     = light,
                darkShadow      = dark,
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .padding(innerPadding),
        content = content
    )
}
