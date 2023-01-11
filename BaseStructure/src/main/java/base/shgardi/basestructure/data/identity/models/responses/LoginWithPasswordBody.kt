package base.shgardi.basestructure.data.identity.models.responses

import com.google.gson.annotations.SerializedName

data class LoginWithPasswordBody(
    var access_token: String? = "",
    var email: String? = "",
    var fullName: String? = "",
    var gender: String? = "",
    var hasPassword: Boolean? = false,
    var id: String? = "",
    var isActivated: Boolean? = false,
    var isComplete: Boolean? = false,
    var isNewDriver: Boolean? = false,
    var isSuspended: Boolean? = false,
    var language: String? = "",
    var licenseNumber: String? = "",
    var licenseNumberPicture: String? = "",
    var nationalId: String? = "",
    var nationalIdImageUrl: String? = "",
    var phoneNumber: String? = "",
    var photoWithIdImageURL: String? = "",
    var profilePictureUrl: String? = "",
    var refreshToken: String? = "",
    var userExtraProperty: UserExtraProperty? = UserExtraProperty(),
    var userId: String? = "",
    var userName: String? = "",
    var vehicleRegistrationImageURL: String? = "",
    val emailConfirmed: Boolean = false,
    @SerializedName("showConfimation")
    val showConfirmation: Boolean = false
)