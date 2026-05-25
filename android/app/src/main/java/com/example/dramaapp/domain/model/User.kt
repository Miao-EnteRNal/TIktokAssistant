package com.example.dramaapp.domain.model

data class User(
    val id: Long,
    val username: String,
    val avatar: String? = null
)
