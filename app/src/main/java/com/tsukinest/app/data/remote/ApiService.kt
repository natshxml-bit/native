package com.tsukinest.app.data.remote

import com.tsukinest.app.data.model.DetailResponse
import com.tsukinest.app.data.model.FilterResponse
import com.tsukinest.app.data.model.HomeResponse
import com.tsukinest.app.data.model.ReadResponse
import com.tsukinest.app.data.model.SearchResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Sengaja HANYA hit domain website (tsukinest.my.id/api/proxy/...), sama persis
 * seperti browser. Backend cnest asli + api key gak pernah disentuh di sisi app,
 * proxy Next.js di Vercel yang nempelin x-api-key server-to-server.
 */
private const val BASE_URL = "https://tsukinest.my.id/"

interface ApiService {
    @GET("api/proxy/home")
    suspend fun getHome(): HomeResponse

    @GET("api/proxy/detail/{slug}")
    suspend fun getDetail(@Path("slug") slug: String): DetailResponse

    @GET("api/proxy/chapter/{chapterSlug}")
    suspend fun getChapter(@Path("chapterSlug") chapterSlug: String): ReadResponse

    @GET("api/proxy/filter")
    suspend fun getFilter(
        @Query("type") type: String? = null,
        @Query("order") order: String = "popular",
        @Query("page") page: Int = 1
    ): FilterResponse

    @GET("api/proxy/search")
    suspend fun getSearch(
        @Query("q") query: String,
        @Query("page") page: Int = 1
    ): SearchResponse
}

object RetrofitClient {
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
