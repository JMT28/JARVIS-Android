
package com.jarvis.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class RenderResponseProvider(
    private val baseUrl: String,
    private val apiToken: String
) : ResponseProvider {

    private val client = OkHttpClient()

    override suspend fun respond(message: String): String =
        withContext(Dispatchers.IO) {

            val json = JSONObject().apply {
                put("message", message)
            }

            val body = json.toString()
                .toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url("${baseUrl.trimEnd('/')}/chat")
                .addHeader("Authorization", "Bearer $apiToken")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    val error = JSONObject(responseBody)
                        .optString("error", "Erro na comunicação com o JARVIS.")

                    throw Exception(error)
                }

                JSONObject(responseBody).getString("response")
            }
        }
}
