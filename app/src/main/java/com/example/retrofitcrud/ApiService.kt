package com.example.retrofitcrud

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ---- READ ----
    @GET("posts")
    suspend fun getPosts(
        @Query("select") select: String = "*"
    ): Response<List<Post>>

    // ---- CREATE ----
    @POST("posts")
    suspend fun createPost(
        @Body post: CreatePostRequest
    ): Response<List<Post>>

    // ---- UPDATE ----
    @PATCH("posts")
    suspend fun updatePost(
        @Query("id", encoded = true) id: String,
        @Body updates: UpdatePostRequest
    ): Response<List<Post>>
    // ---- DELETE ----
    @DELETE("posts")
    suspend fun deletePost(
        @Query("id", encoded = true) id: String
    ): Response<Unit>
}
