package com.pronews.app.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.ui.components.*
import com.pronews.app.ui.theme.ProNewsTheme
import com.pronews.app.ui.viewmodel.HomeViewModel

/**
 * Home Screen — displays a paginated, infinite-scrolling list of news articles.
 *
 * Features:
 *  - Shimmer placeholders during first load
 *  - Pull-to-refresh using Material 3 PullToRefreshBox
 *  - Pagination spinner at the bottom of the list
 *  - Offline banner when showing cached data
 *  - Error / Empty states
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onArticleClick: (NewsArticle) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()

    // ── Infinite scroll trigger ───────────────────────────────────────────────
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total       = listState.layoutInfo.totalItemsCount
            lastVisible >= total - LOAD_MORE_THRESHOLD && total > 0
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) viewModel.loadNextPage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text  = "Pro News",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->

        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.articles.isEmpty(),
            onRefresh    = viewModel::refresh,
            modifier     = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                // ── Shimmer on first load ─────────────────────────────────────
                uiState.isLoading && uiState.articles.isEmpty() -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(SHIMMER_COUNT) { ShimmerNewsCard() }
                    }
                }

                // ── Error with no data ────────────────────────────────────────
                uiState.errorMessage != null && uiState.articles.isEmpty() -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = viewModel::refresh
                    )
                }

                // ── Empty ─────────────────────────────────────────────────────
                uiState.articles.isEmpty() -> {
                    EmptyView(message = "No articles found for \"${uiState.query}\".")
                }

                // ── Article list ──────────────────────────────────────────────
                else -> {
                    LazyColumn(
                        state           = listState,
                        contentPadding  = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Offline banner
                        if (uiState.isOffline) {
                            item(key = "offline_banner") {
                                OfflineBanner()
                            }
                        }

                        // Error snackbar-style banner (when we have data but refresh failed)
                        if (uiState.errorMessage != null && uiState.articles.isNotEmpty()) {
                            item(key = "error_banner") {
                                ErrorBanner(message = uiState.errorMessage!!)
                            }
                        }

                        // Articles
                        itemsIndexed(
                            items = uiState.articles,
                            key   = { _, article -> article.url }
                        ) { _, article ->
                            NewsCard(
                                article = article,
                                onClick = { onArticleClick(article) }
                            )
                        }

                        // Pagination spinner
                        if (uiState.isLoadingMore) {
                            item(key = "pagination_loader") {
                                PaginationLoadingIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Inline banners ────────────────────────────────────────────────────────────

@Composable
private fun OfflineBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text     = "📶 You're offline — showing cached news.",
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text     = "⚠️ $message",
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp)
        )
    }
}

private const val SHIMMER_COUNT        = 5
private const val LOAD_MORE_THRESHOLD  = 3

// ── Preview ───────────────────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun OfflineBannerPreview() {
    ProNewsTheme { OfflineBanner() }
}
