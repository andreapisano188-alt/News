package it.news.reader

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { NewsScreen() }
            }
        }
    }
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
    val ctx = LocalContext.current
    val shown = vm.articles.filter { vm.region == null || it.region == vm.region }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Notizie") },
            actions = {
                TextButton(onClick = { showCats = true }) { Text("Categorie") }
                TextButton(onClick = { vm.refresh() }) { Text("Aggiorna") }
            }
        )
    }) { pad ->
        Column(Modifier.padding(pad)) {
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vm.region == null, onClick = { vm.region = null }, label = { Text("Tutte") })
                Region.values().forEach { r ->
                    FilterChip(selected = vm.region == r, onClick = { vm.region = r }, label = { Text(r.label) })
                }
            }
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 4.dp))
            if (!vm.loading && shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nessuna notizia. Controlla la connessione o le categorie.")
                }
            }
            LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(shown, key = { it.link }) { a ->
                    Card(Modifier.fillMaxWidth().clickable { vm.open(a) }) {
                        Column(Modifier.padding(14.dp)) {
                            Text(a.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            if (a.summary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(a.summary, maxLines = 3, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            val ago = if (a.date > 0)
                                " • " + DateUtils.getRelativeTimeSpanString(a.date, System.currentTimeMillis(),
                                    DateUtils.MINUTE_IN_MILLIS) else ""
                            Text("${a.source} • ${a.category.label}$ago",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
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
