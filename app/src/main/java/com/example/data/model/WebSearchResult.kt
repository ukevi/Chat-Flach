package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WebPageSource(
    @Json(name = "title") val title: String,
    @Json(name = "url") val url: String,
    @Json(name = "snippet") val snippet: String? = null,
    @Json(name = "domain") val domain: String = extractDomain(url)
) {
    companion object {
        fun extractDomain(rawUrl: String): String {
            return try {
                val clean = rawUrl.removePrefix("https://").removePrefix("http://")
                val domain = clean.substringBefore("/").substringBefore("?")
                domain.removePrefix("www.")
            } catch (_: Exception) {
                "google.com"
            }
        }
    }
}

@JsonClass(generateAdapter = true)
data class WebSearchGroundingData(
    @Json(name = "queries") val queries: List<String> = emptyList(),
    @Json(name = "sources") val sources: List<WebPageSource> = emptyList(),
    @Json(name = "searchSummary") val searchSummary: String? = null
)
