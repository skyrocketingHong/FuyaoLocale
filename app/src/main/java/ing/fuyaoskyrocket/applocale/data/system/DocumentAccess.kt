// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

// Source: https://github.com/wxxsfxyzm/IntentX/blob/5870f2f849c4b17518444518f9bc8a8f7e2972e7/app/src/main/java/io/github/wxxsfxyzm/intentx/framework/intent/DocumentAccess.kt
// Adaptations: application package, Hilt injection, configuration cache prefix and local size constant.
package ing.fuyaoskyrocket.applocale.data.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DocumentAccess @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun retain(uri: Uri): Pair<String, String?> = withContext(Dispatchers.IO) {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: uri.lastPathSegment.orEmpty()
        name to context.contentResolver.getType(uri)
    }

    // ASVS 5.2.1: bound input before allocating and parsing the complete document.
    suspend fun read(uri: Uri): String = withContext(Dispatchers.IO) {
        val stream = requireNotNull(context.contentResolver.openInputStream(uri)) { "Cannot open the selected document" }
        stream.use {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var count = it.read(buffer)
            while (count != -1) {
                require(output.size() + count <= MAX_BYTES) { "Import exceeds the 1 MiB limit" }
                output.write(buffer, 0, count)
                count = it.read(buffer)
            }
            output.toString(Charsets.UTF_8.name())
        }
    }

    suspend fun stageExport(content: String): String = withContext(Dispatchers.IO) {
        require(content.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Export exceeds the 1 MiB limit" }
        val now = System.currentTimeMillis()
        context.cacheDir.listFiles()?.filter { it.name.startsWith("locale-configuration-export-") && now - it.lastModified() > 86_400_000 }?.forEach(File::delete)
        val id = UUID.randomUUID().toString()
        exportFile(id).writeText(content)
        id
    }

    suspend fun completeExport(uri: Uri?, id: String) = withContext(Dispatchers.IO) {
        val file = exportFile(id)
        try {
            if (uri != null) {
                requireNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "Cannot write the selected document" }.use { output ->
                    file.inputStream().use { it.copyTo(output) }
                }
            }
        } finally {
            file.delete()
        }
    }

    private companion object {
        const val MAX_BYTES = 1024 * 1024
    }

    private fun exportFile(id: String): File {
        // ASVS 5.3.2: cache paths use a generated, validated UUID.
        require(UUID.fromString(id).toString() == id) { "Invalid export identifier" }
        return File(context.cacheDir, "locale-configuration-export-$id.json")
    }
}
