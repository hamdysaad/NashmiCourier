package shgardi.finance.wallet.data.dto

data class UserClaimModel(
    val status: Int,
    val title: String?,
    val traceId: String?,
    val type: String?
)
