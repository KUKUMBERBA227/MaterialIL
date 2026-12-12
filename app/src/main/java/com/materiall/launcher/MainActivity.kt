package com.materiall.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = remember { LauncherPrefs(this) }
            var showSettings by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }

            MaterialLTheme(prefs) {
                Surface(modifier = Modifier, color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
                    if (showSettings) {
                        SettingsScreen(prefs, onBack = { prefs.save(); showSettings = false })
                        BackHandler { prefs.save(); showSettings = false }
                    } else {
                        HomeScreen(
                            prefs = prefs,
                            query = query,
                            onQueryChange = { query = it },
                            onOpenSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }
}
