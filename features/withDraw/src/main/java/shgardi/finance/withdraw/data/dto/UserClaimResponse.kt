package shgardi.finance.withdraw.data.dto

data class UserClaimResponse(
    val status: Int,
    val title: String,
    val traceId: String,
    val type: String
)
