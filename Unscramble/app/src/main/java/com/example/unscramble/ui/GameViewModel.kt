package com.example.unscramble.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class GameViewModel(private val random: Random = Random.Default) : ViewModel() {
    // Экран может читать состояние, а менять его может только ViewModel.
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    var userGuess by mutableStateOf("")
        private set

    private lateinit var currentWord: String
    private val usedWords = mutableSetOf<String>()

    init {
        resetGame()
    }

    private fun pickRandomWordAndShuffle(): String {
        currentWord = (allWords - usedWords).random(random)
        usedWords.add(currentWord)
        return shuffleCurrentWord(currentWord)
    }

    private fun shuffleCurrentWord(word: String): String {
        val letters = word.toCharArray()
        // После перемешивания буквы могут случайно остаться в том же порядке.
        do {
            letters.shuffle(random)
        } while (String(letters) == word)
        return String(letters)
    }

    fun updateUserGuess(guessedWord: String) {
        userGuess = guessedWord
    }

    fun checkUserGuess() {
        val state = _uiState.value
        if (state.isGameOver) return

        if (userGuess.equals(currentWord, ignoreCase = true)) {
            updateGameState(state.score + SCORE_INCREASE)
        } else {
            _uiState.value = state.copy(isGuessedWordWrong = true)
        }
        userGuess = ""
    }

    fun skipWord() {
        if (_uiState.value.isGameOver) return
        updateGameState(_uiState.value.score)
        userGuess = ""
    }

    private fun updateGameState(updatedScore: Int) {
        val state = _uiState.value
        if (state.currentWordCount == MAX_NO_OF_WORDS) {
            // Очки за последнее слово тоже входят в итоговый счёт.
            _uiState.value = state.copy(
                score = updatedScore,
                isGuessedWordWrong = false,
                isGameOver = true
            )
        } else {
            _uiState.value = GameUiState(
                currentScrambledWord = pickRandomWordAndShuffle(),
                currentWordCount = state.currentWordCount + 1,
                score = updatedScore
            )
        }
    }

    fun resetGame() {
        usedWords.clear()
        userGuess = ""
        _uiState.value = GameUiState(currentScrambledWord = pickRandomWordAndShuffle())
    }
}
