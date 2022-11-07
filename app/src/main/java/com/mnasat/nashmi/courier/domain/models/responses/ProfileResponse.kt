package com.mnasat.nashmi.courier.domain.models.responses

import androidx.annotation.Keep
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName
@Keep
class ProfileResponse {

        @SerializedName("fullName")
        var fullName: String = ""

        @SerializedName("phoneNumber")
        var phoneNumber: String = ""

        @SerializedName("email")
        var email: String = ""

        @SerializedName("gender")
        var gender: String = ""

        @SerializedName("profilePictureUrl")
        var profilePictureUrl: String = ""

        @SerializedName("profilePicture")
        var profilePicture: String = ""

        @SerializedName("id")
        var id: String = ""

        @SerializedName("nationalId")
        var nationalId: String = ""

        @SerializedName("nationalIdImageUrl")
        var nationalIdImageUrl: String = ""

        @SerializedName("licenseNumber")
        var licenseNumber: String = ""

        @SerializedName("licenseNumberPicture")
        var licenseNumberPicture: String = ""

        @SerializedName("photoWithIdImageURL")
        var photoWithIdImageURL: String = ""

        @SerializedName("vehicleRegistrationImageURL")
        var vehicleRegistrationImageURL: String? = ""

        @SerializedName("isDedicatedCourier")
        var isDedicatedCourier: Boolean? = false


}