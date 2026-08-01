package com.tsukinest.app.data.model

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

// =============================================================================
// GENERIC ENVELOPE (retcode / data)
// =============================================================================
data class ApiEnvelope<T>(
    val retcode: Int? = null,
    val message: String? = null,
    val data: T? = null
)

data class TaxonomyItem(
    val taxonomy_id: Int? = null,
    val slug: String? = null,
    val name: String? = null
)

data class TaxonomyMap(
    val Artist: List<TaxonomyItem>? = null,
    val Author: List<TaxonomyItem>? = null,
    val Format: List<TaxonomyItem>? = null,
    val Genre: List<TaxonomyItem>? = null,
    val Type: List<TaxonomyItem>? = null
)

// =============================================================================
// RAW MANGA ITEM — as returned by backend, before cleanup (mirrors transformItem
// logic from lib/api.ts + app/page.tsx on the web side)
// =============================================================================
data class RawMangaItem(
    val title: String? = null,
    val slug: String? = null,
    val manga_id: String? = null,
    val thumb: String? = null,
    val cover_image_url: String? = null,
    val cover: String? = null,
    val type: String? = null,
    val country_id: String? = null,
    val latest_chapter: String? = null,
    val chapter: String? = null,
    val latest_chapter_number: JsonElement? = null,
    val rating: String? = null,
    val user_rate: JsonElement? = null,
    val link: String? = null,
    val is_colored: Boolean? = null,
    val is_hot: Boolean? = null,
    val is_new: Boolean? = null,
    val synopsis: String? = null,
    val description: String? = null,
    val taxonomy: TaxonomyMap? = null,
    val genres: List<String>? = null
)

/** UI-ready manga item, equivalent of frontend's transformItem() output. */
data class MangaItem(
    val title: String,
    val slug: String,
    val thumb: String,
    val type: String,
    val latestChapter: String,
    val rating: String,
    val synopsis: String,
    val genres: List<String>,
    val isHot: Boolean = false,
    val isNew: Boolean = false
)

fun RawMangaItem.toMangaItem(): MangaItem {
    val formatSlug = taxonomy?.Format?.firstOrNull()?.let { it.slug ?: it.name }
    val rawType = when {
        !formatSlug.isNullOrBlank() -> formatSlug.uppercase()
        !country_id.isNullOrBlank() -> when (country_id.uppercase()) {
            "KR" -> "MANHWA"
            "JP" -> "MANGA"
            "CN" -> "MANHUA"
            else -> "MANGA"
        }
        !type.isNullOrBlank() -> type.uppercase()
        else -> "MANGA"
    }

    val genreList = taxonomy?.Genre?.mapNotNull { it.name } ?: genres ?: emptyList()

    val rawChapter = latest_chapter ?: chapter ?: latest_chapter_number?.toString()
    val formattedChapter = rawChapter?.let {
        if (it.lowercase().contains("ch")) it else "Ch. $it"
    } ?: "Ch. ?"

    val rawRating = rating ?: user_rate?.toString()
    val formattedRating = if (!rawRating.isNullOrBlank() && rawRating != "0") rawRating else "0"

    return MangaItem(
        title = title?.takeIf { it.isNotBlank() } ?: "Untitled",
        slug = slug ?: manga_id ?: "",
        thumb = thumb ?: cover_image_url ?: cover ?: "",
        type = rawType,
        latestChapter = formattedChapter,
        rating = formattedRating,
        synopsis = synopsis ?: description ?: "",
        genres = genreList,
        isHot = is_hot ?: false,
        isNew = is_new ?: false
    )
}

// =============================================================================
// HOME
// =============================================================================
data class HomeResponse(
    val status: Boolean? = null,
    val data: HomeData? = null
)

data class HomeData(
    val project_update: ApiEnvelope<List<RawMangaItem>>? = null,
    val mirror_update: ApiEnvelope<List<RawMangaItem>>? = null,
    val recommended: RecommendedBlock? = null,
    val top: TopBlock? = null
)

data class RecommendedBlock(
    val manhwa: ApiEnvelope<List<RawMangaItem>>? = null,
    val manga: ApiEnvelope<List<RawMangaItem>>? = null,
    val manhua: ApiEnvelope<List<RawMangaItem>>? = null
)

data class TopBlock(
    val daily: ApiEnvelope<List<RawMangaItem>>? = null,
    val weekly: ApiEnvelope<List<RawMangaItem>>? = null,
    @SerializedName("all_time") val allTime: ApiEnvelope<List<RawMangaItem>>? = null
)

// =============================================================================
// DETAIL
// =============================================================================
data class DetailResponse(
    val status: Boolean? = null,
    val success: Boolean? = null,
    val data: DetailData? = null
)

data class DetailData(
    val title: String? = null,
    val slug: String? = null,
    val alternative_title: String? = null,
    val thumb: String? = null,
    val thumbnail: String? = null,
    val cover_image_url: String? = null,
    val cover_portrait_url: String? = null,
    val type: String? = null,
    val country_id: String? = null,
    val status: JsonElement? = null,
    val release_year: String? = null,
    val year: String? = null,
    val rating: String? = null,
    val user_rate: JsonElement? = null,
    val views: String? = null,
    val followers: String? = null,
    val synopsis: String? = null,
    val description: String? = null,
    val taxonomy: TaxonomyMap? = null,
    val chapters: List<RawChapterEntry>? = null,
    val recommendations: List<RawMangaItem>? = null
)

data class RawChapterEntry(
    val chapter_id: String? = null,
    val chapter_title: String? = null,
    val chapter_number: JsonElement? = null,
    val chapter: JsonElement? = null,
    val chapter_url: String? = null,
    val link: String? = null,
    val slug: String? = null,
    val chapter_slug: String? = null,
    val release_date: String? = null,
    val views: JsonElement? = null
)

data class ChapterEntry(
    val id: String,
    val title: String,
    val number: String,
    val releaseDate: String
)

fun RawChapterEntry.toChapterEntry(): ChapterEntry {
    val id = chapter_slug ?: slug ?: chapter_url ?: link ?: chapter_id ?: ""
    val number = (chapter_number ?: chapter)?.toString()?.trim('"') ?: "?"
    val title = chapter_title?.takeIf { it.isNotBlank() } ?: "Chapter $number"
    return ChapterEntry(
        id = id,
        title = title,
        number = number,
        releaseDate = release_date ?: ""
    )
}

// =============================================================================
// READ / CHAPTER
// =============================================================================
data class ReadResponse(
    val success: Boolean? = null,
    val data: ReadData? = null
)

data class ReadData(
    val chapter_id: String? = null,
    val manga_id: String? = null,
    val chapter_number: JsonElement? = null,
    val chapter_title: String? = null,
    val prev_chapter_id: String? = null,
    val next_chapter_id: String? = null,
    val images: JsonElement? = null
)

/** images can be either List<String> or List<{index,url,alt}> — normalize both. */
fun ReadData.imageUrls(): List<String> {
    val el = images ?: return emptyList()
    if (!el.isJsonArray) return emptyList()
    return el.asJsonArray.mapNotNull { item ->
        when {
            item.isJsonPrimitive -> item.asString
            item.isJsonObject -> item.asJsonObject.get("url")?.asString
            else -> null
        }
    }
}

// =============================================================================
// FILTER / EXPLORE
// =============================================================================
data class FilterResponse(
    val success: Boolean? = null,
    val data: FilterData? = null
)

data class FilterData(
    val comics: List<RawMangaItem>? = null,
    val hasNext: Boolean? = null,
    val nextPage: Int? = null
)

// =============================================================================
// SEARCH
// =============================================================================
data class SearchResponse(
    val success: Boolean? = null,
    val status: JsonElement? = null,
    val data: SearchData? = null
)

data class SearchData(
    val comics: List<RawMangaItem>? = null,
    val results: List<RawMangaItem>? = null,
    val data: List<RawMangaItem>? = null
)
