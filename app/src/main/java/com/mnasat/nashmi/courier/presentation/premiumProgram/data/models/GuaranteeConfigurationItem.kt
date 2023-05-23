package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.GuaranteeConfigurationType
import com.shgardi.basecore.data.utils.images.imageLogisticsUrl

data class GuaranteeConfigurationItem(
    @SerializedName("description")
    var description: Name?,
    @SerializedName("guaranteeConfigurationType")
    var guaranteeConfigurationType: Int?,
    @SerializedName("id")
    var id: Int?,
    @SerializedName("meetRequired")
    var meetRequired: Boolean?,
    @SerializedName("name")
    var name: Name?,
    @SerializedName("image")
    var image: Name?,
    @SerializedName("value")
    var value: String?
) {

    fun getIcon() = imageLogisticsUrl.plus(image?.getLocalizedName())

    fun getPlaceHolder(context: Context): Drawable? =
        when (guaranteeConfigurationType) {
            GuaranteeConfigurationType.CompletedOrder.type ->
                ContextCompat.getDrawable(
                    context,
                    GuaranteeConfigurationType.CompletedOrder.placeHolder
                )

            GuaranteeConfigurationType.ORDER.type ->
                ContextCompat.getDrawable(
                    context,
                    GuaranteeConfigurationType.ORDER.placeHolder
                )

            else ->
                ContextCompat.getDrawable(context, R.drawable.ic_star_premium)

        }

    fun getUiStr() = "- ".plus(name?.getLocalizedName())

    fun getDescUiStr() = "- ".plus(description?.getLocalizedName())

    //todo uncomment when deployment
    fun isMeetRequired(): Boolean? {
//        var isMeetRequired = true
//        guaranteeConfigurationItemList?.forEach {
//            if (it.meetRequired == false) {
//                isMeetRequired = false
//                return@forEach
//            }
//        }
        return meetRequired
    }
}