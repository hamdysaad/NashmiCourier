package base.shgardi.basestructure.data.identity.models.requests

data class CreateUserPasswordRequest(
    var password: String? = "",
    var fcmToken: String? = "",
    var newPassword: String? = ""
)