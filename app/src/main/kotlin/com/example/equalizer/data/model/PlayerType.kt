package com.example.equalizer.data.model

import androidx.annotation.StringRes
import com.example.equalizer.R

enum class PlayerType(@StringRes val displayNameRes: Int) {
    LOCAL(R.string.human),
    AI(R.string.bot),
    REMOTE(R.string.remote_human)
}