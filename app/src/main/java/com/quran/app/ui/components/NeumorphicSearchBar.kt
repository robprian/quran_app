package com.quran.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quran.app.ui.theme.neu

/**
 * Debossed (inset) neumorphic search bar.
 *
 * Uses [neumorphicShadow] with [isPressed] = true to render
 * an inward-sunken appearance typical for input fields.
 */
@Composable
fun NeumorphicSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search surah…",
    modifier: Modifier = Modifier,
) {
    val neu = MaterialTheme.neu

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .neumorphicShadow(
                cornerRadius    = 26.dp,
                isPressed       = true,          // inset / debossed look
                shadowBlur      = 8.dp,
                shadowOffset    = 5.dp,
                backgroundColor = neu.background,
                lightShadow     = neu.lightShadow,
                darkShadow      = neu.darkShadow,
            )
            .clip(RoundedCornerShape(26.dp))
            .background(neu.background)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector        = Icons.Rounded.Search,
                contentDescription = "search",
                tint               = neu.textHint,
                modifier           = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value         = query,
                onValueChange = onQueryChange,
                singleLine    = true,
                textStyle     = TextStyle(
                    color    = neu.textPrimary,
                    fontSize = 15.sp
                ),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text     = placeholder,
                            color    = neu.textHint,
                            fontSize = 15.sp
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
