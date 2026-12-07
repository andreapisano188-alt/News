package it.news.reader

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.net.HttpURLConnection
import java.net.URL

object NewsRepository {
    suspend fun load(feeds: List<Feed>): List<Article> = coroutineScope {
        feeds.map { f -> async(Dispatchers.IO) { runCatching { fetch(f) }.getOrDefault(emptyList()) } }
            .awaitAll().flatten()
            .distinctBy { it.link }
            .sortedByDescending { it.date }
    }

    private fun fetch(f: Feed): List<Article> {
        val c = URL(f.url).openConnection() as HttpURLConnection
        c.connectTimeout = 10000
        c.readTimeout = 10000
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) NotizieApp")
        return c.inputStream.use { RssParser.parse(it, f).take(25) }
    }
}
