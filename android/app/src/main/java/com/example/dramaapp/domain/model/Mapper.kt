package com.example.dramaapp.domain.model

import com.example.dramaapp.data.remote.dto.*

// Mapper extensions to convert DTOs to Domain Models

fun VideoDto.toVideo(): Video {
    return Video(
        id = id,
        seriesId = seriesId,
        episode = episode,
        title = title,
        videoUrl = videoUrl,
        duration = duration,
        status = status,
        createdAt = createdAt
    )
}

fun HighlightDto.toHighlight(): Highlight {
    return Highlight(
        id = id,
        videoId = videoId,
        timestamp = timestamp,
        duration = duration,
        type = type,
        title = title,
        description = description,
        interactionType = interactionType,
        config = config
    )
}

fun BranchDto.toBranch(): Branch {
    return Branch(
        id = id,
        videoId = videoId,
        timestamp = timestamp,
        title = title,
        type = type,
        options = options.map { it.toBranchOption() }
    )
}

fun BranchOptionDto.toBranchOption(): BranchOption {
    return BranchOption(
        id = id,
        optionText = optionText,
        contentUrl = contentUrl,
        sortOrder = sortOrder
    )
}

fun InteractionDto.toInteraction(): Interaction {
    return Interaction(
        id = id,
        highlightId = highlightId,
        userId = userId,
        interactionType = interactionType,
        content = content,
        createdAt = createdAt
    )
}

// Extension functions to convert lists
fun List<VideoDto>.toVideoList(): List<Video> = map { it.toVideo() }
fun List<HighlightDto>.toHighlightList(): List<Highlight> = map { it.toHighlight() }
fun List<BranchDto>.toBranchList(): List<Branch> = map { it.toBranch() }
