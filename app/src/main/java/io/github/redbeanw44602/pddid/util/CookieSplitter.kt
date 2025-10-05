package io.github.redbeanw44602.pddid.util

import android.webkit.CookieManager

typealias CookieMap = Map<String, String>
fun String.parseCookies(): CookieMap {
    return split(";")
        .mapNotNull { cookie ->
            val parts = cookie.trim().split("=", limit = 2)
            if (parts.size == 2) {
                parts[0] to parts[1]
            } else {
                null
            }
        }
        .toMap()
}

fun getCookies(url: String): CookieMap {
    val cookies = CookieManager.getInstance().getCookie(url)
    if (cookies == null) {
        return emptyMap()
    }
    return cookies.parseCookies()
}

fun purgeCookies() {
    CookieManager.getInstance().removeAllCookies(null)
}
