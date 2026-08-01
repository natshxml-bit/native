package com.tsukinest.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.tsukinest.app.ui.detail.MangaDetailScreen
import com.tsukinest.app.ui.explore.ExploreScreen
import com.tsukinest.app.ui.home.HomeScreen
import com.tsukinest.app.ui.reader.ChapterReaderScreen
import com.tsukinest.app.ui.search.SearchScreen

private object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val SEARCH = "search"
    const val DETAIL = "detail/{slug}"
    const val READER = "reader/{chapterId}"

    fun detail(slug: String) = "detail/${encode(slug)}"
    fun reader(chapterId: String) = "reader/${encode(chapterId)}"

    private fun encode(value: String) =
        java.net.URLEncoder.encode(value, "UTF-8")
}

@Composable
fun TsukiNestNavGraph() {
    val navController: NavHostController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onMangaClick = { slug -> navController.navigate(Routes.detail(slug)) },
                onExploreClick = { navController.navigate(Routes.EXPLORE) },
                onSearchClick = { navController.navigate(Routes.SEARCH) }
            )
        }

        composable(Routes.EXPLORE) {
            ExploreScreen(
                onMangaClick = { slug -> navController.navigate(Routes.detail(slug)) }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onMangaClick = { slug -> navController.navigate(Routes.detail(slug)) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("slug") { type = NavType.StringType })
        ) { backStackEntry ->
            val slug = backStackEntry.arguments?.getString("slug").orEmpty()
            MangaDetailScreen(
                slug = slug,
                onBack = { navController.popBackStack() },
                onChapterClick = { chapterId -> navController.navigate(Routes.reader(chapterId)) }
            )
        }

        composable(
            route = Routes.READER,
            arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getString("chapterId").orEmpty()
            ChapterReaderScreen(
                chapterId = chapterId,
                onBack = { navController.popBackStack() },
                onNavigateChapter = { nextId ->
                    navController.navigate(Routes.reader(nextId)) {
                        popUpTo(Routes.READER) { inclusive = true }
                    }
                }
            )
        }
    }
}
