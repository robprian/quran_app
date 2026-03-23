package com.quran.app.data.api

import retrofit2.http.GET
import retrofit2.http.Path

interface AlQuranService {

    /** List all 114 surahs */
    @GET("surah")
    suspend fun getAllSurahs(): ApiResponse<List<SurahDto>>

    /** Full surah with Arabic text (Uthmani script) */
    @GET("surah/{number}/quran-uthmani")
    suspend fun getSurahArabic(
        @Path("number") number: Int
    ): ApiResponse<SurahDetailDto>

    /** Full surah with English translation */
    @GET("surah/{number}/en.asad")
    suspend fun getSurahTranslation(
        @Path("number") number: Int
    ): ApiResponse<SurahDetailDto>

    /** Audio URL (Alafasy) edition for a single surah
     *
     *  Actual MP3 URL pattern (CDN, no auth needed):
     *  https://cdn.islamic.network/quran/audio/128/ar.alafasy/{globalAyahNumber}.mp3
     *
     *  This endpoint is kept for metadata; audio URLs are constructed locally.
     */
    @GET("surah/{number}/ar.alafasy")
    suspend fun getSurahAudio(
        @Path("number") number: Int
    ): ApiResponse<SurahDetailDto>
}

/** Constructs the CDN MP3 URL for a given global ayah number */
fun ayahAudioUrl(globalAyahNumber: Int): String =
    "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"
