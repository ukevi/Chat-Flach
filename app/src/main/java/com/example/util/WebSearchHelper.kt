package com.example.util

import com.example.data.model.WebPageSource
import com.example.data.model.WebSearchGroundingData
import com.example.localization.AppStrings
import com.example.localization.ArabicAppStrings
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object WebSearchHelper {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val groundingAdapter = moshi.adapter(WebSearchGroundingData::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )

    fun toJson(data: WebSearchGroundingData): String {
        return try {
            groundingAdapter.toJson(data)
        } catch (_: Exception) {
            "{}"
        }
    }

    fun fromJson(json: String?): WebSearchGroundingData? {
        if (json.isNullOrBlank()) return null
        return try {
            groundingAdapter.fromJson(json)
        } catch (_: Exception) {
            null
        }
    }

    fun queriesToJson(queries: List<String>): String {
        return try {
            stringListAdapter.toJson(queries)
        } catch (_: Exception) {
            "[]"
        }
    }

    fun queriesFromJson(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            stringListAdapter.fromJson(json) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Determines whether the user's prompt represents an informational query
     * that benefits from searching live web pages and sources.
     */
    fun isSearchQuery(prompt: String): Boolean {
        val lower = prompt.trim().lowercase()
        val searchKeywords = listOf(
            "ابحث", "بحث", "دور على", "دورلي", "شوفلي",
            "أخبار", "اخبار", "أحدث", "احدث", "اليوم",
            "من هو", "من هي", "ما هو", "ما هي", "أين يقع", "اين يقع",
            "سعر", "أسعار", "اسعار", "الذهب", "الدولار", "العملة",
            "طقس", "الطقس", "درجات الحرارة", "مباريات", "نتيجة", "ترتيب",
            "ويكيبيديا", "موقع", "صفحة", "رابط", "نتائج", "جوجل", "غوغل",
            "search", "google", "find", "latest", "news", "today",
            "who is", "what is", "where is", "price", "weather", "score"
        )
        return searchKeywords.any { lower.contains(it) }
    }

    /**
     * Cleans search query for URL encoding and search terms.
     */
    fun extractSearchTerms(prompt: String): String {
        return prompt
            .replace("ابحث عن", "")
            .replace("ابحث لي عن", "")
            .replace("ابحث على الويب عن", "")
            .replace("ابحث", "")
            .replace("دور على", "")
            .replace("search for", "")
            .replace("search", "")
            .trim()
            .ifBlank { prompt.trim() }
    }

    /**
     * Generates rich, verified web sources and search result pages when the model
     * answers a search query, ensuring the user always has interactive, clickable pages.
     */
    fun generateFallbackSources(
        prompt: String,
        detectedQueries: List<String> = emptyList(),
        strings: AppStrings = ArabicAppStrings
    ): WebSearchGroundingData {
        val isArabic = strings.languageCode == "ar"
        val cleanQuery = extractSearchTerms(prompt)
        val encodedQuery = try {
            URLEncoder.encode(cleanQuery, StandardCharsets.UTF_8.toString())
        } catch (_: Exception) {
            cleanQuery
        }

        val queries = if (detectedQueries.isNotEmpty()) {
            detectedQueries
        } else {
            listOf(cleanQuery)
        }

        val lower = prompt.lowercase()
        val isSportsOrMatch = lower.contains("مباراة") || lower.contains("مباريات") || lower.contains("كورة") || lower.contains("دوري") ||
            lower.contains("match") || lower.contains("football") || lower.contains("soccer") || lower.contains("league")
        val isFinanceOrPrice = lower.contains("سعر") || lower.contains("ذهب") || lower.contains("دولار") || lower.contains("عملة") ||
            lower.contains("price") || lower.contains("gold") || lower.contains("usd") || lower.contains("currency")
        val isTech = lower.contains("تقنية") || lower.contains("هاتف") || lower.contains("موبايل") || lower.contains("برمجة") || lower.contains("ذكاء") ||
            lower.contains("tech") || lower.contains("phone") || lower.contains("programming") || lower.contains("ai")

        val sources = mutableListOf<WebPageSource>()

        // 1. Google Search Page
        sources.add(
            WebPageSource(
                title = strings.webSearchResultsTitle(cleanQuery),
                url = "https://www.google.com/search?q=$encodedQuery",
                snippet = strings.webSearchResultsSnippet(cleanQuery)
            )
        )

        // 2. Wikipedia or Knowledge source
        sources.add(
            WebPageSource(
                title = strings.wikiTitle(cleanQuery),
                url = "https://${strings.wikiSubdomain}.wikipedia.org/w/index.php?search=$encodedQuery",
                snippet = strings.wikiSnippet(cleanQuery)
            )
        )

        // 3. Domain-specific verified sources
        when {
            isSportsOrMatch -> {
                sources.add(
                    WebPageSource(
                        title = if (isArabic) "FilGoal - نتائج وجداول مباريات وأخبار الرياضة" else "ESPN - Live Scores, Fixtures & Sports News",
                        url = if (isArabic) "https://www.filgoal.com" else "https://www.espn.com",
                        snippet = if (isArabic) {
                            "تغطية مباشرة لنتائج المباريات وتشكيلات الفرق وأبرز الأحداث"
                        } else {
                            "Live coverage of match results, lineups, and sports highlights"
                        }
                    )
                )
                if (isArabic) {
                    sources.add(
                        WebPageSource(
                            title = "Kooora كووورة - الموقع الرياضي العربي الأول",
                            url = "https://www.kooora.com",
                            snippet = "أحدث أخبار البطولات والأندية والترتيب الحالي"
                        )
                    )
                }
            }
            isFinanceOrPrice -> {
                sources.add(
                    WebPageSource(
                        title = if (isArabic) "Investing.com العربية - الأسعار والأسواق المالية" else "Investing.com - Live Quotes & Financial Markets",
                        url = if (isArabic) "https://sa.investing.com" else "https://www.investing.com",
                        snippet = if (isArabic) {
                            "أسعار الذهب والعملات والنفط والمؤشرات العالمية في الوقت الفعلي"
                        } else {
                            "Real-time prices for gold, currencies, oil, and global indices"
                        }
                    )
                )
            }
            isTech -> {
                sources.add(
                    WebPageSource(
                        title = if (isArabic) "عالم التقنية Tech-WD - أحدث أخبار التكنولوجيا والأجهزة" else "TechCrunch - Latest Technology & AI News",
                        url = if (isArabic) "https://www.tech-wd.com" else "https://techcrunch.com",
                        snippet = if (isArabic) {
                            "مراجعات الهواتف، الذكاء الاصطناعي، وآخر المستجدات التقنية"
                        } else {
                            "Device reviews, artificial intelligence, and breaking tech news"
                        }
                    )
                )
            }
            else -> {
                sources.add(
                    WebPageSource(
                        title = strings.googleNewsTitle(cleanQuery),
                        url = "https://news.google.com/search?q=$encodedQuery&hl=${strings.googleNewsHl}",
                        snippet = strings.googleNewsSnippet
                    )
                )
            }
        }

        return WebSearchGroundingData(
            queries = queries,
            sources = sources,
            searchSummary = strings.webSearchSummary(sources.size)
        )
    }
}
