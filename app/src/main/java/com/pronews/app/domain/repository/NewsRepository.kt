package com.pronews.app.domain.repository

import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer contract for news data operations.
 * The implementation lives in the data layer; the domain layer only knows
 * this interface, keeping layers decoupled.
 */
interface NewsRepository {

    /**
     * Fetch paginated news articles for [query].
     *
     * Emits:
     *  1. [Resource.Loading] immediately (with cached data if available)
     *  2. [Resource.Success] with fresh remote data on success
     *  3. [Resource.Error]   with cached data on network failure
     *
     * @param query    Search term
     * @param from     Start date (ISO 8601), nullable
     * @param sortBy   "publishedAt" | "relevancy" | "popularity"
     * @param page     Page number (1-based)
     * @param pageSize Results per page
     */
    fun getNews(
        query: String,
        from: String? = null,
        sortBy: String = "publishedAt",
        page: Int = 1,
        pageSize: Int = 20
    ): Flow<Resource<List<NewsArticle>>>

    /**
     * Search news by [query] — same contract as [getNews] but intended for
     * the search screen with debounced input.
     */
    fun searchNews(
        query: String,
        from: String? = null,
        sortBy: String = "publishedAt",
        page: Int = 1,
        pageSize: Int = 20
    ): Flow<Resource<List<NewsArticle>>>

    /**
     * Return cached articles for [query] as a cold Flow (offline fallback).
     */
    fun getCachedNews(query: String): Flow<List<NewsArticle>>
}
