package com.pronews.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pronews.app.R
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.domain.model.Source
import com.pronews.app.ui.theme.ProNewsTheme
import com.pronews.app.ui.theme.TextSecondary

/**
 * Reusable card that displays a single [NewsArticle] in a list.
 *
 * @param article   Article data to render
 * @param onClick   Callback invoked when the card is tapped
 */
@Composable
fun NewsCard(
    article: NewsArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(0.dp)) {

            // ── Thumbnail ────────────────────────────────────────────────────
            if (!article.urlToImage.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(article.urlToImage)
                        .crossfade(true)
                        .build(),
                    contentDescription = article.title,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                )
            }

            // ── Content ──────────────────────────────────────────────────────
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {

                // Source chip
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color  = MaterialTheme.colorScheme.primaryContainer,
                        shape  = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text  = article.source.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    // Published date
                    Text(
                        text  = article.publishedAt?.take(10) ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Title
                Text(
                    text     = article.title,
                    style    = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Description
                if (!article.description.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text     = article.description,
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Author
                if (!article.author.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text  = "By ${article.author}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// ── Preview ──────────────────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun NewsCardPreview() {
    ProNewsTheme {
        NewsCard(
            article = NewsArticle(
                url         = "https://example.com",
                source      = Source(id = "bbc", name = "BBC News"),
                author      = "John Doe",
                title       = "Tesla unveils next-generation Autopilot with full self-driving capabilities",
                description = "Elon Musk's electric car company has revealed new AI-powered driving features.",
                urlToImage  = null,
                publishedAt = "2026-03-10T12:00:00Z",
                content     = null
            ),
            onClick = {}
        )
    }
}
