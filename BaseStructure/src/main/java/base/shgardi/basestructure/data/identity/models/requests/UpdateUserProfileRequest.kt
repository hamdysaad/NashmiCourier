package base.shgardi.basestructure.data.identity.models.requests

import com.google.gson.annotations.SerializedName

data class UpdateUserProfileRequest(
    @SerializedName("fullName")
    var fullName: String = "",
    @SerializedName("gender")
    var gender: String = "",
    @SerializedName("profilePicture")
    var profilePicture: String?,
    @SerializedName("email")
    var email: String?
)