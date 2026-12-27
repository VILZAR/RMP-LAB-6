package com.example.android.unscramble.ui.test

import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import com.example.unscramble.ui.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameViewModelTest {
    private val viewModel = GameViewModel()

    // У слов бывает одинаковая длина. Сравниваем все буквы с учётом повторов.
    private fun getUnscrambledWord(scrambledWord: String): String {
        val letters = scrambledWord.toList().sorted()
        return allWords.first { it.toList().sorted() == letters }
    }

    @Test
    fun gameViewModel_CorrectWordGuessed_ScoreUpdatedAndErrorFlagUnset() {
        val word = getUnscrambledWord(viewModel.uiState.value.currentScrambledWord)
        viewModel.updateUserGuess(word.uppercase())
        viewModel.checkUserGuess()

        val state = viewModel.uiState.value
        assertEquals(SCORE_AFTER_FIRST_CORRECT_ANSWER, state.score)
        assertFalse(state.isGuessedWordWrong)
        assertEquals(2, state.currentWordCount)
        assertEquals("", viewModel.userGuess)
    }

    @Test
    fun gameViewModel_IncorrectGuess_ErrorFlagSet() {
        val before = viewModel.uiState.value
        viewModel.updateUserGuess("zzz")
        viewModel.checkUserGuess()

        val after = viewModel.uiState.value
        assertTrue(after.isGuessedWordWrong)
        assertEquals(before.score, after.score)
        assertEquals(before.currentWordCount, after.currentWordCount)
        assertEquals(before.currentScrambledWord, after.currentScrambledWord)
        assertEquals("", viewModel.userGuess)

        viewModel.updateUserGuess(getUnscrambledWord(after.currentScrambledWord))
        viewModel.checkUserGuess()
        assertFalse(viewModel.uiState.value.isGuessedWordWrong)
    }

    @Test
    fun gameViewModel_Initialization_FirstWordLoaded() {
        val state = viewModel.uiState.value
        assertTrue(state.currentScrambledWord.isNotEmpty())
        assertNotEquals(getUnscrambledWord(state.currentScrambledWord), state.currentScrambledWord)
        assertEquals(1, state.currentWordCount)
        assertEquals(0, state.score)
        assertFalse(state.isGuessedWordWrong)
        assertFalse(state.isGameOver)
    }

    @Test
    fun gameViewModel_AllWordsGuessed_UiStateUpdatedCorrectly() {
        // С этим начальным значением слово all приходится перемешать повторно.
        val game = GameViewModel(Random(5))
        val words = mutableSetOf<String>()
        for (number in 1..MAX_NO_OF_WORDS) {
            val state = game.uiState.value
            assertEquals(number, state.currentWordCount)
            assertFalse(state.isGameOver)
            val word = getUnscrambledWord(state.currentScrambledWord)
            assertNotEquals(word, state.currentScrambledWord)
            assertTrue(words.add(word))
            game.updateUserGuess(word)
            game.checkUserGuess()
            assertEquals(number * SCORE_INCREASE, game.uiState.value.score)
        }

        val result = game.uiState.value
        assertTrue(result.isGameOver)
        assertEquals(MAX_NO_OF_WORDS, result.currentWordCount)
        assertEquals(MAX_NO_OF_WORDS * SCORE_INCREASE, result.score)
        game.skipWord()
        game.checkUserGuess()
        assertEquals(result, game.uiState.value)

        game.resetGame()
        assertFalse(game.uiState.value.isGameOver)
        assertEquals(0, game.uiState.value.score)
        assertEquals(1, game.uiState.value.currentWordCount)
    }

    @Test
    fun gameViewModel_WordSkipped_ScoreUnchangedAndWordCountIncreased() {
        val firstWord = getUnscrambledWord(viewModel.uiState.value.currentScrambledWord)
        viewModel.updateUserGuess(firstWord)
        viewModel.checkUserGuess()
        val before = viewModel.uiState.value
        viewModel.updateUserGuess("abc")
        viewModel.skipWord()

        val after = viewModel.uiState.value
        assertEquals(before.score, after.score)
        assertEquals(before.currentWordCount + 1, after.currentWordCount)
        assertNotEquals(before.currentScrambledWord, after.currentScrambledWord)
        assertEquals("", viewModel.userGuess)
        assertFalse(after.isGuessedWordWrong)
    }

    companion object {
        private const val SCORE_AFTER_FIRST_CORRECT_ANSWER = SCORE_INCREASE
    }
}
