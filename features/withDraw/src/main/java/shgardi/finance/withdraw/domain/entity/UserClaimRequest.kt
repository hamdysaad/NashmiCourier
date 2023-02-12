package shgardi.finance.withdraw.domain.entity

data class UserClaimRequest(
    var message: String? = null,
    var amount: Double? = 0.0,
    var bankAccountId: String = "",
    var claimType: Int = 0,
    var mobileNumber: String = ""
)