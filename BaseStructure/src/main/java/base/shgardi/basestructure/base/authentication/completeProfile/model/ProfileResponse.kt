package base.shgardi.basestructure.base.authentication.completeProfile.model

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class ProfileResponse  : AppBaseResponse(){

    @SerializedName("response")
    val response: ProfileInfo = ProfileInfo()

    inner class ProfileInfo {

        val isComplete: Boolean?
            get() = !(fullName.isNullOrEmpty())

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

        @SerializedName("nationalIdImageUrl")
        var nationalIdImageUrl: String = ""

        @SerializedName("licenseNumber")
        var licenseNumber: String = ""

        @SerializedName("licenseNumberPicture")
        var licenseNumberPicture: String = ""

        @SerializedName("photoWithIdImageURL")
        var photoWithIdImageURL: String = ""

        @SerializedName("nationalId")
        var nationalId: String = ""
//        @SerializedName("profilePicture")
//        var profilePicture: String = ""


    }
//    {
//        "id": "string",
//        "profilePictureUrl": "string",
//        "fullName": "string",
//        "gender": "string",
//        "email": "string",
//        "phoneNumber": "string",
//        "language": "string",
//        "nationalIdImageUrl": "string",
//        "nationalId": "string",
//        "licenseNumber": "string",
//        "licenseNumberPicture": "string",
//        "photoWithIdImageURL": "string"
//    }

}