package com.example.equalizer.game

sealed class BannerMsg {
    data class Play(val name: String) : BannerMsg()
}