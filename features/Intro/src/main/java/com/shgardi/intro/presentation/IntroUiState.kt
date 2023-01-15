package com.shgardi.intro.presentation

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.shgardi.basecore.presentation.bases.BaseUiState
import kotlinx.parcelize.Parcelize

class IntroUiState(
    val list : List<IntroItemsUiState> = emptyList()
):BaseUiState() {
    data class IntroItemsUiState(
        val audioSrc: String?,
        val description: String?,
        val imageSrc: String?,
        val isImage: Boolean,
        val isVideo: Boolean,
        val videoSrc: String?
    ):java.io.Serializable
}