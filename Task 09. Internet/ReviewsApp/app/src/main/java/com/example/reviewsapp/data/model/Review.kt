package com.example.reviewsapp.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Review(
    val id: Int,
    val author: String,
    val comment: String,
    val score: Int,
    val date: String
)