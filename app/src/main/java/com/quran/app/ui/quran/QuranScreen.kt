package com.quran.app.ui.quran

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quran.app.domain.model.SurahInfo
import com.quran.app.ui.components.NeumorphicCard
import com.quran.app.ui.components.NeumorphicSearchBar
import com.quran.app.ui.theme.IslamicGold
import com.quran.app.ui.theme.neu

@Composable
fun QuranScreen(
    viewModel: QuranViewModel,
    onSurahClick: (SurahInfo) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val neu   = MaterialTheme.neu

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(neu.background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        // ── Title ─────────────────────────────────────────────────────
        Text(
            "Al-Qur'an",
            fontSize   = 26.sp,
            fontWeight = FontWeight.Bold,
            color      = neu.textPrimary
        )
        Text(
            "114 Surahs",
            fontSize = 13.sp,
            color    = neu.textSecondary
        )

        Spacer(Modifier.height(20.dp))

        // ── Search ────────────────────────────────────────────────────
        NeumorphicSearchBar(
            query         = state.searchQuery,
            onQueryChange = viewModel::onSearch,
        )

        Spacer(Modifier.height(20.dp))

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
                    ErrorCard(
                        message = state.error!!,
                        onRetry = viewModel::retry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement    = Arrangement.spacedBy(12.dp),
                        contentPadding         = PaddingValues(bottom = 32.dp),
                    ) {
                        itemsIndexed(
                            items = state.filtered,
                            key   = { _, s -> s.number }
                        ) { _, surah ->
                            SurahListItem(
                                surah   = surah,
                                onClick = { onSurahClick(surah) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Surah List Item ─────────────────────────────────────────────────────────

@Composable
private fun SurahListItem(surah: SurahInfo, onClick: () -> Unit) {
    val neu = MaterialTheme.neu
    NeumorphicCard(
        modifier     = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 18.dp,
        innerPadding = 0.dp,
        shadowBlur   = 8.dp,
        shadowOffset = 5.dp,
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Surah number badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IslamicGold.copy(alpha = 0.12f))
            ) {
                Text(
                    surah.number.toString(),
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = IslamicGold
                )
            }

            Spacer(Modifier.width(14.dp))

            // Names
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    surah.englishName,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = neu.textPrimary,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        surah.translation,
                        fontSize = 12.sp,
                        color    = neu.textSecondary,
                        maxLines = 1,
                    )
                    Text("·", fontSize = 12.sp, color = neu.textHint)
                    Text(
                        surah.type,
                        fontSize = 12.sp,
                        color    = neu.textHint,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Arabic name + verse count
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    surah.arabicName,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color      = IslamicGold,
                )
                Text(
                    "${surah.totalAyahs} Ayahs",
                    fontSize = 11.sp,
                    color    = neu.textSecondary,
                )
            }
        }
    }
}

// ─── Error Card ──────────────────────────────────────────────────────────────

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val neu = MaterialTheme.neu
    Column(
        modifier            = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Failed to load surahs", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = neu.textPrimary)
        Text(message, fontSize = 13.sp, color = neu.textSecondary)
        NeumorphicCard(
            modifier  = Modifier.clickable(onClick = onRetry),
            cornerRadius = 14.dp,
            innerPadding = 12.dp,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Refresh, null, tint = IslamicGold)
                Spacer(Modifier.width(8.dp))
                Text("Retry", fontWeight = FontWeight.Medium, color = neu.textPrimary)
            }
        }
    }
}
