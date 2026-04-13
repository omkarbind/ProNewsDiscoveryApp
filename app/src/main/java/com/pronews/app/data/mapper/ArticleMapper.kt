package com.pronews.app.data.mapper

import com.pronews.app.data.local.entity.ArticleEntity
import com.pronews.app.data.remote.dto.ArticleDto
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Source

// ─── DTO → Domain ──────────────────────────────────────────────────────────
fun ArticleDto.toDomain(): NewsArticle = NewsArticle(
    url         = url ?: "",
    source      = Source(id = source?.id, name = source?.name ?: "Unknown"),
    author      = author,
    title       = title ?: "No Title",
    description = description,
    urlToImage  = urlToImage,
    publishedAt = publishedAt,
    content     = content
)

// ─── DTO → Entity ──────────────────────────────────────────────────────────
fun ArticleDto.toEntity(queryTag: String): ArticleEntity = ArticleEntity(
    url        = url ?: "",
    queryTag   = queryTag,
    sourceId   = source?.id,
    sourceName = source?.name,
    author     = author,
    title      = title ?: "No Title",
    description = description,
    urlToImage = urlToImage,
    publishedAt = publishedAt,
    content    = content
)

// ─── Entity → Domain ───────────────────────────────────────────────────────
fun ArticleEntity.toDomain(): NewsArticle = NewsArticle(
    url         = url,
    source      = Source(id = sourceId, name = sourceName ?: "Unknown"),
    author      = author,
    title       = title,
    description = description,
    urlToImage  = urlToImage,
    publishedAt = publishedAt,
    content     = content
)

// ─── Bulk helpers ──────────────────────────────────────────────────────────
fun List<ArticleDto>.toEntities(queryTag: String) = map { it.toEntity(queryTag) }
@JvmName("dtoToDomainList")
fun List<ArticleDto>.toDomainList() = map { it.toDomain() }

@JvmName("entityToDomainList")
fun List<ArticleEntity>.toDomainList() = map { it.toDomain() }
