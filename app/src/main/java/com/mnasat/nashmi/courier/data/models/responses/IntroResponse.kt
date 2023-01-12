package com.mnasat.nashmi.courier.data.models.responses

data class IntroResponse(
    val message: String,
    val response: List<IntroResponseList>,
    val status: String
)


data class IntroResponseList(
    val audioSrc: String,
    val description: String,
    val imageSrc: Any,
    val isImage: Boolean,
    val isVideo: Boolean,
    val videoSrc: String
)