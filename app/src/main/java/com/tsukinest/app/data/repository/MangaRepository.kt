package com.tsukinest.app.data.repository

import com.tsukinest.app.data.model.ChapterEntry
import com.tsukinest.app.data.model.MangaItem
import com.tsukinest.app.data.model.imageUrls
import com.tsukinest.app.data.model.toChapterEntry
import com.tsukinest.app.data.model.toMangaItem
import com.tsukinest.app.data.remote.RetrofitClient

data class HomeSections(
    val projectUpdate: List<MangaItem>,
    val mirrorUpdate: List<MangaItem>,
    val recommendedManhwa: List<MangaItem>,
    val recommendedManga: List<MangaItem>,
    val recommendedManhua: List<MangaItem>,
    val topDaily: List<MangaItem>,
    val topWeekly: List<MangaItem>,
    val topAllTime: List<MangaItem>
)

data class MangaDetail(
    val title: String,
    val thumb: String,
    val type: String,
    val status: String,
    val rating: String,
    val synopsis: String,
    val genres: List<String>,
    val chapters: List<ChapterEntry>,
    val recommendations: List<MangaItem>
)

data class ChapterContent(
    val title: String,
    val number: String,
    val prevChapterId: String?,
    val nextChapterId: String?,
    val images: List<String>
)

class MangaRepository {
    private val api = RetrofitClient.api

    suspend fun getHome(): HomeSections {
        val res = api.getHome().data
        return HomeSections(
            projectUpdate = res?.project_update?.data.orEmpty().map { it.toMangaItem() },
            mirrorUpdate = res?.mirror_update?.data.orEmpty().map { it.toMangaItem() },
            recommendedManhwa = res?.recommended?.manhwa?.data.orEmpty().map { it.toMangaItem() },
            recommendedManga = res?.recommended?.manga?.data.orEmpty().map { it.toMangaItem() },
            recommendedManhua = res?.recommended?.manhua?.data.orEmpty().map { it.toMangaItem() },
            topDaily = res?.top?.daily?.data.orEmpty().map { it.toMangaItem() },
            topWeekly = res?.top?.weekly?.data.orEmpty().map { it.toMangaItem() },
            topAllTime = res?.top?.allTime?.data.orEmpty().map { it.toMangaItem() }
        )
    }

    suspend fun getDetail(slug: String): MangaDetail {
        val d = api.getDetail(slug).data
        val statusText = d?.status?.let { if (it.isJsonPrimitive) it.asString else null } ?: "Unknown"
        val genreList = d?.taxonomy?.Genre?.mapNotNull { it.name } ?: emptyList()
        return MangaDetail(
            title = d?.title ?: "Untitled",
            thumb = d?.thumb ?: d?.thumbnail ?: d?.cover_image_url ?: d?.cover_portrait_url ?: "",
            type = d?.type ?: d?.country_id ?: "MANGA",
            status = statusText,
            rating = d?.rating ?: d?.user_rate?.toString() ?: "0",
            synopsis = d?.synopsis ?: d?.description ?: "",
            genres = genreList,
            chapters = d?.chapters.orEmpty().map { it.toChapterEntry() },
            recommendations = d?.recommendations.orEmpty().map { it.toMangaItem() }
        )
    }

    suspend fun getChapter(chapterSlug: String): ChapterContent {
        val d = api.getChapter(chapterSlug).data
        val number = d?.chapter_number?.toString()?.trim('"') ?: "?"
        return ChapterContent(
            title = d?.chapter_title ?: "Chapter $number",
            number = number,
            prevChapterId = d?.prev_chapter_id,
            nextChapterId = d?.next_chapter_id,
            images = d?.imageUrls() ?: emptyList()
        )
    }

    suspend fun getExplore(type: String?, page: Int): ExplorePage {
        val res = api.getFilter(type = type, page = page).data
        return ExplorePage(
            comics = res?.comics.orEmpty().map { it.toMangaItem() },
            hasNext = res?.hasNext ?: false
        )
    }

    suspend fun searchManga(query: String, page: Int = 1): List<MangaItem> {
        val d = api.getSearch(query = query, page = page).data
        val raw = d?.comics ?: d?.results ?: d?.data ?: emptyList()
        return raw.map { it.toMangaItem() }
    }
}

data class ExplorePage(
    val comics: List<MangaItem>,
    val hasNext: Boolean
)
