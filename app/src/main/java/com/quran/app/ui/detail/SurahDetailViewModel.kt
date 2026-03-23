package com.quran.app.ui.detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.quran.app.data.local.PreferencesManager
import com.quran.app.data.repository.QuranRepository
import com.quran.app.data.repository.Result
import com.quran.app.domain.model.AyahItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean       = true,
    val surahName: String        = "",
    val surahNameArabic: String  = "",
    val ayahs: List<AyahItem>    = emptyList(),
    val error: String?           = null,
    val playingAyahNumber: Int?  = null,   // numberInSurah of currently playing
    val bookmarkedIds: Set<String> = emptySet(),
)

class SurahDetailViewModel(
    private val repository: QuranRepository,
    private val prefsManager: PreferencesManager,
    private val appContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var player: ExoPlayer? = null
    private var currentSurahNumber: Int = 0

    fun load(surahNumber: Int, surahName: String) {
        currentSurahNumber = surahNumber
        _uiState.value = _uiState.value.copy(isLoading = true, surahName = surahName)
        viewModelScope.launch {
            when (val result = repository.getSurahAyahs(surahNumber)) {
                is Result.Success -> {
                    // Merge bookmark state
                    val bookmarked = repository.getAllBookmarks().first()
                        .map { "${it.surahNumber}:${it.ayahNumber}" }.toSet()

                    val ayahs = result.data.map { ayah ->
                        ayah.copy(isBookmarked = "${ayah.surahNumber}:${ayah.numberInSurah}" in bookmarked)
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading    = false,
                        ayahs        = ayahs,
                        bookmarkedIds = bookmarked,
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error     = result.message,
                    )
                }
                Result.Loading -> Unit
            }
        }
    }

    // ─── Audio ────────────────────────────────────────────────────────────

    fun playOrPauseAyah(ayah: AyahItem) {
        if (_uiState.value.playingAyahNumber == ayah.numberInSurah) {
            // Same ayah → pause / stop
            player?.pause()
            _uiState.value = _uiState.value.copy(playingAyahNumber = null)
            return
        }
        stopPlayer()
        player = ExoPlayer.Builder(appContext).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(ayah.audioUrl)))
            prepare()
            play()
        }
        _uiState.value = _uiState.value.copy(playingAyahNumber = ayah.numberInSurah)

        // Save last read
        viewModelScope.launch {
            prefsManager.saveLastRead(currentSurahNumber, ayah.numberInSurah, ayah.surahName)
        }
    }

    private fun stopPlayer() {
        player?.stop()
        player?.release()
        player = null
    }

    // ─── Bookmarks ────────────────────────────────────────────────────────

    fun toggleBookmark(ayah: AyahItem) {
        viewModelScope.launch {
            repository.toggleBookmark(ayah)
            // Refresh bookmark state
            val bookmarked = repository.getAllBookmarks().first()
                .map { "${it.surahNumber}:${it.ayahNumber}" }.toSet()
            _uiState.value = _uiState.value.copy(
                bookmarkedIds = bookmarked,
                ayahs = _uiState.value.ayahs.map { a ->
                    a.copy(isBookmarked = "${a.surahNumber}:${a.numberInSurah}" in bookmarked)
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayer()
    }
}
