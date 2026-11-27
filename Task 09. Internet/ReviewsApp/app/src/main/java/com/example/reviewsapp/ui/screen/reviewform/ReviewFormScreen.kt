package com.example.reviewsapp.ui.screen.reviewform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.ui.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewFormScreen(
    reviewId: Int = -1,
    onBackClick: () -> Unit,
    viewModel: ReviewViewModel
) {
    val selectedReview by viewModel.selectedReview.collectAsState()

    var author by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(reviewId) {
        if (reviewId != -1) {
            viewModel.getReviewById(reviewId)
        }
    }

    LaunchedEffect(selectedReview) {
        selectedReview?.let {
            author = it.author
            comment = it.comment
            score = it.score.toString()
        }
    }

    if (showDeleteDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete review?") },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        if (reviewId != -1) {
                            viewModel.deleteReview(reviewId)
                        }
                        showDeleteDialog = false
                        onBackClick()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (reviewId == -1) "Add review" else "Edit review") },
                navigationIcon = {
                    Button(onClick = onBackClick) {
                        Text("Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Comment") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = score,
                onValueChange = { score = it },
                label = { Text("Score") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    val newReview = Review(
                        id = if (reviewId == -1) 0 else reviewId,
                        author = author.ifBlank { "Anonymous" },
                        comment = comment.ifBlank { "No comment" },
                        score = score.toIntOrNull() ?: 0,
                        date = java.time.LocalDateTime.now().toString()
                    )

                    if (reviewId == -1) {
                        viewModel.addReview(newReview)
                    } else {
                        viewModel.updateReview(newReview)
                    }

                    onBackClick()
                }) {
                    Text(if (reviewId == -1) "Save review" else "Update review")
                }

                Button(onClick = {
                    if (reviewId != -1) {
                        showDeleteDialog = true
                    }
                }) {
                    Text("Delete")
                }
            }
        }
    }
}