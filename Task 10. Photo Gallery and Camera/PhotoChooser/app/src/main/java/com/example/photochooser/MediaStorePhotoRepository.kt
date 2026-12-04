package com.example.photochooser

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class MediaStorePhotoRepository(
    private val context: Context
) {
    suspend fun publish(sourceUri: Uri): Uri = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(sourceUri) ?: "image/jpeg"
        val displayName = "photochooser_${System.currentTimeMillis()}.${
            extensionFor(mimeType)
        }"

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/PhotoChooser"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val publishedUri = resolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: throw IOException("Could not create a MediaStore image entry.")

        try {
            val input = resolver.openInputStream(sourceUri)
                ?: throw IOException("Could not open the source image.")

            val output = resolver.openOutputStream(publishedUri)
                ?: throw IOException("Could not open the destination image.")

            input.use { source ->
                output.use { destination ->
                    source.copyTo(destination)
                }
            }

            resolver.update(
                publishedUri,
                ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                },
                null,
                null
            )

            publishedUri
        } catch (error: Exception) {
            resolver.delete(publishedUri, null, null)
            throw error
        }
    }

    private fun extensionFor(mimeType: String): String =
        when (mimeType.lowercase()) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic", "image/heif" -> "heic"
            "image/gif" -> "gif"
            else -> "jpg"
        }
}