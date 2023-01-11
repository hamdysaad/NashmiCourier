package base.shgardi.basestructure.data.service.response.identity

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class LoginDTO : AppBaseResponse() {
    @SerializedName("response")
    val response: LoginResponseApiModel? = null

}

class LoginResponseApiModel {
    @SerializedName("access_token")
    val accessToken: String = ""

    @SerializedName("refreshToken")
    val refreshToken: String = ""

    @SerializedName("isComplete")
    val isComplete: Boolean = true

    @SerializedName("isActivated")
    val isActivated: Boolean = true

    @SerializedName("isSuspended")
    val isSuspended: Boolean = false

    @SerializedName("hasPassword")
    val hasPassword: Boolean = false
}
