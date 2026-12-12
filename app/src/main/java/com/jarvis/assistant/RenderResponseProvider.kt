
package com.jarvis.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class RenderResponseProvider(
    private val baseUrl: String,
    private val apiToken: String,
    private val onProviderDetected: ((String) -> Unit)? = null
) : ResponseProvider {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(100, TimeUnit.SECONDS)
        .build()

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
                    val error = try {
                        JSONObject(responseBody)
                            .optString(
                                "error",
                                "Erro na comunicação com o JARVIS."
                            )
                    } catch (e: Exception) {
                        "Servidor retornou um erro HTTP ${response.code}."
                    }

                    throw Exception(error)
                }

                try {
                    val result = JSONObject(responseBody)

                    val provider = result.optString("provider")

                    if (provider == "groq" || provider == "openrouter") {
                        onProviderDetected?.invoke(provider)
                    }

                    result.getString("response")

                } catch (e: Exception) {
                    if (e is org.json.JSONException) {
                        throw Exception(
                            "O servidor respondeu, mas não retornou uma resposta válida."
                        )
                    }
                    throw e
                }
            }
        }
}
