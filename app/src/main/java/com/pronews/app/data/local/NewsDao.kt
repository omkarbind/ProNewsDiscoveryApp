package com.pronews.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pronews.app.data.local.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object for [ArticleEntity].
 */
@Dao
interface NewsDao {

    /** Observe all cached articles for a given [queryTag]. */
    @Query("SELECT * FROM articles WHERE query_tag = :queryTag ORDER BY cached_at DESC")
    fun observeArticlesByQuery(queryTag: String): Flow<List<ArticleEntity>>

    /** One-shot fetch for offline fallback. */
    @Query("SELECT * FROM articles WHERE query_tag = :queryTag ORDER BY cached_at DESC")
    suspend fun getArticlesByQuery(queryTag: String): List<ArticleEntity>

    /** Upsert: replace on conflict (same URL). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    /** Delete stale cache for a query (called before fresh insert). */
    @Query("DELETE FROM articles WHERE query_tag = :queryTag")
    suspend fun deleteArticlesByQuery(queryTag: String)

    /** Delete all cached articles older than [timestampMillis]. */
    @Query("DELETE FROM articles WHERE cached_at < :timestampMillis")
    suspend fun purgeOldCache(timestampMillis: Long)
}
