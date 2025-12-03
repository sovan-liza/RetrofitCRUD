package com.example.retrofitcrud

import com.google.gson.annotations.SerializedName

data class Post(
    @SerializedName("id") val id: Long?,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
    @SerializedName("created_at") val createdAt: String? = null
)

