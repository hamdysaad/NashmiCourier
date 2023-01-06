package base.shgardi.basestructure.data_layer.models.response.rate

import base.shgardi.basestructure.app_base.LocalizationUtils
import base.shgardi.basestructure.app_base.data.AppBaseResponse

class UserReviewsResponse : AppBaseResponse() {
    var response: Response? = null

    data class Response(
        val pageIndex: Int?,
        val totalPages: Int?,
        val totalCount: Int?,
        val hasPreviousPage: Boolean?,
        val hasNextPage: Boolean = false,
        val items: List<ReviewItemEntity>? = null
    )
}


data class ReviewItemEntity(
    val raterName: String,
    val raterProfilePicImageUrl: String? = null,
    val raterUserId: String,
    val orderId: String,
    val ratedValue: Float,
    val comments: String? = null,
    val createDate: String = "",
    val tags: List<Property> = emptyList(),
    val commentWithProperties: Property? = Property()
) {

}

data class Property(
    val ar: String = "",
    val en: String = ""
) {
    val tag: String
        get() = if (LocalizationUtils.getAppLanguage() == LocalizationUtils.ENGLISH_LANG_CODE) en else ar
}


