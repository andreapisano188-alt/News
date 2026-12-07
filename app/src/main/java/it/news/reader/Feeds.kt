package it.news.reader

enum class Region(val label: String) { ITALIA("Italia"), MONDO("Mondo") }

enum class Category(val label: String) {
    GENERALE("Generale"), TECNOLOGIA("Tecnologia"), INFORMATICA("Informatica"),
    PROGRAMMAZIONE("Programmazione"), CRIME("Crime"), SPORT("Sport"),
    SCIENZA("Scienza"), ECONOMIA("Economia")
}

data class Feed(val name: String, val url: String, val category: Category, val region: Region)

data class Article(
    val title: String, val link: String, val summary: String, val source: String,
    val category: Category, val region: Region, val date: Long, val image: String? = null
)

private fun f(n: String, u: String, c: Category, r: Region) = Feed(n, u, c, r)

val ALL_FEEDS = listOf(
    // ITALIA
    f("ANSA", "https://www.ansa.it/sito/ansait_rss.xml", Category.GENERALE, Region.ITALIA),
    f("Il Post", "https://www.ilpost.it/feed/", Category.GENERALE, Region.ITALIA),
    f("Corriere", "https://xml2.corriereobjects.it/rss/homepage.xml", Category.GENERALE, Region.ITALIA),
    f("ANSA Tecnologia", "https://www.ansa.it/sito/notizie/tecnologia/tecnologia_rss.xml", Category.TECNOLOGIA, Region.ITALIA),
    f("Repubblica Tecnologia", "https://www.repubblica.it/rss/tecnologia/rss2.0.xml", Category.TECNOLOGIA, Region.ITALIA),
    f("HDblog", "https://www.hdblog.it/feed/", Category.TECNOLOGIA, Region.ITALIA),
    f("Punto Informatico", "https://www.punto-informatico.it/feed/", Category.INFORMATICA, Region.ITALIA),
    f("ANSA Cronaca", "https://www.ansa.it/sito/notizie/cronaca/cronaca_rss.xml", Category.CRIME, Region.ITALIA),
    f("Corriere Cronache", "https://xml2.corriereobjects.it/rss/cronache.xml", Category.CRIME, Region.ITALIA),
    f("Repubblica Cronaca", "https://www.repubblica.it/rss/cronaca/rss2.0.xml", Category.CRIME, Region.ITALIA),
    f("ANSA Sport", "https://www.ansa.it/sito/notizie/sport/sport_rss.xml", Category.SPORT, Region.ITALIA),
    f("ANSA Scienza", "https://www.ansa.it/sito/notizie/scienze/scienze_rss.xml", Category.SCIENZA, Region.ITALIA),
    f("ANSA Economia", "https://www.ansa.it/sito/notizie/economia/economia_rss.xml", Category.ECONOMIA, Region.ITALIA),
    // MONDO
    f("BBC World", "https://feeds.bbci.co.uk/news/world/rss.xml", Category.GENERALE, Region.MONDO),
    f("The Guardian", "https://www.theguardian.com/world/rss", Category.GENERALE, Region.MONDO),
    f("Al Jazeera", "https://www.aljazeera.com/xml/rss/all.xml", Category.GENERALE, Region.MONDO),
    f("BBC Tech", "https://feeds.bbci.co.uk/news/technology/rss.xml", Category.TECNOLOGIA, Region.MONDO),
    f("The Verge", "https://www.theverge.com/rss/index.xml", Category.TECNOLOGIA, Region.MONDO),
    f("Ars Technica", "https://feeds.arstechnica.com/arstechnica/index", Category.INFORMATICA, Region.MONDO),
    f("The Hacker News", "https://feeds.feedburner.com/TheHackersNews", Category.INFORMATICA, Region.MONDO),
    f("Hacker News", "https://hnrss.org/frontpage", Category.PROGRAMMAZIONE, Region.MONDO),
    f("DEV Community", "https://dev.to/feed", Category.PROGRAMMAZIONE, Region.MONDO),
    f("Guardian Crime", "https://www.theguardian.com/uk/ukcrime/rss", Category.CRIME, Region.MONDO),
    f("BBC Sport", "https://feeds.bbci.co.uk/sport/rss.xml", Category.SPORT, Region.MONDO),
    f("BBC Science", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", Category.SCIENZA, Region.MONDO),
    f("BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", Category.ECONOMIA, Region.MONDO),
)
