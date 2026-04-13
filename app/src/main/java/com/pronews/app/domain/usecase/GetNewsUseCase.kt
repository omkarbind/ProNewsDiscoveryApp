package com.pronews.app.domain.usecase

import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import com.pronews.app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use-case: fetch paginated news for the Home screen.
 *
 * Follows the single-responsibility principle — each use-case does exactly one thing.
 * Hilt injects [NewsRepository] via constructor injection.
 */
class GetNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    /**
     * @param query    Search term (defaults to "tesla" per requirements)
     * @param from     Oldest article date (ISO 8601), optional
     * @param sortBy   Sort order
     * @param page     Current page
     * @param pageSize Items per page
     */
    operator fun invoke(
        query: String    = "tesla",
        from: String?    = null,
        sortBy: String   = "publishedAt",
        page: Int        = 1,
        pageSize: Int    = 20
    ): Flow<Resource<List<NewsArticle>>> =
        repository.getNews(
            query    = query,
            from     = from,
            sortBy   = sortBy,
            page     = page,
            pageSize = pageSize
        )
}
