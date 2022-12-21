package base.shgardi.basestructure.data.identity.models.responses


import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class LoginResponse : AppBaseResponse() {

    @SerializedName("response")
    val response: Response = Response()

    inner class Response {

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

        @SerializedName("emailConfirmed")
        val emailConfirmed: Boolean = false

        @SerializedName("showConfimation")
        val showConfirmation: Boolean = false

        val userId: String = ""

    }


}