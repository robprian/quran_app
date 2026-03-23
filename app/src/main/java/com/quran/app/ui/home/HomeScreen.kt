package com.quran.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quran.app.ui.components.NeumorphicCard
import com.quran.app.ui.components.ProgressRing
import com.quran.app.ui.theme.IslamicGold
import com.quran.app.ui.theme.neu

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToQuran: () -> Unit,
    onNavigateToDuas: () -> Unit   = {},
    onNavigateToQibla: () -> Unit  = {},
    onNavigateToSchedule: () -> Unit = {},
    onNavigateMosque: () -> Unit   = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val neu   = MaterialTheme.neu
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(neu.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ── Header ─────────────────────────────────────────────────
            AnimatedVisibility(visible, enter = fadeIn() + slideInVertically { -40 }) {
                Row(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment   = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Assalamu'alaikum",
                            fontSize   = 13.sp,
                            color      = neu.textSecondary
                        )
                        Text(
                            "Quran App",
                            fontSize   = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color      = neu.textPrimary
                        )
                    }
                    NeumorphicCard(
                        cornerRadius = 16.dp,
                        innerPadding = 10.dp,
                        modifier     = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint     = IslamicGold,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // ── Prayer Time Card ───────────────────────────────────────
            AnimatedVisibility(visible, enter = fadeIn() + slideInVertically { -20 }) {
                PrayerTimeCard(state)
            }

            // ── Quick Menu ─────────────────────────────────────────────
            Text(
                "Quick Access",
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color      = neu.textSecondary
            )
            AnimatedVisibility(visible, enter = fadeIn()) {
                QuickMenuGrid(
                    onNavigateToQuran    = onNavigateToQuran,
                    onNavigateToDuas     = onNavigateToDuas,
                    onNavigateToQibla    = onNavigateToQibla,
                    onNavigateToSchedule = onNavigateToSchedule,
                    onNavigateMosque     = onNavigateMosque,
                )
            }

            // ── Daily Progress ─────────────────────────────────────────
            Text(
                "Daily Progress",
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color      = neu.textSecondary
            )
            AnimatedVisibility(visible, enter = fadeIn()) {
                DailyProgressCard(state)
            }

            // ── Ayat of the Day ────────────────────────────────────────
            Text(
                "Ayat of the Day",
                fontSize   = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color      = neu.textSecondary
            )
            AnimatedVisibility(visible, enter = fadeIn() + slideInVertically { 20 }) {
                AyatOfDayCard(state)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ─── Prayer Time Card ──────────────────────────────────────────────────────

@Composable
private fun PrayerTimeCard(state: HomeUiState) {
    val neu = MaterialTheme.neu
    NeumorphicCard(
        modifier     = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        innerPadding = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            IslamicGold.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.Top
                ) {
                    Column {
                        Text(
                            "Current Prayer",
                            fontSize = 12.sp,
                            color    = neu.textSecondary
                        )
                        Text(
                            state.currentPrayer.name,
                            fontSize   = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color      = IslamicGold
                        )
                        Text(
                            state.currentPrayer.time,
                            fontSize = 16.sp,
                            color    = neu.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Next: ${state.nextPrayer.name}",
                            fontSize = 12.sp,
                            color    = neu.textSecondary
                        )
                        Text(
                            state.nextPrayer.time,
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color      = neu.textPrimary
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Divider(color = neu.darkShadow.copy(alpha = 0.2f))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        "Time until ${state.nextPrayer.name}",
                        fontSize = 12.sp,
                        color    = neu.textSecondary
                    )
                    Text(
                        state.countdown,
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color      = IslamicGold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

// ─── Quick Menu Grid ────────────────────────────────────────────────────────

private data class MenuItem(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun QuickMenuGrid(
    onNavigateToQuran: () -> Unit,
    onNavigateToDuas: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateMosque: () -> Unit,
) {
    val items = listOf(
        MenuItem("Qur'an", Icons.Rounded.MenuBook, onNavigateToQuran),
        MenuItem("Daily Duas", Icons.Rounded.SelfImprovement, onNavigateToDuas),
        MenuItem("Qibla", Icons.Rounded.Explore, onNavigateToQibla),
        MenuItem("Schedule", Icons.Rounded.Schedule, onNavigateToSchedule),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { item ->
                    QuickMenuTile(
                        label    = item.label,
                        icon     = item.icon,
                        onClick  = item.onClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickMenuTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = MaterialTheme.neu
    NeumorphicCard(
        modifier     = modifier
            .height(90.dp)
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        innerPadding = 0.dp,
    ) {
        Column(
            modifier            = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = IslamicGold, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = neu.textPrimary, textAlign = TextAlign.Center)
        }
    }
}

// ─── Daily Progress ──────────────────────────────────────────────────────────

@Composable
private fun DailyProgressCard(state: HomeUiState) {
    NeumorphicCard(
        modifier     = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProgressRing(current = state.prayerProgress,  total = 5, label = "Prayer")
            ProgressRing(current = state.quranProgress,   total = 3, label = "Qur'an")
            ProgressRing(current = state.dhikrProgress,   total = 2, label = "Dhikr")
        }
    }
}

// ─── Ayat of the Day ─────────────────────────────────────────────────────────

@Composable
private fun AyatOfDayCard(state: HomeUiState) {
    val neu = MaterialTheme.neu
    NeumorphicCard(
        modifier     = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Arabic
            Text(
                text      = state.ayatArabic,
                fontSize  = 26.sp,
                color     = neu.textPrimary,
                textAlign = TextAlign.End,
                modifier  = Modifier.fillMaxWidth(),
                lineHeight = 40.sp,
                fontWeight = FontWeight.Medium,
            )
            Divider(color = IslamicGold.copy(alpha = 0.3f))
            // Translation
            Text(
                text      = "\"${state.ayatOfDay}\"",
                fontSize  = 14.sp,
                color     = neu.textSecondary,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth(),
            )
            Text(
                text      = "— ${state.ayatReference}",
                fontSize  = 12.sp,
                color     = IslamicGold,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth(),
            )
        }
    }
}
