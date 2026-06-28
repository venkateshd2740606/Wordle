package com.wordle.di

import com.wordle.data.repository.ChallengeRepositoryImpl
import com.wordle.data.repository.GameRepositoryImpl
import com.wordle.data.repository.PreferencesRepositoryImpl
import com.wordle.data.repository.ProgressionRepositoryImpl
import com.wordle.domain.repository.ChallengeRepository
import com.wordle.domain.repository.GameRepository
import com.wordle.domain.repository.PreferencesRepository
import com.wordle.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
