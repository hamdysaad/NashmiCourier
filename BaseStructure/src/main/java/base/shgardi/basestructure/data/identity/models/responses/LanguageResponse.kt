package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

class LanguageResponse : AppBaseResponse() {
    @SerializedName("response")
    var response: Response = Response()

    inner class Response {
        @SerializedName("access_token")
        var accessToken: String = ""

        @SerializedName("refreshToken")
        var refreshToken: String = ""
    }
}