package com.pronews.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a cached news article.
 * The URL is used as a natural primary key since it is unique per article.
 */
@Entity(tableName = "articles")
data class ArticleEntity(

    @PrimaryKey
    @ColumnInfo(name = "url")
    val url: String,

    @ColumnInfo(name = "query_tag")
    val queryTag: String,         // which query this article belongs to

    @ColumnInfo(name = "source_id")
    val sourceId: String?,

    @ColumnInfo(name = "source_name")
    val sourceName: String?,

    @ColumnInfo(name = "author")
    val author: String?,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "url_to_image")
    val urlToImage: String?,

    @ColumnInfo(name = "published_at")
    val publishedAt: String?,

    @ColumnInfo(name = "content")
    val content: String?,

    @ColumnInfo(name = "cached_at")
    val cachedAt: Long = System.currentTimeMillis()
)
