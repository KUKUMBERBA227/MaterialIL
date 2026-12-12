package com.materiall.launcher

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    prefs: LauncherPrefs,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val apps by produceState(initialValue = emptyList<AppItem>()) {
        value = AppRepo.loadApps(context)
    }
    var filesGranted by remember { mutableStateOf(SearchRepo.hasPermission(context)) }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res -> filesGranted = res.values.any { it } }

    // Запрос доступа к файлам — только когда пользователь начал искать.
    LaunchedEffect(query) {
        if (query.isNotBlank() && !filesGranted) permLauncher.launch(SearchRepo.permissions)
    }

    val files by produceState(initialValue = emptyList<FileItem>(), query, filesGranted) {
        value = if (query.isBlank()) emptyList()
        else withContext(Dispatchers.IO) {
            SearchRepo.findFiles(context, query) + SearchRepo.findDocuments(context, prefs.docTree, query)
        }
    }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val dock = apps.take(4)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            if (query.isBlank()) ClockCard(prefs)

            LazyVerticalGrid(
                columns = GridCells.Fixed(prefs.columns),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.packageName + it.activityName }) { app ->
                    AppTile(app, prefs, context)
                }
            }

            if (query.isBlank()) {
                DockRow(dock, prefs, context)
            } else {
                FileResults(files, context, query)
            }
            Spacer(Modifier.height(96.dp)) // место под фиксированную строку поиска
        }

        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            onWebSearch = { SearchRepo.webSearch(context, query) },
            onOpenSettings = onOpenSettings,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}

@Composable
private fun FileResults(files: List<FileItem>, context: Context, query: String) {
    if (files.isEmpty()) return
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(200.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
            listItems(files) { f ->
                Text(
                    f.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                        .clickable { SearchRepo.openFile(context, f) }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun ClockCard(prefs: LauncherPrefs) {
    val now = remember { Date() }
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    val date = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(time, fontSize = 56.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(date, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AppTile(app: AppItem, prefs: LauncherPrefs, context: Context) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable { AppRepo.launch(context, app) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIcon(app, prefs, Modifier.size(56.dp))
        Text(
            app.label, maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun DockRow(apps: List<AppItem>, prefs: LauncherPrefs, context: Context) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        apps.forEach { app ->
            Box(Modifier.clickable { AppRepo.launch(context, app) }) {
                AppIcon(app, prefs, Modifier.size(56.dp))
            }
        }
    }
}

/** Иконка в стиле M3D: форма из настроек, монохромный тинт или оригинал. */
@Composable
fun AppIcon(app: AppItem, prefs: LauncherPrefs, modifier: Modifier = Modifier) {
    val shape: Shape = when (prefs.iconShape) {
        0 -> CircleShape
        1 -> RoundedCornerShape(16.dp)
        else -> RoundedCornerShape(30.dp)
    }
    val filter: ColorFilter? = if (prefs.iconTint) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    } else null

    Box(
        modifier.clip(shape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = BitmapPainter(app.iconBitmap),
            contentDescription = app.label,
            colorFilter = filter,
            modifier = Modifier.fillMaxSize(0.7f)
        )
    }
}

/** Фиксированная строка поиска внизу: приложения и файлы по вводу, кнопка веб-поиска. */
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onWebSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Приложения, файлы, поиск") },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f)
        )
        if (query.isNotBlank()) {
            IconButton(onClick = onWebSearch) {
                Icon(Icons.Filled.Language, contentDescription = "Искать в браузере",
                    tint = MaterialTheme.colorScheme.primary)
            }
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Настройки",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
