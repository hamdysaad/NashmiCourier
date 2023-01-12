package com.shgardi.intro.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class Response(
    val message: String,
    val response: List<IntroResponse>,
    val status: String
)

@Parcelize
data class IntroResponse(
    val audioSrc: String,
    val description: String,
    val imageSrc: String,
    val isImage: Boolean,
    val isVideo: Boolean,
    val videoSrc: String
):Parcelable