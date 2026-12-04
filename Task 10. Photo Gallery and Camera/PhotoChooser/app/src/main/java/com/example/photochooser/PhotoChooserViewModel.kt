package com.example.photochooser

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.IOException

data class PhotoChooserUiState(
    val imageUri: String? = null,
    val pendingCameraUri: String? = null,
    val isPublishing: Boolean = false,
    val publishedUri: String? = null,
    val message: String? = null
)

class PhotoChooserViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repository = MediaStorePhotoRepository(application.applicationContext)

    fun publishCurrentImage() {
        val source = uiState.imageUri ?: run {
            showMessage("Select or capture an image before publishing.")
            return
        }

        uiState = uiState.copy(
            isPublishing = true,
            publishedUri = null,
            message = null
        )

        viewModelScope.launch {
            try {
                val publishedUri = repository.publish(Uri.parse(source))
                uiState = uiState.copy(
                    isPublishing = false,
                    publishedUri = publishedUri.toString(),
                    message = "Image published to Pictures/PhotoChooser."
                )
            } catch (error: SecurityException) {
                Log.e("PhotoChooser", "Media access was revoked.", error)
                uiState = uiState.copy(
                    isPublishing = false,
                    message = "The source image is no longer accessible."
                )
            } catch (error: IOException) {
                Log.e("PhotoChooser", "Could not publish image.", error)
                uiState = uiState.copy(
                    isPublishing = false,
                    message = "The image could not be published."
                )
            }
        }
    }

    var uiState by mutableStateOf(
        PhotoChooserUiState(
            imageUri = savedStateHandle[IMAGE_URI],
            pendingCameraUri = savedStateHandle[PENDING_CAMERA_URI]
        )
    )
        private set

    fun beginCapture(uri: String) {
        savedStateHandle[PENDING_CAMERA_URI] = uri
        uiState = uiState.copy(
            pendingCameraUri = uri,
            message = null
        )
    }

    fun finishCapture(success: Boolean) {
        val pendingUri = uiState.pendingCameraUri
        savedStateHandle.set<String?>(PENDING_CAMERA_URI, null)
        uiState = uiState.copy(pendingCameraUri = null)

        if (!success) {
            showMessage("Photo capture was canceled or not completed.")
        } else if (pendingUri == null) {
            showMessage("The photo destination was lost. Try again.")
        } else {
            selectImage(pendingUri)
        }
    }

    fun selectImage(uri: String) {
        savedStateHandle[IMAGE_URI] = uri
        uiState = uiState.copy(
            imageUri = uri,
            message = null
        )
    }

    fun captureFailed(message: String) {
        savedStateHandle.set<String?>(PENDING_CAMERA_URI, null)
        uiState = uiState.copy(
            pendingCameraUri = null,
            message = message
        )
    }

    fun showMessage(message: String) {
        uiState = uiState.copy(message = message)
    }

    companion object {
        private const val IMAGE_URI = "image_uri"
        private const val PENDING_CAMERA_URI = "pending_camera_uri"
    }
}