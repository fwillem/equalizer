package com.example.equalizer.data

import com.example.equalizer.data.model.PlayerType
import kotlinx.serialization.Serializable

@Serializable
data class SavedPlayer(
    val name: String,
    val avatar: String,
    val playerType: PlayerType
) {
    companion object {
        // Removed conversion logic as logic classes were deleted.
    }
}
