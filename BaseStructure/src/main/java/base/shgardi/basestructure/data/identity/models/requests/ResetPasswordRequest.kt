package base.shgardi.basestructure.data.identity.models.requests

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequest(
    var newPassword: String? = "",
    var fcmToken: String? = "",
)