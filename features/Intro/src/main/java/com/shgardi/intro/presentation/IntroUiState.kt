package com.shgardi.intro.presentation

import android.os.Build
import android.text.Html
import android.text.Spanned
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

        fun getTextHtml(stringValue: String): Spanned? {
            val html =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    Html.fromHtml(stringValue, Html.FROM_HTML_MODE_COMPACT)
                } else {
                    Html.fromHtml(stringValue)
                }
            return html
        }

        fun showVideo(): Boolean {
            return isVideo
        }

        fun showImage(): Boolean {
            return isImage
        }
    }

}