package base.shgardi.basestructure.domain.finance.money_transfer.entity

data class ConfirmTransferRequest(
        var id: String = "",
        var otpToken: String = ""
)