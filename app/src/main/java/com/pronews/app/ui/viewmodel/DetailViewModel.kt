package com.pronews.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.pronews.app.ui.navigation.NavArgs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for the Detail screen.
 *
 * Individual article fields are passed as navigation arguments and stored
 * in [SavedStateHandle], making them survive process death.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Read nav args from SavedStateHandle
    val title: String       = savedStateHandle[NavArgs.TITLE]       ?: ""
    val description: String = savedStateHandle[NavArgs.DESCRIPTION]  ?: ""
    val imageUrl: String    = savedStateHandle[NavArgs.IMAGE_URL]    ?: ""
    val author: String      = savedStateHandle[NavArgs.AUTHOR]       ?: ""
    val publishedAt: String = savedStateHandle[NavArgs.PUBLISHED_AT] ?: ""
    val source: String      = savedStateHandle[NavArgs.SOURCE]       ?: ""
    val content: String     = savedStateHandle[NavArgs.CONTENT]      ?: ""
    val url: String         = savedStateHandle[NavArgs.URL]          ?: ""
}
