package it.news.reader

import android.text.Html
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale

object RssParser {
    private val formats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )

    fun parse(stream: InputStream, feed: Feed): List<Article> {
        val p = Xml.newPullParser()
        p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        p.setInput(stream, null)
        val out = mutableListOf<Article>()
        var inItem = false
        var title = ""; var link = ""; var desc = ""; var date = ""
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "item", "entry" -> { inItem = true; title = ""; link = ""; desc = ""; date = "" }
                    "title" -> if (inItem) title = readText(p)
                    "link" -> if (inItem) {
                        val href = p.getAttributeValue(null, "href")
                        val rel = p.getAttributeValue(null, "rel")
                        val t = readText(p).trim()
                        if (!href.isNullOrBlank()) {
                            if ((rel == null || rel == "alternate") && link.isBlank()) link = href
                        } else if (t.isNotBlank()) link = t
                    }
                    "description", "summary" -> if (inItem) desc = readText(p)
                    "pubDate", "updated", "published", "dc:date" -> if (inItem) date = readText(p)
                }
            } else if (ev == XmlPullParser.END_TAG && (p.name == "item" || p.name == "entry")) {
                if (title.isNotBlank() && link.isNotBlank()) {
                    out += Article(clean(title), link.trim(), clean(desc).take(220), feed.name,
                        feed.category, feed.region, parseDate(date))
                }
                inItem = false
            }
            ev = p.next()
        }
        return out
    }

    private fun readText(p: XmlPullParser): String {
        val sb = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (p.next()) {
                XmlPullParser.TEXT -> sb.append(p.text)
                XmlPullParser.START_TAG -> depth++
                XmlPullParser.END_TAG -> depth--
                XmlPullParser.END_DOCUMENT -> return sb.toString()
            }
        }
        return sb.toString()
    }

    private fun clean(s: String): String =
        Html.fromHtml(s, Html.FROM_HTML_MODE_LEGACY).toString().replace('\uFFFC', ' ').trim()

    private fun parseDate(s: String): Long {
        val t = s.trim()
        if (t.isEmpty()) return 0
        for (f in formats) {
            try { return SimpleDateFormat(f, Locale.ENGLISH).parse(t)!!.time } catch (_: Exception) {}
        }
        return 0
    }
}
