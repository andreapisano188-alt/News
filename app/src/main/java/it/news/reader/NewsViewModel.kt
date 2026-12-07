package it.news.reader

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NewsViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("news", Context.MODE_PRIVATE)

    var selected by mutableStateOf(loadSelected())
        private set
    var region by mutableStateOf<Region?>(null)
    var category by mutableStateOf<Category?>(null)
    var articles by mutableStateOf<List<Article>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set

    var openArticle by mutableStateOf<Article?>(null)
        private set
    var reader by mutableStateOf<ReaderState>(ReaderState.Loading)
        private set

    init { refresh() }

    fun open(a: Article) {
        openArticle = a
        reader = ReaderState.Loading
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { ArticleReader.load(a.link) }.getOrNull() }
            if (openArticle?.link == a.link) reader = if (r != null) ReaderState.Ok(r) else ReaderState.Failed
        }
    }

    fun close() { openArticle = null }

    private fun loadSelected(): Set<Category> {
        val s = prefs.getStringSet("cats", null)
            ?: return setOf(Category.GENERALE, Category.TECNOLOGIA, Category.INFORMATICA,
                Category.PROGRAMMAZIONE, Category.CRIME)
        return s.mapNotNull { runCatching { Category.valueOf(it) }.getOrNull() }.toSet()
    }

    fun toggle(c: Category) {
        if (c in selected && category == c) category = null
        selected = if (c in selected) selected - c else selected + c
        prefs.edit().putStringSet("cats", selected.map { it.name }.toSet()).apply()
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            loading = true
            articles = NewsRepository.load(ALL_FEEDS.filter { it.category in selected })
            loading = false
        }
    }
}
