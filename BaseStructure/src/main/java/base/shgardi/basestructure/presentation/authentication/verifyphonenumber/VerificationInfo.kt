package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

data class VerificationInfo(
    val phoneNumber: String,
    val userType: Int,
    val smsType: Int,
    var isUsingFirebase: Boolean = false,
    val verificationId: String = ""
)
