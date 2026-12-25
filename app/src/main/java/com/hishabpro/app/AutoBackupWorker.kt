package com.hishabpro.app

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.io.File

class AutoBackupWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        return try {
            val prefs = applicationContext.getSharedPreferences("hishab_pro", Context.MODE_PRIVATE)
            val treeText = prefs.getString("backup_tree_uri", null) ?: return Result.success()
            val snapshot = File(applicationContext.filesDir, "hishab_snapshot.json")
            if (!snapshot.exists()) return Result.success()

            val tree = DocumentFile.fromTreeUri(applicationContext, Uri.parse(treeText))
                ?: return Result.retry()
            val target = tree.findFile("hishab-pro-auto-backup.json")
                ?: tree.createFile("application/json", "hishab-pro-auto-backup.json")
                ?: return Result.retry()

            applicationContext.contentResolver.openOutputStream(target.uri, "wt")?.use { output ->
                snapshot.inputStream().use { input -> input.copyTo(output) }
            } ?: return Result.retry()

            prefs.edit().putLong("last_auto_backup", System.currentTimeMillis()).apply()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
