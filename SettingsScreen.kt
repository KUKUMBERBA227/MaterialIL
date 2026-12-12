package com.materiall.launcher

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(prefs: LauncherPrefs, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner).statusBarsPadding(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Text("Тема", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Тёмная тема", Modifier.weight(1f))
                    Switch(checked = prefs.darkMode, onCheckedChange = { prefs.darkMode = it })
                }
            }

            item { Text("Источник цветов", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = prefs.source == PaletteSource.CUSTOM,
                        onClick = { prefs.source = PaletteSource.CUSTOM },
                        label = { Text("Своя палитра") }
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        FilterChip(
                            selected = prefs.source == PaletteSource.WALLPAPER,
                            onClick = { prefs.source = PaletteSource.WALLPAPER },
                            label = { Text("Из обоев") }
                        )
                    }
                }
            }

            if (prefs.source == PaletteSource.CUSTOM) {
                item { ColorPickerRow("Основной", prefs.primary) { prefs.primary = it } }
                item { ColorPickerRow("Вторичный", prefs.secondary) { prefs.secondary = it } }
                item { ColorPickerRow("Третичный", prefs.tertiary) { prefs.tertiary = it } }
                item { ColorPickerRow("Фон", prefs.surface) { prefs.surface = it } }
            }

            item { Text("Иконки", style = MaterialTheme.typography.titleMedium) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Круг", "Квадрат", "Squircle").forEachIndexed { i, name ->
                        FilterChip(
                            selected = prefs.iconShape == i,
                            onClick = { prefs.iconShape = i },
                            label = { Text(name) }
                        )
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Монохромные иконки M3D", Modifier.weight(1f))
                    Switch(checked = prefs.iconTint, onCheckedChange = { prefs.iconTint = it })
                }
            }

            item { Text("Сетка и поиск", style = MaterialTheme.typography.titleMedium) }
            item {
                val ctx = LocalContext.current
                val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
                    if (uri != null) {
                        ctx.contentResolver.takePersistableUriPermission(uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        prefs.docTree = uri.toString()
                        prefs.save()
                    }
                }
                Column {
                    Text(if (prefs.docTree.isBlank()) "Папка документов: не выбрана"
                         else "Папка документов выбрана")
                    Button(onClick = { pick.launch(null) }) { Text("Выбрать папку документов") }
                }
            }
            item {
                Column {
                    Text("Колонок: ${prefs.columns}")
                    Slider(
                        value = prefs.columns.toFloat(),
                        onValueChange = { prefs.columns = it.toInt() },
                        valueRange = 3f..6f,
                        steps = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorPickerRow(label: String, color: Color, onChange: (Color) -> Unit) {
    val presets = listOf(
        Color(0xFF6750A4), Color(0xFF625B71), Color(0xFF7D5260),
        Color(0xFF1C1B1F), Color(0xFF006A6A), Color(0xFF8B5000),
        Color(0xFF0061A4), Color(0xFF2E7D32)
    )
    Column {
        Text(label)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { c ->
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(c)
                        .clickable { onChange(c) }
                )
            }
        }
    }
}
