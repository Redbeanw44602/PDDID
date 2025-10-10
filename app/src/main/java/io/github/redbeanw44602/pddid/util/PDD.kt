package io.github.redbeanw44602.pddid.util

import android.util.Log

import io.github.redbeanw44602.pddid.constants.PINDUODUO_API_URL
import io.github.redbeanw44602.pddid.constants.PINDUODUO_MOBILE_URL
import io.github.redbeanw44602.pddid.constants.TAG
import io.github.redbeanw44602.pddid.data.IDCode

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

import org.json.JSONObject

// FIXME: PDDAccessToken seems to have a long validity period, perhaps the automatic refresh cookie
//        is unnecessary (to be confirmed).

fun getAccessToken(): String? {
    return getCookies(PINDUODUO_MOBILE_URL)["PDDAccessToken"]
}

suspend fun fetchIdentificationCode(): IDCode {
    return withContext(Dispatchers.IO) {
        val token = getAccessToken() ?: throw Exception("This method can't be called before login.")

        val request = Request.Builder()
            .url("$PINDUODUO_API_URL/api/express_trackbox/generate_identification_code")
            .addHeader("accesstoken", token)
            .post("".toRequestBody())
            .build()

        OkHttpClient().newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Request failed (${response.code})")
            }

            val responseBody = response.body.string()
            Log.v(TAG, "Response -> $responseBody")

            val json = JSONObject(responseBody)
            if (!json.getBoolean("success")) {
                throw Exception(json.getString("error_msg"))
            }

            val result = json.getJSONObject("result")
            IDCode.createWithMillis(
                result.getString("identification_code"),
                result.getLong("expire_mills")
            )
        }
    }
}