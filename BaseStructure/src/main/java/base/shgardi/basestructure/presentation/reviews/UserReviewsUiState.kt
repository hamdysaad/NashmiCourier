package base.shgardi.basestructure.presentation.reviews

import android.view.View
import androidx.paging.PagingData

data class UserReviewsUiState(
    val userInfo: UserUiState = UserUiState(),
    val reviews: PagingData<ReviewUiState> = PagingData.empty()
) {

    data class UserUiState(
        val name: String = "",
        val phoneNumber: String = "",
        val image: String? = null,
        val rate: Float = 5F
    )

    data class ReviewUiState(
        val orderId: String,
        val reviewerName: String = "",
        val reviewerImage: String? = null,
        val comment: String = "",
        val rate: Float = 0F,
        val dateTime: String = "",
        val tagsList: List<String> = emptyList()
    ) {
        val properComment = comment.trim().replace(Regex("\\n{2,}"),"\n")
        val commentVisibility = if (properComment.isNotEmpty()) View.VISIBLE else if (tagsList.isEmpty()) View.INVISIBLE else View.GONE
        val tagsVisibility = if (tagsList.isNotEmpty()) View.VISIBLE else View.GONE
    }
}
