package com.example.dramaapp.domain.model

data class Highlight(
    val id: Long,
    val videoId: Long,
    val timestamp: Long,
    val duration: Long,
    val type: String,
    val title: String,
    val description: String,
    val interactionType: String,
    val config: String
) {
    fun parseConfig(): Map<String, Any> {
        // Helper method to parse config JSON string into a map
        return try {
            kotlinx.serialization.json.Json.decodeFromString<Map<String, Any>>(config)
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
