package com.wordle.engine

import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.GameStatus
import com.wordle.domain.model.LetterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordleEngineTest {

    @Test
    fun win_onCorrectGuess() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = WordleEngine.createInitialGame(level)
        "CRANE".forEach { letter -> game = WordleEngine.addLetter(game, letter) }
        game = WordleEngine.submitGuess(game)
        assertTrue(WordleEngine.isWon(game))
        assertEquals(GameStatus.COMPLETED, game.status)
    }

    @Test
    fun lose_onSixWrongGuesses() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = WordleEngine.createInitialGame(level)
        listOf("TIGER", "HORSE", "APPLE", "BREAD", "GRAPE", "LEMON").forEach { word ->
            word.forEach { letter -> game = WordleEngine.addLetter(game, letter) }
            game = WordleEngine.submitGuess(game)
        }
        assertTrue(WordleEngine.isLost(game))
        assertEquals(GameStatus.FAILED, game.status)
        assertEquals(6, game.guesses.size)
    }

    @Test
    fun hint_revealsOneLetter() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = WordleEngine.applyHint(WordleEngine.createInitialGame(level))
        assertEquals(1, game.revealedIndices.size)
        assertEquals(1, game.hintsUsed)
    }

    @Test
    fun evaluateGuess_marksCorrectLetters() {
        val feedback = WordleEngine.evaluateGuess("ROBOT", "ROBOT")
        assertEquals(List(5) { LetterState.CORRECT }, feedback)
    }

    @Test
    fun generator_sameSeed_producesSameWord() {
        val a = WordleGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = WordleGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.word, b.word)
        assertEquals(a.theme, b.theme)
    }
}
