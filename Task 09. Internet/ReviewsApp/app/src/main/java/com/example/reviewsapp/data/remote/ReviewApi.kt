package com.example.reviewsapp.data.remote

import com.example.reviewsapp.data.model.Review
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReviewApi {

    @GET("api/review")
    suspend fun getReviews(): List<Review>

    @GET("api/review/{id}")
    suspend fun getReviewById(@Path("id") id: Int): Review?

    @POST("api/review")
    suspend fun addReview(@Body review: Review): Review?

    @PUT("api/review/{id}")
    suspend fun updateReview(@Path("id") id: Int, @Body review: Review): Unit

    @DELETE("api/review/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Unit
}