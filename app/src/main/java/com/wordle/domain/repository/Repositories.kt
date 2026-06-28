package com.wordle.domain.repository

import com.wordle.domain.model.Achievement
import com.wordle.domain.model.ChallengeRecord
import com.wordle.domain.model.ChallengeType
import com.wordle.domain.model.WordleGame
import com.wordle.domain.model.WordleLevel
import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.EconomyState
import com.wordle.domain.model.PuzzleProfile
import com.wordle.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): WordleGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): WordleGame
    suspend fun createTutorialGame(tutorialIndex: Int): WordleGame?
    suspend fun createEndlessGame(wave: Int): WordleGame
    suspend fun saveGame(game: WordleGame): Long
    suspend fun getGame(gameId: Long): WordleGame?
    suspend fun getInProgressGame(): WordleGame?
    fun observeInProgressGame(): Flow<WordleGame?>
    suspend fun completeGame(game: WordleGame): WordleGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): WordleLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): WordleGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: WordleGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: WordleGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.wordle.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.wordle.domain.model.UserPreferences) -> com.wordle.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
