package it.news.reader

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(vm: NewsViewModel, a: Article) {
    val ctx = LocalContext.current
    val openInBrowser = { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(a.link))) }
    BackHandler { vm.close() }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(a.source) },
            navigationIcon = { TextButton(onClick = { vm.close() }) { Text("‹ Indietro") } },
            actions = { TextButton(onClick = { openInBrowser() }) { Text("Browser") } }
        )
    }) { pad ->
        when (val s = vm.reader) {
            ReaderState.Loading -> Box(Modifier.fillMaxSize().padding(pad), Alignment.Center) {
                CircularProgressIndicator()
            }
            ReaderState.Failed -> Column(
                Modifier.fillMaxSize().padding(pad).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Non riesco a mostrare questo articolo qui (potrebbe essere a pagamento o protetto).")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { openInBrowser() }) { Text("Apri nel browser") }
            }
            is ReaderState.Ok -> LazyColumn(
                Modifier.padding(pad),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(a.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                }
                (s.content.image ?: a.image)?.let { img ->
                    item {
                        AsyncImage(
                            model = img, contentDescription = null,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
                items(s.content.blocks) { b ->
                    when (b) {
                        is Block.Heading -> Text(b.text, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium)
                        is Block.Para -> Text(b.text, style = MaterialTheme.typography.bodyLarge, lineHeight = 26.sp)
                    }
                }
            }
        }
    }
}
