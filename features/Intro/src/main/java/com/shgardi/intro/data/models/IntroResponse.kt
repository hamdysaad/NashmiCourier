package com.shgardi.intro.data.models

import com.shgardi.network.AppBaseResponse

class IntroResponse : AppBaseResponse() {
    val response: List<IntroListResponse> = emptyList()

    data class IntroListResponse(
        val audioSrc: String,
        val description: String,
        val imageSrc: String,
        val isImage: Boolean,
        val isVideo: Boolean,
        val videoSrc: String
    )
}

