package com.materiall.launcher

import android.Manifest
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile

@Immutable
data class FileItem(val name: String, val uri: Uri, val mime: String?)

/** Поиск файлов на телефоне (MediaStore) и веб-поиск в браузере. */
object SearchRepo {
    val permissions: Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO)
    else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

    fun hasPermission(context: Context): Boolean =
        permissions.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    fun findFiles(context: Context, query: String, limit: Int = 30): List<FileItem> {
        if (query.isBlank() || !hasPermission(context)) return emptyList()
        val base = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME, MediaStore.Files.FileColumns.MIME_TYPE)
        val args = Bundle().apply {
            putString(android.content.ContentResolver.QUERY_ARG_SQL_SELECTION,
                "${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?")
            putStringArray(android.content.ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, arrayOf("%$query%"))
            putString(android.content.ContentResolver.QUERY_ARG_SQL_SORT_ORDER,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC")
            putInt(android.content.ContentResolver.QUERY_ARG_LIMIT, limit)
        }
        val out = mutableListOf<FileItem>()
        context.contentResolver.query(base, projection, args, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                out += FileItem(c.getString(1) ?: "", ContentUris.withAppendedId(base, id), c.getString(2))
            }
        }
        return out
    }

    fun openFile(context: Context, item: FileItem) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(item.uri, item.mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
    }

    /** Открывает браузер с поиском. Если системного поиска нет — Google в браузере. */
    fun webSearch(context: Context, query: String) {
        val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    /** Рекурсивный поиск по папке документов, выбранной через SAF. Ограничен глубиной и числом результатов. */
    fun findDocuments(context: Context, treeUri: String, query: String, limit: Int = 30): List<FileItem> {
        if (query.isBlank() || treeUri.isBlank()) return emptyList()
        val root = DocumentFile.fromTreeUri(context, Uri.parse(treeUri)) ?: return emptyList()
        val out = mutableListOf<FileItem>()
        fun walk(dir: DocumentFile, depth: Int) {
            if (depth > 6) return
            for (f in dir.listFiles()) {
                if (out.size >= limit) return
                if (f.isDirectory) walk(f, depth + 1)
                else if (f.name?.contains(query, ignoreCase = true) == true) {
                    out += FileItem(f.name ?: "", f.uri, f.type)
                }
            }
        }
        walk(root, 0)
        return out
    }
}
