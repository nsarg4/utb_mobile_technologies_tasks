package com.example.photochooser

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

object PhotoFiles {
    fun createUri(context: Context): Uri {
        val directory = File(context.filesDir, "camera_images")
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Could not create the photo directory.")
        }

        val file = File.createTempFile("photo_", ".jpg", directory)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}