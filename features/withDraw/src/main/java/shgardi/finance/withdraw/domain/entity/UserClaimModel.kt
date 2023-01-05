package shgardi.finance.withdraw.domain.entity

data class UserClaimModel(
    val status: Int,
    val title: String,
    val traceId: String,
    val type: String
)
