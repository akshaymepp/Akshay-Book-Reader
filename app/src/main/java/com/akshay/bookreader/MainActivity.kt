package com.akshay.bookreader

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private var pdfUri by mutableStateOf<Uri?>(null)
    private var selectedText by mutableStateOf("")
    private var meaning by mutableStateOf("")
    private var loading by mutableStateOf(false)
    private var error by mutableStateOf("")

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            pdfUri = uri
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val scope = rememberCoroutineScope()
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Akshay Book Reader", style = MaterialTheme.typography.titleLarge)
                        Button(onClick = { picker.launch(arrayOf("application/pdf")) }) { Text("Open PDF") }
                    }
                    Text("Select text in the PDF to get its Malayalam meaning.",
                        Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.bodySmall)
                    PdfReader(pdfUri, Modifier.weight(1f)) { text ->
                        selectedText = text
                        meaning = ""
                        error = ""
                        loading = true
                        scope.launch {
                            try { meaning = translate(text) }
                            catch (e: Exception) { error = e.message ?: "Translation failed" }
                            finally { loading = false }
                        }
                    }
                }
                if (selectedText.isNotBlank()) {
                    AlertDialog(
                        onDismissRequest = { selectedText = "" },
                        title = { Text("Malayalam meaning") },
                        text = {
                            Column {
                                Text(selectedText, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                when {
                                    loading -> CircularProgressIndicator()
                                    error.isNotBlank() -> Text(error)
                                    else -> Text(meaning.ifBlank { "No translation found." })
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { selectedText = "" }) { Text("Close") } }
                    )
                }
            }
        }
    }

    private suspend fun translate(text: String): String = withContext(Dispatchers.IO) {
        val q = URLEncoder.encode(text, "UTF-8")
        val connection = (URL("https://api.mymemory.translated.net/get?q=$q&langpair=en|ml")
            .openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 15000
            requestMethod = "GET"
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body).optJSONObject("responseData")?.optString("translatedText")
                ?.takeIf { it.isNotBlank() } ?: "Translation unavailable."
        } finally { connection.disconnect() }
    }
}

@Composable
private fun PdfReader(uri: Uri?, modifier: Modifier = Modifier, onSelected: (String) -> Unit) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(object {
                    @JavascriptInterface fun selected(text: String) {
                        val safe = text.trim().take(80)
                        if (safe.isNotBlank()) onSelected(safe)
                    }
                }, "ReaderBridge")
                loadUrl("file:///android_asset/reader.html")
            }
        },
        update = { web ->
            uri?.let {
                val encoded = android.util.Base64.encodeToString(it.toString().toByteArray(), android.util.Base64.NO_WRAP)
                web.evaluateJavascript("window.loadPdfUri && window.loadPdfUri(atob('$encoded'))", null)
            }
        }
    )
}
