
package com.jarvis.assistant

import android.content.Context
import android.net.Uri
import java.io.File

class WhisperModelImporter(context: Context) {

    private val appContext = context.applicationContext

    private val modelDirectory = File(
        appContext.filesDir,
        "models/whisper"
    )

    private val requiredFiles = setOf(
        "tiny-encoder.int8.onnx",
        "tiny-decoder.int8.onnx",
        "tiny-tokens.txt"
    )

    fun importModels(uris: List<Uri>): List<String> {
        modelDirectory.mkdirs()

        val imported = mutableListOf<String>()

        for (uri in uris) {
            val fileName = getFileName(uri) ?: continue

            if (fileName !in requiredFiles) continue

            val destination = File(modelDirectory, fileName)

            appContext.contentResolver.openInputStream(uri)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: continue

            imported.add(fileName)
        }

        return imported
    }

    private fun getFileName(uri: Uri): String? {
        val projection = arrayOf(
            android.provider.OpenableColumns.DISPLAY_NAME
        )

        appContext.contentResolver.query(
            uri,
            projection,
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                )

                if (index >= 0) {
                    return cursor.getString(index)
                }
            }
        }

        return null
    }
}
