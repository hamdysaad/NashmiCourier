package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class PreForgetPassResponse(
    val response: Response? = Response()
) : AppBaseResponse() {

    data class Response(
        val isSMSSent: Boolean = false,
        val valid: Boolean = false
    )

}