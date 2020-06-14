package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

import com.google.gson.annotations.SerializedName

class ProfileResponse() {
    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: ProfileInfo = ProfileInfo()

    inner class ProfileInfo() {
        @SerializedName("fullName")
        var fullName: String = ""

        @SerializedName("email")
        var email: String = ""

        @SerializedName("gender")
        var gender: String = ""

        @SerializedName("profilePictureUrl")
        var profilePictureUrl: String = ""

        @SerializedName("profilePicture")
        var profilePicture: String = ""

        @SerializedName("phoneNumber")
        var phoneNumber: String = ""

        @SerializedName("nationalIdImageUrl")
        var nationalIdImageUrl: String = ""

        @SerializedName("licenseNumberPicture")
        var licenseNumberPicture: String = ""

        @SerializedName("nationalIdPicture")
        var nationalIdPicture: String = ""

        @SerializedName("nationalId")
        var nationalId: String = ""


    }


}