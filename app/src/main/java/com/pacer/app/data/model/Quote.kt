package com.pacer.app.data.model

enum class QuoteAuthorFilter(val storageKey: String) {
    BOTH("both"),
    CLAPTON("clapton"),
    HENDRIX("hendrix");

    companion object {
        fun fromStorageKey(key: String?): QuoteAuthorFilter =
            entries.firstOrNull { it.storageKey == key } ?: BOTH
    }
}

data class Quote(
    val text: String,
    val author: String,
    val authorFilter: QuoteAuthorFilter
)

object PacerQuotes {
    val all: List<Quote> = listOf(
        Quote(
            text = "Knowledge speaks, but wisdom listens.",
            author = "Jimi Hendrix",
            authorFilter = QuoteAuthorFilter.HENDRIX
        ),
        Quote(
            text = "Music is how I check my soul.",
            author = "Jimi Hendrix",
            authorFilter = QuoteAuthorFilter.HENDRIX
        ),
        Quote(
            text = "It’s all about practice and listening.",
            author = "Eric Clapton",
            authorFilter = QuoteAuthorFilter.CLAPTON
        ),
        Quote(
            text = "Keep pushing even when your hands feel heavy.",
            author = "Eric Clapton",
            authorFilter = QuoteAuthorFilter.CLAPTON
        )
    )

    fun forFilter(filter: QuoteAuthorFilter): List<Quote> = when (filter) {
        QuoteAuthorFilter.BOTH -> all
        QuoteAuthorFilter.CLAPTON -> all.filter { it.authorFilter == QuoteAuthorFilter.CLAPTON }
        QuoteAuthorFilter.HENDRIX -> all.filter { it.authorFilter == QuoteAuthorFilter.HENDRIX }
    }

    fun pickRandom(
        filter: QuoteAuthorFilter,
        exclude: Quote? = null
    ): Quote {
        val pool = forFilter(filter).ifEmpty { all }
        val candidates = if (pool.size > 1 && exclude != null) {
            pool.filterNot { it == exclude }.ifEmpty { pool }
        } else {
            pool
        }
        return candidates.random()
    }
}
