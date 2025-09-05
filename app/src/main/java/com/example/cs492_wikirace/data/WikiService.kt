package com.example.cs492_wikirace.data

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface WikiService {

    // Get Random Wiki
    @GET("api.php")
    suspend fun loadRandomWiki(
        @Query("format") format: String = "json",
        @Query("action") action: String = "query",
        @Query("list") list: String = "random",
        @Query("rnnamespace") rnnamespace: String = "0"
    ) : Response<RandomWiki>

    companion object {
        private const val BASE_URL = "https://en.wikipedia.org/w/"

        fun create(): WikiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(WikiService::class.java)
        }
    }
}