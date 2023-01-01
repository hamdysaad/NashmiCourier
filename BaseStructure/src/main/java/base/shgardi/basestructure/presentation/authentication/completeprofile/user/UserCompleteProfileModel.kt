package base.shgardi.basestructure.presentation.authentication.completeprofile.user

data class UserCompleteProfileModel(
    var fullName: String = "",
    var email: String = "",
    var gender: String? = "",
    var profileImage: String? = null
)
