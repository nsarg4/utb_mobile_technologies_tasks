package com.example.photochooser

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.IOException

@Composable
fun PhotoRoute(
    viewModel: PhotoChooserViewModel = viewModel()
) {
    val context = LocalContext.current

    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        viewModel.finishCapture(success)
    }

    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            viewModel.showMessage("Image selection canceled.")
        } else {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                viewModel.selectImage(uri.toString())
            } catch (error: SecurityException) {
                Log.e("PhotoChooser", "Could not retain URI access.", error)
                viewModel.showMessage(
                    "Access to this image could not be retained."
                )
            }
        }
    }

    fun launchCamera() {
        try {
            val uri = PhotoFiles.createUri(context)
            viewModel.beginCapture(uri.toString())
            takePicture.launch(uri)
        } catch (error: ActivityNotFoundException) {
            Log.e("PhotoChooser", "No camera app is available.", error)
            viewModel.captureFailed(
                "No camera app is available. Choose an image instead."
            )
        } catch (error: SecurityException) {
            Log.e("PhotoChooser", "Camera rejected the URI.", error)
            viewModel.captureFailed(
                "The camera could not access the photo destination."
            )
        } catch (error: IOException) {
            Log.e("PhotoChooser", "Could not create the photo file.", error)
            viewModel.captureFailed(
                "Could not create a photo file."
            )
        } catch (error: IllegalArgumentException) {
            Log.e("PhotoChooser", "Invalid FileProvider setup.", error)
            viewModel.captureFailed(
                "The photo provider is not configured correctly."
            )
        }
    }

    PhotoScreen(
        state = viewModel.uiState,
        onTakePhoto = { launchCamera() },
        onChooseImage = {
            try {
                pickImage.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            } catch (error: ActivityNotFoundException) {
                Log.e("PhotoChooser", "No image picker is available.", error)
                viewModel.showMessage(
                    "No image picker is available on this device."
                )
            }
        },
        onPublishImage = viewModel::publishCurrentImage,
        onImageLoadError = {
            viewModel.showMessage(
                "This image cannot be opened. It may have been removed or access revoked."
            )
        }
    )
}