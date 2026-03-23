package com.quran.app.data.repository

import com.quran.app.data.api.AlQuranService
import com.quran.app.data.api.ayahAudioUrl
import com.quran.app.data.local.BookmarkDao
import com.quran.app.data.local.BookmarkEntity
import com.quran.app.domain.model.AyahItem
import com.quran.app.domain.model.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

class QuranRepository(
    private val api: AlQuranService,
    private val bookmarkDao: BookmarkDao,
) {

    // ─── Surah list ───────────────────────────────────────────────────────

    suspend fun getAllSurahs(): Result<List<SurahInfo>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAllSurahs()
            val surahs   = response.data.map { dto ->
                SurahInfo(
                    number      = dto.number,
                    arabicName  = dto.name,
                    englishName = dto.englishName,
                    translation = dto.englishNameTranslation,
                    totalAyahs  = dto.numberOfAyahs,
                    type        = dto.revelationType
                )
            }
            Result.Success(surahs)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error")
        }
    }

    // ─── Surah ayahs (Arabic + translation merged) ────────────────────────

    suspend fun getSurahAyahs(surahNumber: Int): Result<List<AyahItem>> =
        withContext(Dispatchers.IO) {
            try {
                val arabicResp  = api.getSurahArabic(surahNumber)
                val transResp   = api.getSurahTranslation(surahNumber)
                val arabicAyahs = arabicResp.data.ayahs
                val transAyahs  = transResp.data.ayahs
                val surahName   = arabicResp.data.englishName

                val items = arabicAyahs.mapIndexed { index, ayahDto ->
                    AyahItem(
                        globalNumber  = ayahDto.number,
                        numberInSurah = ayahDto.numberInSurah,
                        arabicText    = ayahDto.text,
                        translation   = transAyahs.getOrNull(index)?.text ?: "",
                        surahNumber   = surahNumber,
                        surahName     = surahName,
                        audioUrl      = ayahAudioUrl(ayahDto.number)
                    )
                }
                Result.Success(items)
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error")
            }
        }

    // ─── Bookmarks ─────────────────────────────────────────────────────────

    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    fun isBookmarked(surahNumber: Int, ayahNumber: Int): Flow<Boolean> =
        bookmarkDao.isBookmarked("$surahNumber:$ayahNumber")

    suspend fun toggleBookmark(ayah: AyahItem) {
        val id = "${ayah.surahNumber}:${ayah.numberInSurah}"
        if (ayah.isBookmarked) {
            bookmarkDao.delete(id)
        } else {
            bookmarkDao.insert(
                BookmarkEntity(
                    id           = id,
                    surahNumber  = ayah.surahNumber,
                    surahName    = ayah.surahName,
                    ayahNumber   = ayah.numberInSurah,
                    arabicText   = ayah.arabicText,
                    translation  = ayah.translation,
                )
            )
        }
    }
}
