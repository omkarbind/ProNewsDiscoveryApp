package com.pronews.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pronews.app.domain.model.NewsArticle
import com.pronews.app.ui.screens.detail.DetailScreen
import com.pronews.app.ui.screens.home.HomeScreen
import com.pronews.app.ui.screens.search.SearchScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

// ── Route constants ───────────────────────────────────────────────────────────
object Routes {
    const val HOME   = "home"
    const val SEARCH = "search"
    const val DETAIL = "detail"
}

// ── Navigation argument keys ──────────────────────────────────────────────────
object NavArgs {
    const val TITLE        = "title"
    const val DESCRIPTION  = "description"
    const val IMAGE_URL    = "imageUrl"
    const val AUTHOR       = "author"
    const val PUBLISHED_AT = "publishedAt"
    const val SOURCE       = "source"
    const val CONTENT      = "content"
    const val URL          = "url"
}

// ── Helper: URL-encode a string for nav args ──────────────────────────────────
fun String?.encodeArg(): String =
    URLEncoder.encode(this ?: "", StandardCharsets.UTF_8.toString())

fun String.decodeArg(): String =
    URLDecoder.decode(this, StandardCharsets.UTF_8.toString())

/**
 * Root navigation graph for Pro-News Discovery App.
 */
@Composable
fun ProNewsNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        // ── Home ─────────────────────────────────────────────────────────────
        composable(route = Routes.HOME) {
            HomeScreen(
                onArticleClick  = { article -> navController.navigateToDetail(article) },
                onSearchClick   = { navController.navigate(Routes.SEARCH) }
            )
        }

        // ── Search ───────────────────────────────────────────────────────────
        composable(route = Routes.SEARCH) {
            SearchScreen(
                onArticleClick = { article -> navController.navigateToDetail(article) },
                onBackClick    = { navController.popBackStack() }
            )
        }

        // ── Detail ───────────────────────────────────────────────────────────
        composable(
            route = buildDetailRoute(),
            arguments = listOf(
                navArgument(NavArgs.TITLE)        { type = NavType.StringType },
                navArgument(NavArgs.DESCRIPTION)  { type = NavType.StringType; nullable = true },
                navArgument(NavArgs.IMAGE_URL)    { type = NavType.StringType; nullable = true },
                navArgument(NavArgs.AUTHOR)       { type = NavType.StringType; nullable = true },
                navArgument(NavArgs.PUBLISHED_AT) { type = NavType.StringType; nullable = true },
                navArgument(NavArgs.SOURCE)       { type = NavType.StringType },
                navArgument(NavArgs.CONTENT)      { type = NavType.StringType; nullable = true },
                navArgument(NavArgs.URL)          { type = NavType.StringType }
            )
        ) {
            DetailScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

// ── Builder helpers ───────────────────────────────────────────────────────────

private fun buildDetailRoute(): String =
    "${Routes.DETAIL}/" +
    "{${NavArgs.TITLE}}/" +
    "{${NavArgs.DESCRIPTION}}/" +
    "{${NavArgs.IMAGE_URL}}/" +
    "{${NavArgs.AUTHOR}}/" +
    "{${NavArgs.PUBLISHED_AT}}/" +
    "{${NavArgs.SOURCE}}/" +
    "{${NavArgs.CONTENT}}/" +
    "{${NavArgs.URL}}"

private fun androidx.navigation.NavController.navigateToDetail(article: NewsArticle) {
    val route = "${Routes.DETAIL}/" +
        "${article.title.encodeArg()}/" +
        "${article.description.encodeArg()}/" +
        "${article.urlToImage.encodeArg()}/" +
        "${article.author.encodeArg()}/" +
        "${article.publishedAt.encodeArg()}/" +
        "${article.source.name.encodeArg()}/" +
        "${article.content.encodeArg()}/" +
        article.url.encodeArg()
    navigate(route)
}
