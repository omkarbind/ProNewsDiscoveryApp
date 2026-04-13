package com.pronews.app.domain.model

/**
 * Clean domain model for a news article.
 * This class has NO dependency on any framework (Room, Retrofit, etc.)
 */
data class NewsArticle(
    val url: String,
    val source: Source,
    val author: String?,
    val title: String,
    val description: String?,
    val urlToImage: String?,
    val publishedAt: String?,
    val content: String?
)

/**
 * Clean domain model for an article source.
 */
data class Source(
    val id: String?,
    val name: String
)
