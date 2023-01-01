package base.shgardi.basestructure.data.identity.models.responses

data class ResendSMSSuccessResponse(
    val isCodeSent: Boolean = true,
    val isAutoVerified: Boolean = false
)