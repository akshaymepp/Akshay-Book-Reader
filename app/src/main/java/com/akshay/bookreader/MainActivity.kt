package com.akshay.bookreader

import androidx.activity.ComponentActivity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.Gravity
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var status: TextView
    private val executor = Executors.newSingleThreadExecutor()
    private val openPdf = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) loadPdf(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFFF5F6FA.toInt()) }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 12, 16, 12); setBackgroundColor(0xFF17233D.toInt())
        }
        val title = TextView(this).apply { text = "Akshay-Book-Reader"; textSize = 18f; setTextColor(0xFFFFFFFF.toInt()); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val open = Button(this).apply { text = "Open PDF"; setOnClickListener { openPdf.launch(arrayOf("application/pdf")) } }
        header.addView(title); header.addView(open)
        status = TextView(this).apply { text = "Open a PDF to start reading"; textSize = 12f; setTextColor(0xFF526078.toInt()); setPadding(16, 8, 16, 8) }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            addJavascriptInterface(ReaderBridge(), "AndroidReader")
            setBackgroundColor(0xFFF5F6FA.toInt())
        }
        root.addView(header)
        root.addView(status)
        root.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        webView.loadUrl("file:///android_asset/reader.html")
    }

    private fun loadPdf(uri: Uri) {
        status.text = "Loading PDF…"
        executor.execute {
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Unable to read this PDF")
                if (bytes.size > 20 * 1024 * 1024) throw IllegalArgumentException("For this first version, choose a PDF smaller than 20 MB.")
                val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                runOnUiThread {
                    status.text = "PDF loaded • Select a word and tap Malayalam Meaning"
                    webView.evaluateJavascript("window.loadPdfFromBase64(${JSONObject.quote(encoded)});", null)
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Could not open PDF"; Toast.makeText(this, e.message ?: "PDF error", Toast.LENGTH_LONG).show() }
            }
        }
    }

    inner class ReaderBridge {
        @JavascriptInterface fun onTextSelected(text: String) {
            val clean = text.trim().take(450)
            if (clean.isEmpty()) return
            translate(clean)
        }
        @JavascriptInterface fun onReaderMessage(message: String) {
            runOnUiThread { status.text = message }
        }
    }

    private fun translate(text: String) {
        runOnUiThread { webView.evaluateJavascript("window.showTranslationLoading();", null) }
        executor.execute {
            try {
                val q = URLEncoder.encode(text, "UTF-8")
                val url = URL("https://api.mymemory.translated.net/get?q=$q&langpair=en%7Cml")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"; connectTimeout = 12000; readTimeout = 15000
                    setRequestProperty("Accept", "application/json")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val translated = JSONObject(body).optJSONObject("responseData")?.optString("translatedText", "") ?: ""
                val safe = if (translated.isBlank()) "No translation was returned. Try selecting a shorter phrase." else translated
                runOnUiThread { webView.evaluateJavascript("window.showTranslation(${JSONObject.quote(text)}, ${JSONObject.quote(safe)});", null) }
            } catch (e: Exception) {
                runOnUiThread { webView.evaluateJavascript("window.showTranslation(${JSONObject.quote(text)}, ${JSONObject.quote("Translation failed. Check your internet connection and try again.")});", null) }
            }
        }
    }

    override fun onDestroy() {
        webView.removeJavascriptInterface("AndroidReader")
        webView.destroy()
        executor.shutdown()
        super.onDestroy()
    }
}
