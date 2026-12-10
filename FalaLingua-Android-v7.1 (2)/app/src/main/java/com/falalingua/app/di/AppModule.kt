package com.falalingua.app.di

import android.content.Context
import androidx.room.Room
import com.falalingua.app.data.local.FalaLinguaDatabase
import com.falalingua.app.data.local.PhraseDao
import com.falalingua.app.data.repository.LearningRepositoryImpl
import com.falalingua.app.domain.repository.LearningRepository
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): FalaLinguaDatabase =
        Room.databaseBuilder(
            context,
            FalaLinguaDatabase::class.java,
            "falalingua_v4_db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun providePhraseDao(db: FalaLinguaDatabase): PhraseDao = db.phraseDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLearningRepository(impl: LearningRepositoryImpl): LearningRepository
}
