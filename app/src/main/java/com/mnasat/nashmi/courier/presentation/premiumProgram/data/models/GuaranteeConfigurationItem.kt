package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.GuaranteeConfigurationType
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.Name
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

data class GuaranteeConfigurationItem(
    @SerializedName("description")
    var description: Description?,
    @SerializedName("guaranteeConfigurationType")
    var guaranteeConfigurationType: Int?,
    @SerializedName("iconUrl")
    var iconUrl: String?,
    @SerializedName("id")
    var id: Int?,
    @SerializedName("meetRequired")
    var meetRequired: Boolean?,
    @SerializedName("name")
    var name: Name?,
    @SerializedName("value")
    var value: String?
) {

    fun getIcon() = imageIdentityURL.plus(iconUrl)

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

}