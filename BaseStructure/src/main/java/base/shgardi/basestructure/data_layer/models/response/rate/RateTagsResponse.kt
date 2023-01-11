package base.shgardi.basestructure.data_layer.models.response.rate

import android.os.Parcelable
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import kotlinx.android.parcel.Parcelize

class RateTagsResponse : AppBaseResponse() {

    var response: List<RateTag>? = null


    @Parcelize
    data class RateTag(
        val id: String,
        val rateValue: Int,
        val ratingType: Int,
        val text: Text
    ) : Parcelable

    @Parcelize
    data class Text(
        val ar: String,
        val en: String
    ) : Parcelable


}