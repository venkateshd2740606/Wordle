package com.wordle.engine

import com.wordle.domain.model.GameStatus
import com.wordle.domain.model.GuessRow
import com.wordle.domain.model.LetterState
import com.wordle.domain.model.WordleGame
import com.wordle.domain.model.WordleLevel

object WordleEngine {
    const val WORD_LENGTH = WordleLevel.WORD_LENGTH
    const val MAX_GUESSES = WordleLevel.DEFAULT_MAX_GUESSES

    fun createInitialGame(level: WordleLevel): WordleGame = WordleGame(level = level)

    fun addLetter(game: WordleGame, letter: Char): WordleGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val ch = letter.uppercaseChar()
        if (!ch.isLetter() || game.currentGuess.length >= WORD_LENGTH) return game
        return game.copy(
            currentGuess = game.currentGuess + ch,
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun removeLetter(game: WordleGame): WordleGame {
        if (game.status != GameStatus.IN_PROGRESS || game.currentGuess.isEmpty()) return game
        return game.copy(
            currentGuess = game.currentGuess.dropLast(1),
            lastPlayedAt = System.currentTimeMillis()
        )
    }

    fun submitGuess(game: WordleGame): WordleGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val guess = game.currentGuess.uppercase()
        if (guess.length != WORD_LENGTH || !isValidGuess(guess)) return game

        val answer = game.level.word.uppercase()
        val feedback = evaluateGuess(guess, answer)
        val newGuesses = game.guesses + GuessRow(guess, feedback)
        val keyboard = mergeKeyboardStates(game.keyboardStates, guess, feedback)
        var updated = game.copy(
            guesses = newGuesses,
            currentGuess = "",
            keyboardStates = keyboard,
            moves = game.moves + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
        updated = when {
            guess == answer -> markCompleted(updated)
            newGuesses.size >= game.level.maxGuesses -> markFailed(updated)
            else -> updated
        }
        return updated
    }

    fun evaluateGuess(guess: String, answer: String): List<LetterState> {
        val g = guess.uppercase()
        val a = answer.uppercase()
        val result = MutableList(WORD_LENGTH) { LetterState.ABSENT }
        val remaining = a.toCharArray()

        for (i in g.indices) {
            if (g[i] == a[i]) {
                result[i] = LetterState.CORRECT
                remaining[i] = '\u0000'
            }
        }
        for (i in g.indices) {
            if (result[i] == LetterState.CORRECT) continue
            val idx = remaining.indexOf(g[i])
            if (idx >= 0) {
                result[i] = LetterState.PRESENT
                remaining[idx] = '\u0000'
            }
        }
        return result
    }

    fun mergeKeyboardStates(
        current: Map<Char, LetterState>,
        guess: String,
        feedback: List<LetterState>
    ): Map<Char, LetterState> {
        val updated = current.toMutableMap()
        guess.uppercase().forEachIndexed { index, letter ->
            val state = feedback[index]
            val existing = updated[letter]
            if (existing == null || statePriority(state) > statePriority(existing)) {
                updated[letter] = state
            }
        }
        return updated
    }

    private fun statePriority(state: LetterState): Int = when (state) {
        LetterState.ABSENT -> 0
        LetterState.PRESENT -> 1
        LetterState.CORRECT -> 2
    }

    fun isValidGuess(word: String): Boolean {
        val upper = word.uppercase()
        return upper.length == WORD_LENGTH &&
            upper.all { it.isLetter() } &&
            upper in WordleWordLists.ALL_WORDS
    }

    fun isWon(game: WordleGame): Boolean = game.status == GameStatus.COMPLETED

    fun isLost(game: WordleGame): Boolean = game.status == GameStatus.FAILED

    fun getHintIndex(game: WordleGame): Int? {
        val answer = game.level.word.uppercase()
        return answer.indices.firstOrNull { index ->
            index !in game.revealedIndices &&
                game.guesses.none { it.feedback.getOrNull(index) == LetterState.CORRECT }
        }
    }

    fun applyHint(game: WordleGame): WordleGame {
        val index = getHintIndex(game) ?: return game
        var updated = game.copy(
            revealedIndices = game.revealedIndices + index,
            hintsUsed = game.hintsUsed + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
        val answer = updated.level.word.uppercase()
        if (answer.indices.all { i ->
                i in updated.revealedIndices ||
                    updated.guesses.any { it.feedback.getOrNull(i) == LetterState.CORRECT }
            }
        ) {
            updated = markCompleted(updated)
        }
        return updated
    }

    fun hintLetter(game: WordleGame, index: Int): Char? {
        if (index !in game.level.word.indices) return null
        if (index !in game.revealedIndices) return null
        return game.level.word[index].uppercaseChar()
    }

    fun validateLevel(level: WordleLevel): Boolean {
        val word = level.word.trim().uppercase()
        if (word.length != WORD_LENGTH) return false
        if (!word.all { it.isLetter() }) return false
        if (level.maxGuesses <= 0) return false
        return word in WordleWordLists.ALL_WORDS
    }

    fun optimalMoveCount(game: WordleGame): Int = 1.coerceAtLeast(game.guesses.size)

    fun turnEnded(previous: WordleGame, updated: WordleGame): Boolean {
        if (updated.isCompleted || updated.isFailed) return true
        return updated.guesses.size > previous.guesses.size
    }

    private fun markCompleted(game: WordleGame): WordleGame = game.copy(
        status = GameStatus.COMPLETED,
        completedAt = System.currentTimeMillis(),
        lastPlayedAt = System.currentTimeMillis()
    )

    private fun markFailed(game: WordleGame): WordleGame = game.copy(
        status = GameStatus.FAILED,
        completedAt = System.currentTimeMillis(),
        lastPlayedAt = System.currentTimeMillis()
    )
}
