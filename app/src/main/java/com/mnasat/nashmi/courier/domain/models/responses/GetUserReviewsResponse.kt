package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

class GetUserReviewsResponse : AppBaseResponse() {

    var response: Response? = null

    data class Response(
        val pageIndex: Int?,
        val totalPages: Int?,
        val totalCount: Int?,
        val hasPreviousPage: Boolean?,
        val hasNextPage: Boolean?,
        val items: List<ReviewItemEntity>? = null
    )

    data class ReviewItemEntity(
        // is displayed
        val driverImage: String?,
        val driverName: String?,
        val ratingComment: String?,
        var orderTime: String?,
        val ratingValue: Float?,
        val  commentWithProperties: RatePropertyList?= null,
        // not displaying
        val userName: String?,
        val ratedUserName: String?,
        val orderNumber: String?,
        val ratingType: Int?,
        val ratedUserType: Int?,
        val userType: Int?,
        val id: String?
    ) {
        fun getDriverLogo() = imageIdentityURL.plus(driverImage)

        fun getTimeAndDateString(): String? {
            return orderTime?.let {
                DateUtils.convertServerDateWithFormat(
                    it,
                    DateUtils.simpleDateFormat(DateUtils.DATE_WITH_DASHES_AND_TIME_12_FORMAT)
                )
            }
        }

        fun getComment() :String =
            if (getAppLanguage() == "EN-US")
                commentWithProperties?.en?:" "
            else
                commentWithProperties?.ar?:" "
    }

    data class RatePropertyList(
        val ar: String?, val en: String?
    )


}
