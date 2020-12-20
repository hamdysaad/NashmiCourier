package com.mnasat.nashmi.courier.revamp.order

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

/*
*
* "id": "8691a521-9102-4ced-b1f9-28150a8d3f0f",
        "fullName": "Hamza",
        "phoneNumber": "+201012341234",
        "profilePictureUrl": "UsersProfileImages/5506c860-32ad-4f11-982c-512d9269e244.jpg",
        "rate": 0.0
*
* */