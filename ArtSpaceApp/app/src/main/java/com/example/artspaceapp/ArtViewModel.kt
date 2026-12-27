package com.example.artspaceapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ArtViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(getArtwork(1))
    val uiState: StateFlow<ArtUiState> = _uiState.asStateFlow()

    private fun getArtwork(number: Int): ArtUiState {
        return when (number) {
            1 -> ArtUiState(1, R.drawable.roses, R.string.roses, R.string.van_gogh)
            2 -> ArtUiState(2, R.drawable.chrysanthemums, R.string.chrysanthemums, R.string.renoir)
            else -> ArtUiState(3, R.drawable.summer_flowers, R.string.summer_flowers, R.string.fantin_latour)
        }
    }

    fun previousArtwork() {
        val number = _uiState.value.number
        val previous = if (number == 1) 3 else number - 1
        _uiState.value = getArtwork(previous)
    }

    fun nextArtwork() {
        val number = _uiState.value.number
        val next = if (number == 3) 1 else number + 1
        _uiState.value = getArtwork(next)
    }
}
