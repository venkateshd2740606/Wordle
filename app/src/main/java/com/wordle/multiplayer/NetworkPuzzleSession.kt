package com.wordle.multiplayer

import com.wordle.domain.model.WordleGame
import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.MultiplayerMode
import com.wordle.domain.model.MultiplayerSession
import com.wordle.domain.model.P2PRole
import com.wordle.engine.WordleEngine
import com.wordle.engine.WordleGenerator
import com.wordle.network.P2PMessage
import com.wordle.network.P2PSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkPuzzleSession @Inject constructor(
    private val p2pSessionManager: P2PSessionManager
) {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: WordleGame? = null
    private var localName = "Player 1"
    private var remoteName = "Player 2"
    private var isMyTurn = false

    val isLocalTurn: Boolean get() = isMyTurn

    suspend fun startAsHost(localPlayer: String, remotePlayer: String, difficulty: Difficulty) {
        localName = localPlayer
        remoteName = remotePlayer
        val seed = System.currentTimeMillis()
        val level = WordleGenerator.generate(seed, 1, difficulty)
        val game = WordleEngine.createInitialGame(level)
        sharedGame = game
        isMyTurn = true
        publishSession(difficulty, seed, isActive = true)
        p2pSessionManager.send(
            P2PMessage.gameStart(
                levelSeed = seed,
                levelNumber = 1,
                hostName = localName,
                difficulty = difficulty.name
            )
        )
    }

    fun getGame(): WordleGame? = sharedGame

    suspend fun applyLocalLetter(letter: Char): WordleGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val updated = WordleEngine.addLetter(game, letter)
        if (updated == game) return updated
        sharedGame = updated
        return updated
    }

    suspend fun applyLocalBackspace(): WordleGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val updated = WordleEngine.removeLetter(game)
        sharedGame = updated
        return updated
    }

    suspend fun applyLocalGuess(): WordleGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val updated = WordleEngine.submitGuess(game)
        if (updated == game) return updated
        sharedGame = updated
        val word = updated.guesses.lastOrNull()?.word ?: return updated
        if (WordleEngine.turnEnded(game, updated) || updated.isCompleted || updated.isFailed) {
            isMyTurn = false
            publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
        }
        p2pSessionManager.send(P2PMessage.move("guess:$word"))
        return updated
    }

    suspend fun onRemoteMessage(message: P2PMessage): WordleGame? {
        return when (message.type) {
            P2PMessage.TYPE_GAME_START -> {
                val seed = message.levelSeed ?: return null
                val levelNumber = message.levelNumber ?: 1
                val difficulty = message.difficulty?.let {
                    runCatching { Difficulty.valueOf(it) }.getOrNull()
                } ?: Difficulty.MEDIUM
                val level = WordleGenerator.generate(seed, levelNumber, difficulty)
                val game = WordleEngine.createInitialGame(level)
                sharedGame = game
                isMyTurn = false
                remoteName = message.playerName ?: remoteName
                publishSession(difficulty, seed, isActive = true)
                game
            }
            P2PMessage.TYPE_MOVE -> {
                if (isMyTurn) return sharedGame
                val payload = message.movePayload ?: return null
                if (!payload.startsWith("guess:")) return null
                val word = payload.removePrefix("guess:").uppercase()
                val game = sharedGame ?: return null
                var working = game
                word.forEach { letter -> working = WordleEngine.addLetter(working, letter) }
                val updated = WordleEngine.submitGuess(working)
                sharedGame = updated
                if (WordleEngine.turnEnded(game, updated) || updated.isCompleted || updated.isFailed) {
                    isMyTurn = true
                    publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
                }
                updated
            }
            P2PMessage.TYPE_RESIGN -> {
                isMyTurn = false
                sharedGame
            }
            else -> sharedGame
        }
    }

    suspend fun resign() {
        p2pSessionManager.send(P2PMessage.resign())
    }

    fun onRoundWon(localWon: Boolean) {
        val session = _session.value ?: return
        val newLocal = session.localScore + if (localWon) 1 else 0
        val newRemote = session.remoteScore + if (localWon) 0 else 1
        val newLevel = WordleGenerator.generate(
            session.seed + newLocal + newRemote,
            newLocal + newRemote + 1,
            session.difficulty
        )
        val newGame = WordleEngine.createInitialGame(newLevel)
        sharedGame = newGame
        isMyTurn = if (localWon) {
            p2pSessionManager.role.value != P2PRole.HOST
        } else {
            p2pSessionManager.role.value == P2PRole.HOST
        }
        _session.value = session.copy(
            localScore = newLocal,
            remoteScore = newRemote,
            activePlayerName = if (isMyTurn) localName else remoteName
        )
    }

    fun end() {
        _session.value = null
        sharedGame = null
        isMyTurn = false
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.LOCAL_P2P,
            localPlayerName = localName,
            remotePlayerName = remoteName,
            activePlayerName = if (isMyTurn) localName else remoteName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
