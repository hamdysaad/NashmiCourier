package com.mnasat.nashmi.courier.presentation.models

import android.content.Context
import android.os.Parcelable
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.domain.models.responses.User
import com.mnasat.nashmi.courier.presentation.utiles.RateUtils
import com.mnasat.nashmi.courier.presentation.utiles.identityURL
import kotlinx.android.parcel.Parcelize


@Parcelize
class BuyerInfoModel(

    @SerializedName(alternate = arrayOf("Id , id"), value = "id")
    var id: String? = null,

    @SerializedName(alternate = arrayOf("FullName"), value = "fullName")
    var fullName: String? = null,

    @SerializedName(alternate = arrayOf("PhoneNumber"), value = "phoneNumber")
    var phoneNumber: String? = null,

    @SerializedName(alternate = arrayOf("PofilePictureUrl"), value = "profilePictureUrl")
    var profilePictureUrl: String? = null,

    @SerializedName(alternate = arrayOf("Rate"), value = "rate")
    var rate: Float? = null


) : Parcelable {
    fun getProfilePictureUrlPath() = imageIdentityURL.plus(profilePictureUrl)

    fun getRateTxt(context: Context) = rate?.let { RateUtils.getRateString(it, context) }

    companion object {
        fun copy(user: User): BuyerInfoModel {
            return BuyerInfoModel().apply {
                id = user.id
                fullName = user.fullName
                phoneNumber = user.phoneNumber
                profilePictureUrl = user.profilePictureUrl
                rate = user.rate.toFloat()
            }
        }
    }
}