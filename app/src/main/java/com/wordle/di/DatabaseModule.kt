package com.wordle.di

import android.content.Context
import androidx.room.Room
import com.wordle.data.local.database.WordleDatabase
import com.wordle.data.local.database.dao.AchievementDao
import com.wordle.data.local.database.dao.ChallengeDao
import com.wordle.data.local.database.dao.EconomyDao
import com.wordle.data.local.database.dao.GameDao
import com.wordle.data.local.database.dao.ProfileDao
import com.wordle.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WordleDatabase =
        Room.databaseBuilder(context, WordleDatabase::class.java, "wordle.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: WordleDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: WordleDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: WordleDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: WordleDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: WordleDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: WordleDatabase): ProfileDao = db.profileDao()
}
