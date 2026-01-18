package com.kidspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import android.webkit.WebView
import android.webkit.WebViewClient

class SafeWebActivity : ComponentActivity() {
    private val allowedHosts = setOf(
        "www.kids-friendly.example",
        "www.wikipedia.org",
        "www.google.com"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                val u = url ?: return true
                val host = try { java.net.URI(u).host ?: "" } catch (_: Exception) { "" }
                return !allowedHosts.contains(host)
            }
        }
        webView.loadUrl("https://www.wikipedia.org")
    }
}
