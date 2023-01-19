package com.shgardi.intro.presentation

import android.os.Build
import android.text.Html
import com.shgardi.basecore.presentation.bases.BaseUiState

class IntroUiState(
    val list: List<IntroItemsUiState> = emptyList()
) : BaseUiState() {
    data class IntroItemsUiState(
        val audioSrc: String?,
        val description: String?,
        val imageSrc: String?,
        val isImage: Boolean,
        val isVideo: Boolean,
        val videoSrc: String?
    ) : java.io.Serializable {

        fun getTextHtml(stringValue: String): String {
            val html =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    Html.fromHtml(stringValue, Html.FROM_HTML_MODE_LEGACY).toString()
                } else {
                    Html.fromHtml(stringValue).toString()
                }
            return html
        }

        fun showFullText(): Boolean {
            return !isImage && !isVideo
        }

        fun showVideo(): Boolean {
            return isVideo
        }

        fun showImage(): Boolean {
            return isImage
        }
    }

}