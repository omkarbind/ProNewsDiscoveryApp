package com.pronews.app.ui.screens.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pronews.app.ui.navigation.decodeArg
import com.pronews.app.ui.theme.ProNewsTheme
import com.pronews.app.ui.theme.TextSecondary
import com.pronews.app.ui.viewmodel.DetailViewModel

/**
 * Detail Screen — displays the full content of a selected [NewsArticle].
 *
 * Navigation args are decoded from URL-encoded strings and held in [DetailViewModel].
 * The "Open in Browser" FAB opens the original article URL via an implicit Intent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBackClick: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val context     = LocalContext.current
    val scrollState = rememberScrollState()

    // Decode URL-encoded nav args
    val title       = viewModel.title.decodeArg()
    val description = viewModel.description.decodeArg()
    val imageUrl    = viewModel.imageUrl.decodeArg()
    val author      = viewModel.author.decodeArg()
    val publishedAt = viewModel.publishedAt.decodeArg().take(10)   // yyyy-MM-dd
    val source      = viewModel.source.decodeArg()
    val content     = viewModel.content.decodeArg()
        .removeSuffix(" [+chars]")          // strip News API truncation marker
        .replace(Regex("\\[\\+\\d+ chars\\]"), "")
    val url         = viewModel.url.decodeArg()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text     = source,
                        style    = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Share button
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type    = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, "$title\n\n$url")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (url.isNotBlank()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null
                        )
                    },
                    text = { Text("Open in Browser") }
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {

            // ── Hero image ────────────────────────────────────────────────────
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                )
                Spacer(Modifier.height(20.dp))
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {

                // ── Source chip + date ────────────────────────────────────────
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text     = source,
                            style    = MaterialTheme.typography.labelSmall,
                            color    = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text  = publishedAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(16.dp))

                // ── Title ─────────────────────────────────────────────────────
                Text(
                    text  = title,
                    style = MaterialTheme.typography.headlineMedium
                )

                // ── Author ────────────────────────────────────────────────────
                if (author.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text  = "By $author",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                // ── Description ───────────────────────────────────────────────
                if (description.isNotBlank()) {
                    Text(
                        text  = description,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // ── Content ───────────────────────────────────────────────────
                if (content.isNotBlank()) {
                    Text(
                        text  = content,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(16.dp))
                }

                // ── Truncation notice + CTA ───────────────────────────────────
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text     = "📰 This is a preview. Tap \"Open in Browser\" below for the full article.",
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // Bottom padding so FAB doesn't cover content
                Spacer(Modifier.height(100.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    ProNewsTheme {
        // Preview with a plain scaffold — ViewModel not available in preview
        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
            ) {
                Text("Tesla Full Self-Driving Beta Rolls Out to All US Users",
                    style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(8.dp))
                Text("By John Doe", style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary)
                Spacer(Modifier.height(16.dp))
                Text("Tesla has officially enabled its Full Self-Driving beta for all " +
                    "North American customers following a successful safety review by regulators.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
