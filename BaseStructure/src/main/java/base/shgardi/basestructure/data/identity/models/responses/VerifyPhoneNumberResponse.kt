package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class VerifyPhoneNumberResponse(
    val response: Response = Response()
) : AppBaseResponse() {

    data class Response(
        var isSMSSent: Boolean = false,
        var valid: Boolean = false
    )

}

