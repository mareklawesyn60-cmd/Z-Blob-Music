package com.maxrave.simpmusic.expect.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
actual fun filePickerResult(onResultUri: (String?) -> Unit): FilePickerLauncher {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            onResultUri(uri?.toString())
        }
    return object : FilePickerLauncher {
        override fun launch() {
            // Any type: a converted playlist .json arrives with whatever MIME its source assigned it.
            launcher.launch(arrayOf("*/*"))
        }
    }
}

@Composable
actual fun fileSaverResult(
    fileName: String,
    mimeType: String,
    onResultUri: (String?) -> Unit,
): FilePickerLauncher {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
            if (uri != null) {
                onResultUri(uri.toString())
            }
        }
    return object : FilePickerLauncher {
        override fun launch() {
            launcher.launch(fileName)
        }
    }
}

@Composable
actual fun localAudioPickerResult(onResult: (LocalAudioFile?) -> Unit): FilePickerLauncher {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) {
                onResult(null)
                return@rememberLauncherForActivityResult
            }
            // Remember access after restart; the file itself stays on the phone.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onResult(readLocalAudioFile(context, uri))
        }
    return object : FilePickerLauncher {
        override fun launch() {
            launcher.launch(arrayOf("audio/*"))
        }
    }
}

private fun readLocalAudioFile(
    context: android.content.Context,
    uri: Uri,
): LocalAudioFile {
    var displayName: String? = null
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) displayName = cursor.getString(0)
        }
    }
    val retriever = MediaMetadataRetriever()
    var title: String? = null
    var artist: String? = null
    var album: String? = null
    var durationSeconds = 0
    var artworkUri: String? = null
    runCatching {
        retriever.setDataSource(context, uri)
        title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
        artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
        album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
        durationSeconds =
            (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L)
                .div(1000).toInt()
        val picture = retriever.embeddedPicture
        if (picture != null && picture.isNotEmpty()) {
            val dir = File(context.filesDir, "local_covers").apply { mkdirs() }
            val file = File(dir, uri.toString().hashCode().toUInt().toString(16) + ".jpg")
            file.writeBytes(picture)
            artworkUri = Uri.fromFile(file).toString()
        }
    }
    runCatching { retriever.release() }
    val fallbackTitle =
        displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: "Mój utwór"
    return LocalAudioFile(
        uri = uri.toString(),
        title = title?.takeIf { it.isNotBlank() } ?: fallbackTitle,
        artist = artist?.takeIf { it.isNotBlank() },
        album = album?.takeIf { it.isNotBlank() },
        durationSeconds = durationSeconds,
        artworkUri = artworkUri,
    )
}
