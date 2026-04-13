package com.pronews.app.domain.usecase

import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import com.pronews.app.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use-case: search news articles by a user-supplied [query].
 *
 * The debouncing (500 ms) is applied in [com.pronews.app.ui.viewmodel.SearchViewModel]
 * using Flow operators so the use-case stays framework-agnostic.
 */
class SearchNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(
        query: String,
        from: String?  = null,
        sortBy: String = "publishedAt",
        page: Int      = 1,
        pageSize: Int  = 20
    ): Flow<Resource<List<NewsArticle>>> =
        repository.searchNews(
            query    = query,
            from     = from,
            sortBy   = sortBy,
            page     = page,
            pageSize = pageSize
        )
}
