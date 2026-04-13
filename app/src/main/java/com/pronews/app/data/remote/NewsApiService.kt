package com.pronews.app.data.remote

import com.pronews.app.data.remote.dto.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service interface for the News API.
 *
 * Base URL : https://newsapi.org/v2/
 * Endpoint : /everything
 *
 * The [apiKey] is NOT passed here — it is automatically appended by
 * [com.pronews.app.data.remote.interceptor.ApiKeyInterceptor].
 */
interface NewsApiService {

    /**
     * Fetch news articles matching [query].
     *
     * @param query    Full-text search query (required)
     * @param from     Oldest article date in ISO 8601 (yyyy-MM-dd), optional
     * @param sortBy   Sort order: "relevancy" | "popularity" | "publishedAt"
     * @param page     Pagination page number (1-based)
     * @param pageSize Number of results per page (max 100)
     * @param language Filter by language, e.g. "en"
     */
    @GET("everything")
    suspend fun getEverything(
        @Query("q")        query: String,
        @Query("from")     from: String? = null,
        @Query("sortBy")   sortBy: String = "publishedAt",
        @Query("page")     page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("language") language: String = "en"
    ): NewsResponseDto
}
