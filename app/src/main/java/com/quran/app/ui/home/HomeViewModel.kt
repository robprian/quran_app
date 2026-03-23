package com.quran.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class PrayerTime(
    val name: String,
    val time: String     // "HH:mm"
)

data class HomeUiState(
    val currentPrayer: PrayerTime = PrayerTime("Fajr", "05:00"),
    val nextPrayer: PrayerTime    = PrayerTime("Dhuhr", "12:00"),
    val countdown: String         = "00:00:00",
    val prayerProgress: Int       = 3,
    val quranProgress: Int        = 2,
    val dhikrProgress: Int        = 1,
    val ayatOfDay: String         = "Indeed, with hardship will be ease.",
    val ayatReference: String     = "Ash-Sharh 94:6",
    val ayatArabic: String        = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Hard-coded demo prayer schedule (WIB, Jakarta)
    private val demoSchedule = listOf(
        PrayerTime("Fajr",   "04:30"),
        PrayerTime("Dhuhr",  "12:00"),
        PrayerTime("Ashar",  "15:30"),
        PrayerTime("Maghrib","18:00"),
        PrayerTime("Isya",   "19:15"),
    )

    init {
        startCountdown()
    }

    private fun startCountdown() {
        viewModelScope.launch {
            while (true) {
                updatePrayerState()
                delay(1_000L)
            }
        }
    }

    private fun updatePrayerState() {
        val cal  = Calendar.getInstance()
        val nowH = cal.get(Calendar.HOUR_OF_DAY)
        val nowM = cal.get(Calendar.MINUTE)
        val nowS = cal.get(Calendar.SECOND)
        val nowMinutes = nowH * 60 + nowM

        var currentPrayer = demoSchedule.last()
        var nextPrayer    = demoSchedule.first()

        for (i in demoSchedule.indices) {
            val pMin = prayerMinutes(demoSchedule[i].time)
            if (nowMinutes >= pMin) {
                currentPrayer = demoSchedule[i]
                nextPrayer    = demoSchedule[(i + 1) % demoSchedule.size]
            }
        }

        val nextMin    = prayerMinutes(nextPrayer.time)
        val diffMin    = if (nextMin > nowMinutes) nextMin - nowMinutes
                         else (24 * 60 - nowMinutes) + nextMin
        val diffSec    = diffMin * 60 - nowS
        val hh         = diffSec / 3600
        val mm         = (diffSec % 3600) / 60
        val ss         = diffSec % 60
        val countdown  = "%02d:%02d:%02d".format(hh, mm, ss)

        _uiState.value = _uiState.value.copy(
            currentPrayer = currentPrayer,
            nextPrayer    = nextPrayer,
            countdown     = countdown,
        )
    }

    private fun prayerMinutes(time: String): Int {
        val (h, m) = time.split(":").map { it.toInt() }
        return h * 60 + m
    }

    fun incrementPrayerProgress()  { _uiState.value = _uiState.value.copy(prayerProgress = (_uiState.value.prayerProgress + 1).coerceAtMost(5)) }
    fun incrementQuranProgress()   { _uiState.value = _uiState.value.copy(quranProgress  = (_uiState.value.quranProgress  + 1).coerceAtMost(3)) }
    fun incrementDhikrProgress()   { _uiState.value = _uiState.value.copy(dhikrProgress  = (_uiState.value.dhikrProgress  + 1).coerceAtMost(2)) }
}
