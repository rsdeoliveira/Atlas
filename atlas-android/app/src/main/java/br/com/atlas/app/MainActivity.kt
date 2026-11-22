package br.com.atlas.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import br.com.atlas.app.ui.screens.HomeScreen
import br.com.atlas.app.ui.theme.AtlasTheme
import java.util.UUID

data class ImportRequest(val id: String, val uris: List<Uri>)

class MainActivity : ComponentActivity() {
    private var importRequest by mutableStateOf<ImportRequest?>(null)

    override fun onSaveInstanceState(outState: Bundle) {
        importRequest?.let {
            outState.putString(STATE_IMPORT_ID, it.id)
            outState.putString(STATE_IMPORT_URIS, it.uris.joinToString("\n") { uri -> uri.toString() })
        }
        super.onSaveInstanceState(outState)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val restoredUris = savedInstanceState?.getString(STATE_IMPORT_URIS)
            ?.split("\n")
            ?.map(Uri::parse)
        val restoredId = savedInstanceState?.getString(STATE_IMPORT_ID)
        importRequest = extractImportRequest(intent, restoredUris, restoredId)

        setContent {
            AtlasTheme {
                HomeScreen(importRequest = importRequest)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        importRequest = extractImportRequest(intent)
    }

    private fun extractImportRequest(
        intent: Intent?,
        restoredUris: List<Uri>? = null,
        restoredId: String? = null
    ): ImportRequest? {
        if (intent == null) return null

        val uris = when (intent.action) {
            Intent.ACTION_VIEW -> listOfNotNull(intent.data)
            Intent.ACTION_SEND -> {
                val stream = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                (listOfNotNull(stream) + (intent.clipData?.let { clip ->
                    (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri }
                } ?: emptyList())).distinct()
            }
            else -> emptyList()
        }.filter { uri ->
            val name = displayName(uri).lowercase()
            val hasSupportedExtension = name.endsWith(".kml") || name.endsWith(".kmz")
            val mimeType = contentResolver.getType(uri)
            hasSupportedExtension || mimeType in setOf(
                "application/vnd.google-earth.kml+xml",
                "application/vnd.google-earth.kmz",
                "application/octet-stream",
                "application/xml",
                "text/xml",
                "application/zip"
            )
        }

        if (uris.isEmpty()) return null
        val requestId = if (restoredUris == uris && restoredId != null) restoredId else UUID.randomUUID().toString()
        return ImportRequest(id = requestId, uris = uris)
    }

    private fun displayName(uri: Uri): String {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (column >= 0 && cursor.moveToFirst()) {
                    cursor.getString(column)?.let { return it }
                }
            }
        return uri.lastPathSegment.orEmpty()
    }

    private companion object {
        const val STATE_IMPORT_ID = "atlas.import.id"
        const val STATE_IMPORT_URIS = "atlas.import.uris"
    }
}
