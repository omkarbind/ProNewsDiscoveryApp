package com.pronews.app.di

import android.content.Context
import androidx.room.Room
import com.pronews.app.data.local.NewsDao
import com.pronews.app.data.local.NewsDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // ── Room Database ─────────────────────────────────────────────────────────
    @Provides
    @Singleton
    fun provideNewsDatabase(
        @ApplicationContext context: Context
    ): NewsDatabase = Room.databaseBuilder(
        context,
        NewsDatabase::class.java,
        NewsDatabase.DATABASE_NAME
    )
        .fallbackToDestructiveMigration()   // acceptable during early dev; replace with migrations in prod
        .build()

    // ── DAO ───────────────────────────────────────────────────────────────────
    @Provides
    @Singleton
    fun provideNewsDao(database: NewsDatabase): NewsDao = database.newsDao()
}
