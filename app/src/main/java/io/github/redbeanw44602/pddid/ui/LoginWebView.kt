package io.github.redbeanw44602.pddid.ui

import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.annotation.SuppressLint
import android.util.Log

import androidx.activity.compose.*
import androidx.compose.runtime.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier

import io.github.redbeanw44602.pddid.constants.PINDUODUO_MOBILE_URL
import io.github.redbeanw44602.pddid.constants.TAG
import io.github.redbeanw44602.pddid.util.getAccessToken

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginWebView(
    onLogin: (accessToken: String) -> Unit,
    onBackPressed: () -> Unit
) {
    var webView: WebView? by remember { mutableStateOf(null) }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            onBackPressed()
        }
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url ?: return true
                        val path = url.path ?: return true
                        Log.v(TAG, "shouldOverrideUrlLoading -> $url")

                        // After successful login, redirect back to personal.html.
                        if (path == "/personal.html" || path == "/psnl_verification.html") {
                            getAccessToken()?.let { onLogin(it) }
                            return true
                        }

                        return path != "/login.html"
                    }
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                }

                // If user are not logged in, will be automatically redirected to login.html,
                // otherwise the PDDAccessToken may be refreshed.
                loadUrl("${PINDUODUO_MOBILE_URL}/personal.html")
                webView = this
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}