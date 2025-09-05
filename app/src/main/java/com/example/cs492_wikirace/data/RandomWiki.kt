package com.example.cs492_wikirace.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RandomWiki(
    val query : Random
)

@JsonClass(generateAdapter = true)
data class Random(
    val random : List<RandomList>
)

@JsonClass(generateAdapter = true)
data class RandomList(
    val title : String
)