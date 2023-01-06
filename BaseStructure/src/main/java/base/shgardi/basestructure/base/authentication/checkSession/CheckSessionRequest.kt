package base.shgardi.basestructure.base.authentication.checkSession

import com.google.gson.annotations.SerializedName

class CheckSessionRequest {
    @SerializedName("refreshToken")
    var refreshToken: String = ""
}