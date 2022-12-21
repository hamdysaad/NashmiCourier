package base.shgardi.basestructure.data.identity.models.requests

data class VerifyAccountRequest(
    var phoneNumber: String,
    var userType: Int
)