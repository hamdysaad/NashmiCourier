package base.shgardi.basestructure.data.identity.models.requests

data class ChangePhoneNumberRequest(
    var newPhoneNumber: String,
    var userType: Int,
    var fcmToken: String = ""
)