package base.shgardi.basestructure.data.identity.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class VerifyAccountResponse(
    val response: VerifyAccountResponseBody? = null
) : AppBaseResponse()

data class VerifyAccountResponseBody(
    val hasPassword: Boolean = false,
    val phoneNumberExist: Boolean = false,
    val isSuspended: Boolean = false,
    val isSMSSent: Boolean = false,
    val suspend: SuspendResponseBody? = null
)

data class SuspendResponseBody(
    val reason: String? = "",
    val suspendedTill: Long? = 0,
    val isTempSuspenden: Boolean? = false
)