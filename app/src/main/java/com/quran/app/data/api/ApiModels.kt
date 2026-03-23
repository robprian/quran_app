package com.quran.app.data.api

import com.google.gson.annotations.SerializedName

// ─── Wrapper ────────────────────────────────────────────────────────────────

data class ApiResponse<T>(
    val code: Int,
    val status: String,
    val data: T
)

// ─── Surah list ─────────────────────────────────────────────────────────────

data class SurahDto(
    val number: Int,
    val name: String,           // Arabic name  بقرة
    @SerializedName("englishName")
    val englishName: String,    // "Al-Baqara"
    @SerializedName("englishNameTranslation")
    val englishNameTranslation: String,
    @SerializedName("numberOfAyahs")
    val numberOfAyahs: Int,
    @SerializedName("revelationType")
    val revelationType: String  // "Medinan" | "Meccan"
)

// ─── Surah detail (Arabic + optional edition) ────────────────────────────────

data class SurahDetailDto(
    val number: Int,
    val name: String,
    @SerializedName("englishName")
    val englishName: String,
    @SerializedName("englishNameTranslation")
    val englishNameTranslation: String,
    @SerializedName("revelationType")
    val revelationType: String,
    val ayahs: List<AyahDto>
)

data class AyahDto(
    val number: Int,            // global ayah number (1–6236)
    val text: String,           // text in the edition's script
    @SerializedName("numberInSurah")
    val numberInSurah: Int,
    val juz: Int,
    val page: Int
)

// ─── Multiple-edition response ────────────────────────────────────────────────
// Used when fetching both Arabic + translation in one call
// endpoint: /surah/{id}/editions/quran-uthmani,en.asad

data class SurahEditionsDto(
    val number: Int,
    val name: String,
    @SerializedName("englishName")
    val englishName: String,
    @SerializedName("numberOfAyahs")
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>,
    val edition: EditionDto
)

data class EditionDto(
    val identifier: String,
    val language: String,
    val name: String,
    val type: String            // "quran" | "translation"
)
