package com.pronews.app.data.repository

import com.pronews.app.data.local.NewsDao
import com.pronews.app.data.mapper.toDomainList
import com.pronews.app.data.mapper.toEntities
import com.pronews.app.data.remote.NewsApiService
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import com.pronews.app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

/**
 * Concrete implementation of [NewsRepository].
 *
 * Strategy (network-first with cache fallback):
 *  1. Emit [Resource.Loading] with cached data immediately.
 *  2. Attempt a network fetch.
 *  3. On success → persist to Room → emit [Resource.Success].
 *  4. On failure → emit [Resource.Error] with whatever is in the cache.
 */
class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApiService,
    private val dao: NewsDao
) : NewsRepository {

    // ── Home Screen ──────────────────────────────────────────────────────────
    override fun getNews(
        query: String,
        from: String?,
        sortBy: String,
        page: Int,
        pageSize: Int
    ): Flow<Resource<List<NewsArticle>>> = networkFirstFlow(
        query    = query,
        from     = from,
        sortBy   = sortBy,
        page     = page,
        pageSize = pageSize
    )

    // ── Search Screen ────────────────────────────────────────────────────────
    override fun searchNews(
        query: String,
        from: String?,
        sortBy: String,
        page: Int,
        pageSize: Int
    ): Flow<Resource<List<NewsArticle>>> = networkFirstFlow(
        query    = query,
        from     = from,
        sortBy   = sortBy,
        page     = page,
        pageSize = pageSize
    )

    // ── Offline cache observer ───────────────────────────────────────────────
    override fun getCachedNews(query: String): Flow<List<NewsArticle>> =
        dao.observeArticlesByQuery(query).map { entities -> entities.toDomainList() }

    // ── Shared network-first logic ───────────────────────────────────────────
    private fun networkFirstFlow(
        query: String,
        from: String?,
        sortBy: String,
        page: Int,
        pageSize: Int
    ): Flow<Resource<List<NewsArticle>>> = flow {

        // 1. Immediately emit Loading with any cached data (page 1 only)
        val cachedArticles = if (page == 1) {
            dao.getArticlesByQuery(query).toDomainList()
        } else emptyList()

        emit(Resource.Loading(data = cachedArticles.ifEmpty { null }))

        try {
            // 2. Fetch from network
            val response = api.getEverything(
                query    = query,
                from     = from,
                sortBy   = sortBy,
                page     = page,
                pageSize = pageSize
            )

            // Filter out articles with removed/null titles (News API quirk)
            val validArticles = response.articles
                .filter { it.title != null && it.title != "[Removed]" }

            // 3. Persist page 1 fresh data (replace cache); append for subsequent pages
            if (page == 1) {
                dao.deleteArticlesByQuery(query)
            }
            dao.insertArticles(validArticles.toEntities(queryTag = query))

            // 4. Emit success
            emit(Resource.Success(data = validArticles.toDomainList()))

        } catch (e: HttpException) {
            Timber.e(e, "HTTP error fetching news")
            emit(
                Resource.Error(
                    message = "Server error: ${e.code()} ${e.message()}",
                    data    = cachedArticles.ifEmpty { null }
                )
            )
        } catch (e: IOException) {
            Timber.e(e, "Network error fetching news")
            emit(
                Resource.Error(
                    message = "No internet connection. Showing cached news.",
                    data    = cachedArticles.ifEmpty { null }
                )
            )
        } catch (e: Exception) {
            Timber.e(e, "Unexpected error fetching news")
            emit(
                Resource.Error(
                    message = e.localizedMessage ?: "An unexpected error occurred.",
                    data    = cachedArticles.ifEmpty { null }
                )
            )
        }
    }
}
