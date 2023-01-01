package base.shgardi.basestructure.data.service.response

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class PaymentResponseDto(
    var response: PaymentResponse?
) : AppBaseResponse()


class PaymentResponse(
    val paymentType: Int?,
    val balanceClaimType: Int?,
    val checkoutId: String?,
    val totalAmount: String?,
    val remainingAmount: String?,
    val holdAmount: String?,
    val providerCheckoutId: String?
)

