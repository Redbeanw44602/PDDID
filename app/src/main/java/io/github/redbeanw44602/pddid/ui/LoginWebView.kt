package io.github.redbeanw44602.pddid.ui

import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

import io.github.redbeanw44602.pddid.constants.PINDUODUO_MOBILE_URL
import io.github.redbeanw44602.pddid.constants.TAG
import io.github.redbeanw44602.pddid.util.getAccessToken

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginWebView(
    modifier: Modifier = Modifier,
    onLogin: (accessToken: String) -> Unit = {}
) {
    var isLoading by remember { mutableStateOf(true) }
    var webView: WebView? by remember { mutableStateOf(null) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // FIXME: WebView state cannot be remembered across recomposes.
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = LoginWebViewClient(onLogin) { changedState ->
                        isLoading = changedState
                    }

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                    }

                    setBackgroundColor(Color.TRANSPARENT)

                    // If user are not logged in, will be automatically redirected to login.html,
                    // otherwise the PDDAccessToken may be refreshed.
                    loadUrl("${PINDUODUO_MOBILE_URL}/personal.html")

                    webView = this
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (isLoading) 0f else 1f)
        )

        if (isLoading) {
            CircularProgressIndicator()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                stopLoading()
                destroy()
            }
        }
    }
}

class LoginWebViewClient(
    private val onLogin: (accessToken: String) -> Unit,
    private val onStateChanged: (isLoading: Boolean) -> Unit
): WebViewClient() {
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

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        onStateChanged(true)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        onStateChanged(false)

        Log.v(TAG, "onPageFinished -> $url")

        view?.evaluateJavascript(injectJs(), null)
    }

    private fun injectJs(): String = """
        document.querySelector(".open-pdd-app")?.remove()
        document.querySelector(".phone-login")?.click()
        document.querySelector(".submit-button-login")?.remove()
        document.head.innerHTML += `
            <style>
                body { background: transparent; }
                #login { background: transparent; }
            </style>
        `
    """.trimIndent()
}
