package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class ResetPasswordResponse(
    var response: Response? = null
) :AppBaseResponse(){

    inner class Response {
        var accessToken: String = ""
        var refreshToken: String = ""
    }
}