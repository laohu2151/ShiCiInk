package com.laohu2151.shici.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PoemUiState(
    val isLoading: Boolean = true,
    val deck: List<Poem> = emptyList(),
    val selectedVolume: String? = null, // null = 全部随机
    val volumes: List<String> = emptyList(),
    val favorites: Set<Int> = emptySet(),
    val showFavoritesOnly: Boolean = false
)

class PoemViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PoemRepository(application)
    private val prefs = application.getSharedPreferences("shici_ink_prefs", Context.MODE_PRIVATE)

    private var allPoems: List<Poem> = emptyList()

    private val _uiState = MutableStateFlow(PoemUiState())
    val uiState: StateFlow<PoemUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    private fun loadAll() {
        viewModelScope.launch {
            val loaded = repository.loadPoems()
            allPoems = loaded
            val savedFavs = prefs.getStringSet("favorites", emptySet())
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet() ?: emptySet()
            val volumeList = loaded.map { it.volume }.distinct()
            val initialDeck = loaded.shuffled()
            _uiState.value = PoemUiState(
                isLoading = false,
                deck = initialDeck,
                volumes = volumeList,
                favorites = savedFavs
            )
        }
    }

    fun reshuffleDeck() {
        val state = _uiState.value
        val filtered = filterPoems(state.selectedVolume, state.showFavoritesOnly, state.favorites)
        _uiState.value = state.copy(deck = filtered.shuffled())
    }

    fun selectVolume(volume: String?) {
        val state = _uiState.value
        val filtered = filterPoems(volume, false, state.favorites)
        _uiState.value = state.copy(
            selectedVolume = volume,
            showFavoritesOnly = false,
            deck = filtered.shuffled()
        )
    }

    fun toggleFavoritesFilter() {
        val state = _uiState.value
        val nextShowFavs = !state.showFavoritesOnly
        val filtered = filterPoems(
            volume = if (nextShowFavs) null else state.selectedVolume,
            favoritesOnly = nextShowFavs,
            favorites = state.favorites
        )
        _uiState.value = state.copy(
            showFavoritesOnly = nextShowFavs,
            selectedVolume = if (nextShowFavs) null else state.selectedVolume,
            deck = if (filtered.isNotEmpty()) filtered.shuffled() else state.deck
        )
    }

    fun toggleFavorite(poemId: Int) {
        val state = _uiState.value
        val updated = if (poemId in state.favorites) {
            state.favorites - poemId
        } else {
            state.favorites + poemId
        }
        prefs.edit().putStringSet("favorites", updated.map { it.toString() }.toSet()).apply()
        _uiState.value = state.copy(favorites = updated)
    }

    private fun filterPoems(
        volume: String?,
        favoritesOnly: Boolean,
        favorites: Set<Int>
    ): List<Poem> {
        return allPoems.filter { poem ->
            val volOk = volume == null || poem.volume == volume
            val favOk = !favoritesOnly || poem.id in favorites
            volOk && favOk
        }
    }
}
