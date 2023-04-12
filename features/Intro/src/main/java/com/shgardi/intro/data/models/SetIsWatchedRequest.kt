package com.shgardi.intro.data.models

data class SetIsWatchedRequest(
    val userId: String,
    val isWatchedIntro: Boolean
)