package it.news.reader

import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NewsTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { NewsScreen() }
            }
        }
    }
}

@Composable
fun NewsTheme(content: @Composable () -> Unit) {
    val scheme = if (isSystemInDarkTheme()) darkColorScheme(
        primary = Color(0xFF8AB4F8), onPrimary = Color(0xFF062E6F),
        background = Color(0xFF202124), surface = Color(0xFF202124),
        onBackground = Color(0xFFE8EAED), onSurface = Color(0xFFE8EAED),
        secondaryContainer = Color(0xFF394457), onSecondaryContainer = Color(0xFFD2E3FC),
        surfaceVariant = Color(0xFF303134), onSurfaceVariant = Color(0xFF9AA0A6)
    ) else lightColorScheme(
        primary = Color(0xFF1A73E8),
        background = Color.White, surface = Color.White,
        onBackground = Color(0xFF202124), onSurface = Color(0xFF202124),
        secondaryContainer = Color(0xFFD2E3FC), onSecondaryContainer = Color(0xFF174EA6),
        surfaceVariant = Color(0xFFF1F3F4), onSurfaceVariant = Color(0xFF5F6368)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun NewsScreen(vm: NewsViewModel = viewModel()) {
    val open = vm.openArticle
    if (open != null) ReaderScreen(vm, open) else ListScreen(vm)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(vm: NewsViewModel) {
    var showCats by remember { mutableStateOf(false) }
    val shown = vm.articles.filter {
        (vm.region == null || it.region == vm.region) && (vm.category == null || it.category == vm.category)
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Notizie", fontWeight = FontWeight.Bold) },
            actions = {
                TextButton(onClick = { showCats = true }) { Text("Argomenti") }
                TextButton(onClick = { vm.refresh() }) { Text("Aggiorna") }
            }
        )
    }) { pad ->
        Column(Modifier.padding(pad)) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChip(selected = vm.region == null, onClick = { vm.region = null }, label = { Text("Tutte") }) }
                items(Region.values().toList()) { r ->
                    FilterChip(selected = vm.region == r, onClick = { vm.region = r }, label = { Text(r.label) })
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChip(selected = vm.category == null, onClick = { vm.category = null }, label = { Text("Per te") }) }
                items(Category.values().filter { it in vm.selected }) { c ->
                    FilterChip(selected = vm.category == c, onClick = { vm.category = c }, label = { Text(c.label) })
                }
            }
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (!vm.loading && shown.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Nessuna notizia. Controlla la connessione o gli argomenti.")
                }
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                itemsIndexed(shown, key = { _, a -> a.link }) { i, a ->
                    if (i == 0 && a.image != null) HeroItem(a) { vm.open(a) } else RowItem(a) { vm.open(a) }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }

    if (showCats) {
        AlertDialog(
            onDismissRequest = { showCats = false },
            confirmButton = { TextButton(onClick = { showCats = false }) { Text("Fatto") } },
            title = { Text("Che notizie vuoi leggere?") },
            text = {
                Column {
                    Category.values().forEach { c ->
                        Row(Modifier.fillMaxWidth().clickable { vm.toggle(c) },
                            verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = c in vm.selected, onCheckedChange = { vm.toggle(c) })
                            Text(c.label)
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun Meta(a: Article) {
    val ago = if (a.date > 0)
        " · " + DateUtils.getRelativeTimeSpanString(a.date, System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE) else ""
    Text(a.category.label.uppercase(), style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
    Text("${a.source}$ago", style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(4.dp))
}

@Composable
fun HeroItem(a: Article, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp)) {
        AsyncImage(
            model = a.image, contentDescription = null,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(10.dp))
        Meta(a)
        Text(a.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            maxLines = 4, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun RowItem(a: Article, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Meta(a)
            Text(a.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                maxLines = 4, overflow = TextOverflow.Ellipsis)
        }
        if (a.image != null) {
            Spacer(Modifier.width(12.dp))
            AsyncImage(
                model = a.image, contentDescription = null,
                modifier = Modifier.size(92.dp).clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )
        }
    }
}
