package com.hishabpro.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private var pendingBackup: String? = null
    private val createBackupRequest = 501
    private val restoreBackupRequest = 502
    private val chooseBackupFolderRequest = 503

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = filePathCallback
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/json", "text/plain", "*/*"))
                }
                startActivityForResult(intent, restoreBackupRequest)
                return true
            }
        }
        web.addJavascriptInterface(BackupBridge(), "HishabAndroid")
        web.loadUrl("file:///android_asset/index.html")
        setContentView(web)
    }

    inner class BackupBridge {
        @JavascriptInterface
        fun saveBackup(json: String) {
            runOnUiThread {
                pendingBackup = json
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                    putExtra(Intent.EXTRA_TITLE, "hishab-pro-backup.json")
                }
                startActivityForResult(intent, createBackupRequest)
            }
        }

        @JavascriptInterface
        fun saveSnapshot(json: String) {
            try {
                File(filesDir, "hishab_snapshot.json").writeText(json, Charsets.UTF_8)
            } catch (_: Exception) { }
        }

        @JavascriptInterface
        fun chooseAutomaticBackupFolder() {
            runOnUiThread {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                startActivityForResult(intent, chooseBackupFolderRequest)
            }
        }
    }

    private fun scheduleAutomaticBackup() {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "hishab_pro_daily_backup",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        if (requestCode == createBackupRequest) {
            val json = pendingBackup
            pendingBackup = null
            if (resultCode == RESULT_OK && resultData?.data != null && json != null) {
                try {
                    contentResolver.openOutputStream(resultData.data!!)?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    }
                    Toast.makeText(this, "Hishab Pro backup saved", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Could not save backup", Toast.LENGTH_LONG).show()
                }
            }
        } else if (requestCode == restoreBackupRequest) {
            if (resultCode == RESULT_OK && resultData?.data != null) {
                fileCallback?.onReceiveValue(arrayOf(resultData.data!!))
            } else {
                fileCallback?.onReceiveValue(null)
            }
            fileCallback = null
        } else if (requestCode == chooseBackupFolderRequest) {
            if (resultCode == RESULT_OK && resultData?.data != null) {
                val uri = resultData.data!!
                val flags = resultData.flags and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                try {
                    contentResolver.takePersistableUriPermission(uri, flags)
                    getSharedPreferences("hishab_pro", MODE_PRIVATE).edit()
                        .putString("backup_tree_uri", uri.toString()).apply()
                    scheduleAutomaticBackup()
                    Toast.makeText(this, "Daily automatic backup enabled", Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Could not enable automatic backup", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
