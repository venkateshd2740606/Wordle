package com.wordle.engine

import com.wordle.domain.model.Difficulty
import com.wordle.domain.model.GenerationProfile
import com.wordle.domain.model.WordleLevel
import kotlin.random.Random

object WordleWordLists {
    val THEMES: Map<String, List<String>> = mapOf(
        "animals" to listOf(
            "CRANE", "TIGER", "HORSE", "SHEEP", "WHALE", "ZEBRA", "PANDA", "EAGLE", "SNAKE", "MOOSE",
            "OTTER", "SHARK", "LLAMA", "GOOSE", "MOUSE"
        ),
        "food" to listOf(
            "APPLE", "BREAD", "GRAPE", "LEMON", "MELON", "PEACH", "BACON", "CANDY", "CREAM", "SALAD",
            "PASTA", "STEAK", "SUGAR", "OLIVE", "CHILI"
        ),
        "nature" to listOf(
            "RIVER", "OCEAN", "STORM", "CLOUD", "EARTH", "FIELD", "GRASS", "BEACH", "CREEK", "FROST",
            "LIGHT", "WATER", "WINDY", "SHADE", "BLOOM"
        ),
        "sports" to listOf(
            "RUGBY", "TENOR", "BOXER", "RACER", "DANCE", "CYCLE", "FIELD", "MATCH", "MEDAL", "TRACK",
            "SPORT", "CHESS", "DARTS", "FENCE", "JUDGE"
        ),
        "science" to listOf(
            "LASER", "ROBOT", "ORBIT", "QUARK", "COMET", "ATOMS", "CELLS", "FORCE", "GRAVY", "LIGHT",
            "METAL", "PHASE", "PLANT", "SOLAR", "VIRUS"
        ),
        "music" to listOf(
            "PIANO", "DRUMS", "OPERA", "SONIC", "TEMPO", "NOTES", "CHORD", "MUSIC", "BANDS", "LYRIC",
            "TUNES", "VOICE", "BEATS", "SOUND", "SCALE"
        )
    )

    val ALL_WORDS: Set<String> = THEMES.values.flatten().map { it.uppercase() }.toSet()

    init {
        require(ALL_WORDS.size >= 50) { "Wordle word list must contain at least 50 words" }
        require(ALL_WORDS.all { it.length == WordleLevel.WORD_LENGTH }) {
            "All Wordle words must be ${WordleLevel.WORD_LENGTH} letters"
        }
    }
}

object WordleGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): WordleLevel {
        val random = Random(seed)
        val themes = WordleWordLists.THEMES.entries.toList()
        val themeEntry = themes[(levelNumber + difficulty.ordinal + generationProfile.colorCountModifier) % themes.size]
        val word = themeEntry.value[random.nextInt(themeEntry.value.size)]
        return WordleLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            word = word,
            theme = themeEntry.key,
            maxGuesses = WordleLevel.DEFAULT_MAX_GUESSES,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateDaily(dailyKey: String): WordleLevel {
        val seed = dailyKey.hashCode().toLong() * 9973L + 42L
        return generate(seed, 1, Difficulty.MEDIUM).copy(
            challengeType = com.wordle.domain.model.ChallengeType.DAILY,
            challengeKey = dailyKey
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): WordleLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Wordle • Level $levelNumber • ${difficulty.displayName} • Seed $seed"
}
