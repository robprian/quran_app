package com.quran.app.ui.detail

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quran.app.domain.model.AyahItem
import com.quran.app.ui.components.NeumorphicCard
import com.quran.app.ui.theme.IslamicGold
import com.quran.app.ui.theme.SuccessGreen
import com.quran.app.ui.theme.neu

@Composable
fun SurahDetailScreen(
    viewModel: SurahDetailViewModel,
    surahNumber: Int,
    surahName: String,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val neu   = MaterialTheme.neu

    LaunchedEffect(surahNumber) {
        viewModel.load(surahNumber, surahName)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(neu.background)
    ) {
        // ── Top Bar ───────────────────────────────────────────────────
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                NeumorphicCard(cornerRadius = 14.dp, innerPadding = 8.dp) {
                    Icon(
                        Icons.Rounded.ArrowBackIos,
                        contentDescription = "Back",
                        tint     = neu.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    surahName,
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color      = neu.textPrimary
                )
                Text(
                    "${state.ayahs.size} Verses",
                    fontSize = 13.sp,
                    color    = neu.textSecondary
                )
            }
            // Basmala badge
            NeumorphicCard(cornerRadius = 12.dp, innerPadding = 8.dp) {
                Text("بِسْمِ اللَّهِ", fontSize = 13.sp, color = IslamicGold)
            }
        }

        // ── Content ───────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        color    = IslamicGold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.error != null -> {
                    Text(
                        "Error: ${state.error}",
                        color    = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding         = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement    = Arrangement.spacedBy(16.dp),
                    ) {
                        itemsIndexed(
                            items = state.ayahs,
                            key   = { _, a -> a.globalNumber }
                        ) { _, ayah ->
                            AyahCard(
                                ayah       = ayah,
                                isPlaying  = state.playingAyahNumber == ayah.numberInSurah,
                                onPlay     = { viewModel.playOrPauseAyah(ayah) },
                                onBookmark = { viewModel.toggleBookmark(ayah) },
                            )
                        }
                        item { Spacer(Modifier.height(32.dp)) }
                    }
                }
            }
        }
    }
}

// ─── Ayah Card ───────────────────────────────────────────────────────────────

@Composable
private fun AyahCard(
    ayah: AyahItem,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onBookmark: () -> Unit,
) {
    val neu = MaterialTheme.neu
    NeumorphicCard(
        modifier     = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        innerPadding = 0.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ── Verse number row ──────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Verse number badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            IslamicGold.copy(alpha = 0.12f),
                            shape = androidx.compose.foundation.shape.CircleShape
                        )
                ) {
                    Text(
                        ayah.numberInSurah.toString(),
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color      = IslamicGold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Bookmark button
                    IconButton(onClick = onBookmark, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector        = if (ayah.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint               = if (ayah.isBookmarked) IslamicGold else neu.textHint,
                            modifier           = Modifier.size(20.dp)
                        )
                    }
                    // Play button
                    IconButton(onClick = onPlay, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector        = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint               = if (isPlaying) SuccessGreen else IslamicGold,
                            modifier           = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Arabic text ───────────────────────────────────────────
            Text(
                text       = ayah.arabicText,
                fontSize   = 24.sp,
                color      = neu.textPrimary,
                textAlign  = TextAlign.End,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Medium,
                modifier   = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))
            Divider(color = neu.darkShadow.copy(alpha = 0.15f))
            Spacer(Modifier.height(10.dp))

            // ── Translation ───────────────────────────────────────────
            Text(
                text       = ayah.translation,
                fontSize   = 14.sp,
                color      = neu.textSecondary,
                lineHeight = 22.sp,
            )

            // Playing indicator
            AnimatedVisibility(visible = isPlaying) {
                Row(
                    modifier          = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint     = SuccessGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text("Playing…", fontSize = 11.sp, color = SuccessGreen)
                }
            }
        }
    }
}
