package com.materiall.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.drawable.Drawable
import android.os.Process
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

@Immutable
data class AppItem(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable
) {
    val iconBitmap: ImageBitmap by lazy { icon.toBitmap(192, 192).asImageBitmap() }
}

/** Загрузка приложений через LauncherApps: показывает все установленные launcher-приложения. */
object AppRepo {
    fun loadApps(context: Context): List<AppItem> {
        val apps = context.getSystemService(LauncherApps::class.java)
        return apps.getActivityList(null, Process.myUserHandle())
            .map {
                AppItem(
                    label = it.label.toString(),
                    packageName = it.applicationInfo.packageName,
                    activityName = it.componentName.className,
                    icon = it.getIcon(0)
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launch(context: Context, app: AppItem) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setClassName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
