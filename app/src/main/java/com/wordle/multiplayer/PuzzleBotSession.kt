package com.wordle.multiplayer

import com.wordle.domain.model.WordleGame
import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.MultiplayerMode
import com.wordle.domain.model.MultiplayerSession
import com.wordle.engine.WordleEngine
import com.wordle.engine.WordleGenerator
import com.wordle.engine.WordleWordLists
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: WordleGame? = null
    private var botGame: WordleGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = WordleGenerator.generate(seed, 1, difficulty)
        val game = WordleEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): WordleGame? = playerGame

    fun applyPlayerLetter(letter: Char): WordleGame? {
        val game = playerGame ?: return null
        val updated = WordleEngine.addLetter(game, letter)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyPlayerBackspace(): WordleGame? {
        val game = playerGame ?: return null
        val updated = WordleEngine.removeLetter(game)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyPlayerGuess(): WordleGame? {
        val game = playerGame ?: return null
        val updated = WordleEngine.submitGuess(game)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): WordleGame? {
        val game = botGame ?: return null
        val guess = pickBotGuess(game) ?: return game
        var working = game
        guess.forEach { letter -> working = WordleEngine.addLetter(working, letter) }
        val updated = WordleEngine.submitGuess(working)
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null && updated.isCompleted) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + 1,
                activePlayerName = playerName
            )
        }
        return updated
    }

    private fun pickBotGuess(game: WordleGame): String? {
        val answer = game.level.word.uppercase()
        val candidates = WordleWordLists.ALL_WORDS.filter { word ->
            WordleEngine.isValidGuess(word) && matchesConstraints(word, game)
        }
        return candidates.randomOrNull() ?: answer
    }

    private fun matchesConstraints(word: String, game: WordleGame): Boolean {
        for (row in game.guesses) {
            for (i in row.feedback.indices) {
                when (row.feedback[i]) {
                    com.wordle.domain.model.LetterState.CORRECT ->
                        if (word.getOrNull(i) != row.word[i]) return false
                    com.wordle.domain.model.LetterState.PRESENT ->
                        if (word.getOrNull(i) == row.word[i] || row.word[i] !in word) return false
                    com.wordle.domain.model.LetterState.ABSENT ->
                        if (row.word[i] in word) return false
                }
            }
        }
        return true
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = WordleGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = WordleEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
