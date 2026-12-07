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
    private val imgTag = Regex("<img[^>]+src=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
    private val imgExt = Regex("\\.(jpe?g|png|webp|gif)(\\?.*)?$", RegexOption.IGNORE_CASE)

    fun parse(stream: InputStream, feed: Feed): List<Article> {
        val p = Xml.newPullParser()
        p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        p.setInput(stream, null)
        val out = mutableListOf<Article>()
        var inItem = false
        var title = ""; var link = ""; var desc = ""; var date = ""; var content = ""
        var image: String? = null
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "item", "entry" -> {
                        inItem = true; title = ""; link = ""; desc = ""; date = ""; content = ""; image = null
                    }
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
                    "content:encoded" -> if (inItem) content = readText(p)
                    "pubDate", "updated", "published", "dc:date" -> if (inItem) date = readText(p)
                    "media:thumbnail" -> if (inItem && image == null) image = p.getAttributeValue(null, "url")
                    "media:content", "enclosure" -> if (inItem && image == null) {
                        val u = p.getAttributeValue(null, "url")
                        val type = p.getAttributeValue(null, "type") ?: ""
                        val medium = p.getAttributeValue(null, "medium") ?: ""
                        if (u != null && (medium == "image" || type.startsWith("image") || imgExt.containsMatchIn(u))) image = u
                    }
                }
            } else if (ev == XmlPullParser.END_TAG && (p.name == "item" || p.name == "entry")) {
                if (title.isNotBlank() && link.isNotBlank()) {
                    val img = fixUrl(image)
                        ?: fixUrl(imgTag.find(desc)?.groupValues?.get(1))
                        ?: fixUrl(imgTag.find(content)?.groupValues?.get(1))
                    out += Article(clean(title), link.trim(), clean(desc).take(220), feed.name,
                        feed.category, feed.region, parseDate(date), img)
                }
                inItem = false
            }
            ev = p.next()
        }
        return out
    }

    private fun fixUrl(u: String?): String? {
        val t = u?.trim() ?: return null
        return when {
            t.startsWith("https://") -> t
            t.startsWith("http://") -> "https://" + t.removePrefix("http://")
            t.startsWith("//") -> "https:$t"
            else -> null
        }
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
