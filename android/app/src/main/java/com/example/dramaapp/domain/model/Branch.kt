package com.example.dramaapp.domain.model

data class Branch(
    val id: Long,
    val videoId: Long,
    val timestamp: Long,
    val title: String,
    val type: String,
    val options: List<BranchOption>
)
