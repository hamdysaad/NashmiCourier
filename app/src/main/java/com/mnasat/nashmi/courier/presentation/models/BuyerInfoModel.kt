package com.mnasat.nashmi.courier.presentation.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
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
) : Parcelable
