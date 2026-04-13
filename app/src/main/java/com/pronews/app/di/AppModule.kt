package com.pronews.app.di

import com.pronews.app.data.repository.NewsRepositoryImpl
import com.pronews.app.domain.repository.NewsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds the domain interface [NewsRepository]
 * to its concrete data-layer implementation [NewsRepositoryImpl].
 *
 * Using @Binds is more efficient than @Provides for this pattern
 * because Hilt generates less boilerplate.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        impl: NewsRepositoryImpl
    ): NewsRepository
}
