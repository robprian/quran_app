package com.quran.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.app.ui.theme.IslamicGold
import com.quran.app.ui.theme.neu

/**
 * Neumorphic button that debosses (sinks) when pressed.
 *
 * @param onClick        Called when tapped
 * @param modifier       Layout modifier
 * @param text           Optional label
 * @param icon           Optional leading icon composable
 * @param isPrimary      If true, uses gold accent background
 * @param cornerRadius   Corner radius
 * @param contentPadding Internal padding
 */
@Composable
fun NeumorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: @Composable (() -> Unit)? = null,
    isPrimary: Boolean = false,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "btn_scale"
    )

    val bg    = if (isPrimary) IslamicGold else MaterialTheme.neu.background
    val light = if (isPrimary) Color(0xFFEDD25E) else MaterialTheme.neu.lightShadow
    val dark  = if (isPrimary) Color(0xFFB8960C) else MaterialTheme.neu.darkShadow

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .neumorphicShadow(
                cornerRadius    = cornerRadius,
                isPressed       = isPressed,
                shadowBlur      = if (isPressed) 6.dp else 10.dp,
                shadowOffset    = if (isPressed) 3.dp else 6.dp,
                backgroundColor = bg,
                lightShadow     = light,
                darkShadow      = dark,
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication        = null,
                onClick           = onClick
            )
            .padding(contentPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.invoke()
            if (icon != null && text != null) Spacer(Modifier.width(8.dp))
            if (text != null) {
                Text(
                    text       = text,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = if (isPrimary) Color.White else MaterialTheme.neu.textPrimary
                )
            }
        }
    }
}
