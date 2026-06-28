package com.wordle.engine

import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.WordleLevel

object TutorialLevels {

    val all: List<WordleLevel> = listOf(
        level1Crane(),
        level2Plant(),
        level3Tiger(),
        level4Apple(),
        level5Robot()
    )

    fun getTutorialLevel(index: Int): WordleLevel? = all.getOrNull(index)

    private fun level1Crane(): WordleLevel = WordleLevel(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        word = "CRANE",
        theme = "animals"
    )

    private fun level2Plant(): WordleLevel = WordleLevel(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        isTutorial = true,
        word = "PLANT",
        theme = "science"
    )

    private fun level3Tiger(): WordleLevel = WordleLevel(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        word = "TIGER",
        theme = "animals"
    )

    private fun level4Apple(): WordleLevel = WordleLevel(
        seed = 4,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        isTutorial = true,
        word = "APPLE",
        theme = "food"
    )

    private fun level5Robot(): WordleLevel = WordleLevel(
        seed = 5,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        isTutorial = true,
        word = "ROBOT",
        theme = "science"
    )
}
