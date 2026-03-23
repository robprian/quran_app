package com.quran.app.domain.model

data class AyahItem(
    val globalNumber: Int,          // 1–6236 (for audio URL)
    val numberInSurah: Int,         // 1-based verse number
    val arabicText: String,
    val translation: String,
    val surahNumber: Int,
    val surahName: String,
    val audioUrl: String,
    val isBookmarked: Boolean = false
)
