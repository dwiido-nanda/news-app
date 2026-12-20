package com.dwiido.newsapp.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
    @GET("top-headlines")
    suspend fun topHeadlines(
        @Query("country") country: String = "us",
        @Query("category") category: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int = 20,
    ): Response<NewsResponse>

    @GET("everything")
    suspend fun everything(
        @Query("q") q: String,
        @Query("sortBy") sortBy: String,
        @Query("language") language: String = "en",
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int = 20,
    ): Response<NewsResponse>

    @GET("everything")
    suspend fun byDomain(
        @Query("domains") domains: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("pageSize") pageSize: Int = 10,
    ): Response<NewsResponse>
}
