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
    fun parseConfig(): Map<String, String> {
        // Simple JSON string parsing - returns raw string values
        return try {
            if (config.isBlank()) emptyMap()
            else {
                // Simple key-value parsing for basic JSON config
                config.removeSurrounding("{", "}")
                    .split(",")
                    .mapNotNull { pair ->
                        val parts = pair.split(":")
                        if (parts.size == 2) {
                            val key = parts[0].trim().removeSurrounding("\"")
                            val value = parts[1].trim().removeSurrounding("\"")
                            key to value
                        } else null
                    }
                    .toMap()
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
