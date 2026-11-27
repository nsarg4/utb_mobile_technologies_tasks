package com.example.reviewsapp.data.repository

import android.util.Log
import com.example.reviewsapp.data.model.Review
import com.example.reviewsapp.data.remote.RetrofitInstance
import retrofit2.HttpException
import java.io.IOException

class ReviewRepository {
    private val api = RetrofitInstance.api

    suspend fun getReviews(): List<Review> {
        try {
            val response = api.getReviews()
            return response
        } catch(e: HttpException) {
            return emptyList()
        } catch (e: IOException) {
            // Network errors: no Internet, timeout
            return emptyList()
        }
    }

    suspend fun getReviewById(id: Int): Review? {
        try {
            val response = api.getReviewById(id)
            return response
        } catch(e: HttpException) {
            return null
        } catch (e: IOException) {
            return null
        }
    }

    suspend fun addReview(review: Review): Review? {
        try {
            val response = api.addReview(review)
            return response
        } catch(e: HttpException) {
            return null
        } catch (e: IOException) {
            return null
        }
    }

    suspend fun updateReview(id: Int, review: Review): Boolean {
        try {
            api.updateReview(id, review)
            return true
        } catch(e: HttpException) {
            Log.e("ErrorReviewRepo",e.toString())
            return false
        } catch (e: IOException) {
            return false
        }
    }

    suspend fun deleteReview(id: Int): Boolean {
        try {
            api.deleteReview(id)
            return true
        } catch(e: HttpException) {
            return false
        } catch (e: IOException) {
            return false
        }
    }
}