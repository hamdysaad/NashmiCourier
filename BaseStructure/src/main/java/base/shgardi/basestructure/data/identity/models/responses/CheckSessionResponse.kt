package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class CheckSessionResponse : AppBaseResponse() {

    val response: Response = Response()

    data class Response(
        val accessTokenIsValid: Boolean = false,
        val refreshTokenIsValid: Boolean = false
    )

}