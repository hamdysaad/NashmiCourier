package base.shgardi.basestructure.data.identity.models.responses

data class ChangePhoneNumberBody(
    var access_token: String? = "",
    var email: String? = "",
    var fullName: String? = "",
    var gender: String? = "",
    var hasPassword: Boolean? = false,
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
    var vehicleRegistrationImageURL: String? = ""
)

typealias ChangePhoneRes = ChangePhoneNumberBody