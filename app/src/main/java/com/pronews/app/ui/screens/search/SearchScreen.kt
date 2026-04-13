package com.pronews.app.ui.screens.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.ui.components.*
import com.pronews.app.ui.theme.ProNewsTheme
import com.pronews.app.ui.viewmodel.SearchViewModel

/**
 * Search Screen — real-time debounced (500 ms) search with pagination.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onArticleClick: (NewsArticle) -> Unit,
    onBackClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState       by viewModel.uiState.collectAsStateWithLifecycle()
    val listState     = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-focus the search field when the screen opens
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // Infinite scroll trigger
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total       = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 3 && total > 0
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) viewModel.loadNextPage()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    // ── Search TextField ──────────────────────────────────────
                    OutlinedTextField(
                        value         = uiState.query,
                        onValueChange = viewModel::onQueryChanged,
                        placeholder   = { Text("Search news…") },
                        singleLine    = true,
                        leadingIcon   = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon  = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onQueryChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction      = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { keyboardController?.hide() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                // ── Idle (empty query) ────────────────────────────────────────
                uiState.query.isBlank() -> {
                    EmptyView(message = "Start typing to search articles…")
                }

                // ── Loading first page ────────────────────────────────────────
                uiState.isLoading && uiState.articles.isEmpty() -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(4) { ShimmerNewsCard() }
                    }
                }

                // ── Error ─────────────────────────────────────────────────────
                uiState.errorMessage != null && uiState.articles.isEmpty() -> {
                    ErrorView(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.onQueryChanged(uiState.query) }
                    )
                }

                // ── No results ────────────────────────────────────────────────
                uiState.isEmpty -> {
                    EmptyView(message = "No results for \"${uiState.query}\".")
                }

                // ── Results ───────────────────────────────────────────────────
                else -> {
                    LazyColumn(
                        state           = listState,
                        contentPadding  = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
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
                            item(key = "search_loader") {
                                PaginationLoadingIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    ProNewsTheme {
        SearchScreen(onArticleClick = {}, onBackClick = {})
    }
}
