package base.shgardi.basestructure.data.identity.models.requests

data class ChangePasswordRequest(

    var currentPassword: String? = null,
    var newPassword: String? = null,
    var confirmPassword: String? = null,
    var fcmToken: String? = null
)