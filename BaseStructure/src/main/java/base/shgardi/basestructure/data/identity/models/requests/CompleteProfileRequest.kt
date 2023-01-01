package base.shgardi.basestructure.data.identity.models.requests


data class CompleteProfileRequest(
    var fullName: String = "",
    var email: String = "",
    var gender: String? = "",
    var profileImage: String? = null
)