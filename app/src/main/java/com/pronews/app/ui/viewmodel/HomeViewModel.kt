package com.pronews.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import com.pronews.app.domain.usecase.GetNewsUseCase
import com.pronews.app.ui.viewmodel.HomeViewModel.Companion.DEFAULT_QUERY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// ── UI State ─────────────────────────────────────────────────────────────────

data class HomeUiState(
    val articles: List<NewsArticle> = emptyList(),
    val isLoading: Boolean          = false,
    val isLoadingMore: Boolean      = false,    // pagination spinner
    val errorMessage: String?       = null,
    val isOffline: Boolean          = false,    // true when showing cached data
    val currentPage: Int            = 1,
    val canLoadMore: Boolean        = true,
    val query: String               = DEFAULT_QUERY
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

/**
 * ViewModel for the Home screen.
 * Manages paginated news fetching with infinite-scroll support.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNewsUseCase: GetNewsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadNews(reset = true)
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /** Called on pull-to-refresh or initial load. */
    fun refresh() = loadNews(reset = true)

    /** Called when the user scrolls near the end of the list. */
    fun loadNextPage() {
        val state = _uiState.value
        if (!state.canLoadMore || state.isLoadingMore || state.isLoading) return
        loadNews(reset = false)
    }

    /** Change the search query on the home screen. */
    fun changeQuery(newQuery: String) {
        if (newQuery == _uiState.value.query) return
        _uiState.update { it.copy(query = newQuery) }
        loadNews(reset = true)
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun loadNews(reset: Boolean) {
        val currentState = _uiState.value
        val page = if (reset) 1 else currentState.currentPage + 1

        viewModelScope.launch {
            getNewsUseCase(
                query    = currentState.query,
                page     = page,
                pageSize = PAGE_SIZE
            ).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(
                                isLoading    = reset && it.articles.isEmpty(),
                                isLoadingMore = !reset,
                                errorMessage = null
                            )
                        }
                        // If Loading carries cached data, display it immediately
                        resource.data?.let { cached ->
                            if (reset && cached.isNotEmpty()) {
                                _uiState.update { it.copy(articles = cached, isOffline = true) }
                            }
                        }
                    }
                    is Resource.Success -> {
                        val newArticles = resource.data
                        _uiState.update { state ->
                            val merged = if (reset) newArticles
                                         else state.articles + newArticles
                            state.copy(
                                articles      = merged,
                                isLoading     = false,
                                isLoadingMore = false,
                                errorMessage  = null,
                                isOffline     = false,
                                currentPage   = page,
                                canLoadMore   = newArticles.size == PAGE_SIZE
                            )
                        }
                    }
                    is Resource.Error -> {
                        Timber.e("HomeViewModel error: ${resource.message}")
                        _uiState.update { state ->
                            val cachedData = resource.data
                            state.copy(
                                articles      = if (reset && !cachedData.isNullOrEmpty())
                                                    cachedData else state.articles,
                                isLoading     = false,
                                isLoadingMore = false,
                                errorMessage  = resource.message,
                                isOffline     = !cachedData.isNullOrEmpty(),
                                canLoadMore   = false
                            )
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val DEFAULT_QUERY = "tesla"
        const val PAGE_SIZE     = 20
    }
}
