package it.news.reader

import org.jsoup.Jsoup
import org.jsoup.nodes.Element

sealed class Block {
    data class Heading(val text: String) : Block()
    data class Para(val text: String) : Block()
}

data class ReaderContent(val image: String?, val blocks: List<Block>)

sealed class ReaderState {
    object Loading : ReaderState()
    object Failed : ReaderState()
    data class Ok(val content: ReaderContent) : ReaderState()
}

object ArticleReader {
    private const val JUNK = "script,style,nav,aside,footer,form,iframe,noscript,button," +
        "[class*=advert],[class*=banner],[class*=social],[class*=share],[class*=related]," +
        "[class*=comment],[id*=comment],[class*=newsletter],[class*=cookie],[class*=sponsor]," +
        "[class*=promo],[class*=paywall],[id*=cookie],[class*=outbrain],[class*=taboola]"

    fun load(url: String): ReaderContent? {
        val doc = Jsoup.connect(url)
            .userAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
            .timeout(12000).followRedirects(true).maxBodySize(3_000_000).get()

        val image = doc.selectFirst("meta[property=og:image]")?.attr("content")?.takeIf { it.startsWith("http") }
        doc.select(JUNK).remove()

        var box: Element? = doc.selectFirst("article")
        if (box == null || box.select("p").size < 3) box = bestBox(doc.body())

        val blocks = mutableListOf<Block>()
        var last = ""
        for (e in box.select("h2, h3, p")) {
            val t = e.text().trim()
            if (t == last) continue
            if (e.tagName() == "p") { if (t.length >= 40) blocks += Block.Para(t) }
            else if (t.length in 3..120) blocks += Block.Heading(t)
            last = t
        }
        return if (blocks.count { it is Block.Para } >= 2) ReaderContent(image, blocks) else null
    }

    private fun bestBox(body: Element): Element {
        var best: Element = body
        var bestScore = 0
        for (e in body.select("div, section, main")) {
            val score = e.children().filter { it.tagName() == "p" }.sumOf { it.text().length }
            if (score > bestScore) { bestScore = score; best = e }
        }
        return best
    }
}
