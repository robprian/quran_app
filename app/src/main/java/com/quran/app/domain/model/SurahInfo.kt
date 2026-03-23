package com.quran.app.domain.model

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val translation: String,
    val totalAyahs: Int,
    val type: String   // "Meccan" | "Medinan"
)
