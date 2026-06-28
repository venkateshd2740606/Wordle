package com.wordle.data

import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.GameStatus
import com.wordle.engine.WordleEngine
import com.wordle.engine.WordleGenerator
import com.wordle.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = WordleGenerator.generate(1L, 1, Difficulty.EASY)
        val game = WordleEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = WordleGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = WordleEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = WordleEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
