package com.example.photochooser

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun PhotoScreen(
    state: PhotoChooserUiState,
    onTakePhoto: () -> Unit,
    onChooseImage: () -> Unit,
    onPublishImage: () -> Unit,
    onImageLoadError: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "PhotoChooser",
                style = MaterialTheme.typography.headlineMedium
            )

            Text("Choose an existing image or take a new photo.")

            Button(
                onClick = onTakePhoto,
                enabled = state.pendingCameraUri == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Take photo")
            }

            OutlinedButton(
                onClick = onChooseImage,
                enabled = state.pendingCameraUri == null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Choose image")
            }

            OutlinedButton(
                onClick = onPublishImage,
                enabled = state.imageUri != null && !state.isPublishing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (state.isPublishing) {
                        "Publishing..."
                    } else {
                        "Publish to gallery"
                    }
                )
            }

            state.message?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val imageUri = state.imageUri
            if (imageUri == null) {
                Text("No image selected.")
                Spacer(modifier = Modifier.height(160.dp))
            } else {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Selected photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    onError = { onImageLoadError() }
                )
            }
        }
    }
}