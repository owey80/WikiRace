package com.example.cs492_wikirace.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

class RandomWikiRepository (
    private val service: WikiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private var cachedRandomWiki: RandomWiki? = null

    private val cacheMaxAge = 5.minutes
    private val timeSource = TimeSource.Monotonic
    private var timeStamp = timeSource.markNow()

    suspend fun loadRandomWiki() : Result<RandomWiki?> {
        return if (true) {
            withContext(ioDispatcher) {
                try {
                    val response = service.loadRandomWiki()
                    if (response.isSuccessful) {
                        cachedRandomWiki = response.body()
                        timeStamp = timeSource.markNow()
                        Result.success(cachedRandomWiki)
                    } else {
                        Result.failure(Exception(response.errorBody()?.string()))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        } else {
            Result.success(cachedRandomWiki!!)
        }
    }

    private fun shouldFetch(): Boolean =
        cachedRandomWiki == null
                || (timeStamp + cacheMaxAge).hasPassedNow()
}