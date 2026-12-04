package com.thaer.invoices

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.webkit.WebViewAssetLoader
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var fileCb: ValueCallback<Array<Uri>>? = null
    private var camUri: Uri? = null
    private val reqFiles = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = false
            mediaPlaybackRequiresUserGesture = true
        }
        web.addJavascriptInterface(Bridge(), "AndroidBridge")
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val u = request.url
                if (u.host == "appassets.androidplatform.net") return false
                try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (_: Exception) {}
                return true
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView, cb: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                fileCb?.onReceiveValue(null)
                fileCb = cb
                val dir = File(cacheDir, "cam").apply { mkdirs() }
                val photo = File(dir, "cam_${System.currentTimeMillis()}.jpg")
                camUri = FileProvider.getUriForFile(this@MainActivity, "com.thaer.invoices.files", photo)
                val cam = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                    putExtra(MediaStore.EXTRA_OUTPUT, camUri)
                    addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val intent = if (params.isCaptureEnabled) cam else {
                    val pick = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        val types = params.acceptTypes.filter { it.isNotBlank() && it.contains("/") }.toTypedArray()
                        if (types.isNotEmpty()) putExtra(Intent.EXTRA_MIME_TYPES, types)
                        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, params.mode == FileChooserParams.MODE_OPEN_MULTIPLE)
                    }
                    Intent.createChooser(pick, "اختر الفاتورة").apply { putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cam)) }
                }
                return try { startActivityForResult(intent, reqFiles); true } catch (e: Exception) {
                    fileCb = null; Toast.makeText(this@MainActivity, "تعذّر فتح الكاميرا/الملفات", Toast.LENGTH_LONG).show(); false
                }
            }
        }
        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); web.saveState(outState) }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != reqFiles) return
        val cb = fileCb ?: return
        fileCb = null
        if (resultCode != RESULT_OK) { cb.onReceiveValue(null); return }
        val out = mutableListOf<Uri>()
        data?.clipData?.let { c -> for (i in 0 until c.itemCount) out.add(c.getItemAt(i).uri) }
        data?.data?.let { if (out.isEmpty()) out.add(it) }
        if (out.isEmpty()) camUri?.let { u ->
            val f = File(File(cacheDir, "cam"), u.lastPathSegment ?: "")
            if (f.exists() && f.length() > 0) out.add(u)
        }
        cb.onReceiveValue(if (out.isEmpty()) null else out.toTypedArray())
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("(function(){var o=document.querySelector('.ov.on');if(o){o.classList.remove('on');return 1}return 0})()") { r ->
            if (r != "1") finish()
        }
    }

    inner class Bridge {
        @JavascriptInterface
        fun saveFile(name: String, b64: String, mime: String): String = try {
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            // private copy used for open/share/print
            val outDir = File(cacheDir, "out").apply { mkdirs() }
            val local = File(outDir, name)
            FileOutputStream(local).use { it.write(bytes) }
            // public copy in Downloads
            if (Build.VERSION.SDK_INT >= 29) {
                val cv = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, name)
                    put(MediaStore.Downloads.MIME_TYPE, mime)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/فواتير اللجنة")
                }
                contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv)?.let { u ->
                    contentResolver.openOutputStream(u)?.use { it.write(bytes) }
                }
            } else {
                val d = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "").apply { mkdirs() }
                FileOutputStream(File(d, name)).use { it.write(bytes) }
            }
            "ok:" + local.name
        } catch (e: Exception) { "err:" + (e.message ?: "unknown") }

        private fun uriOf(n: String): Uri =
            FileProvider.getUriForFile(this@MainActivity, "com.thaer.invoices.files", File(File(cacheDir, "out"), n))

        @JavascriptInterface
        fun open(n: String, mime: String) = runOnUiThread {
            try {
                val i = Intent(Intent.ACTION_VIEW).setDataAndType(uriOf(n), mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(Intent.createChooser(i, "فتح بواسطة"))
            } catch (e: Exception) { Toast.makeText(this@MainActivity, "لا يوجد تطبيق لفتح الملف", Toast.LENGTH_LONG).show() }
        }

        @JavascriptInterface
        fun share(n: String, mime: String) = runOnUiThread {
            val i = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uriOf(n)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(i, "مشاركة"))
        }

        @JavascriptInterface
        fun print(n: String, mime: String) = runOnUiThread {
            val f = File(File(cacheDir, "out"), n)
            val pm = getSystemService(Context.PRINT_SERVICE) as PrintManager
            pm.print(n, object : PrintDocumentAdapter() {
                override fun onLayout(o: PrintAttributes?, nw: PrintAttributes?, c: CancellationSignal?, cb: LayoutResultCallback, b: Bundle?) {
                    if (c?.isCanceled == true) { cb.onLayoutCancelled(); return }
                    cb.onLayoutFinished(PrintDocumentInfo.Builder(n).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(), true)
                }
                override fun onWrite(p: Array<out PageRange>?, d: ParcelFileDescriptor, c: CancellationSignal?, cb: WriteResultCallback) {
                    try {
                        f.inputStream().use { i -> FileOutputStream(d.fileDescriptor).use { o -> i.copyTo(o) } }
                        cb.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) { cb.onWriteFailed(e.message) }
                }
            }, null)
        }
    }
}
