package com.pronews.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Resource
import com.pronews.app.domain.usecase.SearchNewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// ── UI State ─────────────────────────────────────────────────────────────────

data class SearchUiState(
    val query: String               = "",
    val articles: List<NewsArticle> = emptyList(),
    val isLoading: Boolean          = false,
    val isLoadingMore: Boolean      = false,
    val errorMessage: String?       = null,
    val isEmpty: Boolean            = false,     // true when query returns 0 results
    val currentPage: Int            = 1,
    val canLoadMore: Boolean        = true
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

/**
 * ViewModel for the Search screen.
 *
 * Key behaviour:
 *  - Debounces the query input using [debounce] (500 ms) to avoid firing a
 *    network request on every keystroke.
 *  - Clears results when the query is blank.
 *  - Supports paginated search results.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchNewsUseCase: SearchNewsUseCase
) : ViewModel() {

    private val _uiState     = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // Internal mutable query flow — debounced before hitting the network
    private val _queryFlow   = MutableStateFlow("")

    init {
        observeQuery()
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /** Invoked on every keystroke from the search TextField. */
    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
        _queryFlow.value = query
    }

    /** Load next page of search results. */
    fun loadNextPage() {
        val state = _uiState.value
        if (!state.canLoadMore || state.isLoadingMore || state.isLoading) return
        search(query = state.query, page = state.currentPage + 1)
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun observeQuery() {
        viewModelScope.launch {
            _queryFlow
                .debounce(DEBOUNCE_MS)              // 500 ms debounce
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        // Clear results for empty query
                        _uiState.update {
                            it.copy(
                                articles     = emptyList(),
                                isLoading    = false,
                                errorMessage = null,
                                isEmpty      = false
                            )
                        }
                    } else {
                        search(query = query, page = 1)
                    }
                }
        }
    }

    private fun search(query: String, page: Int) {
        viewModelScope.launch {
            searchNewsUseCase(query = query, page = page, pageSize = PAGE_SIZE)
                .collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            _uiState.update {
                                it.copy(
                                    isLoading     = page == 1 && it.articles.isEmpty(),
                                    isLoadingMore = page > 1,
                                    errorMessage  = null,
                                    isEmpty       = false
                                )
                            }
                        }
                        is Resource.Success -> {
                            val newArticles = resource.data
                            _uiState.update { state ->
                                val merged = if (page == 1) newArticles
                                             else state.articles + newArticles
                                state.copy(
                                    articles      = merged,
                                    isLoading     = false,
                                    isLoadingMore = false,
                                    errorMessage  = null,
                                    isEmpty       = merged.isEmpty(),
                                    currentPage   = page,
                                    canLoadMore   = newArticles.size == PAGE_SIZE
                                )
                            }
                        }
                        is Resource.Error -> {
                            Timber.e("SearchViewModel error: ${resource.message}")
                            _uiState.update {
                                it.copy(
                                    isLoading     = false,
                                    isLoadingMore = false,
                                    errorMessage  = resource.message
                                )
                            }
                        }
                    }
                }
        }
    }

    companion object {
        private const val DEBOUNCE_MS = 500L
        private const val PAGE_SIZE   = 20
    }
}
