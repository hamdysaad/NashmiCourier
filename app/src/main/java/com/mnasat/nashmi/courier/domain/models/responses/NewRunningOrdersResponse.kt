package com.mnasat.nashmi.courier.domain.models.responses

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.PaymentType

class NewRunningOrdersResponse(
    var createdAt: String? = "",
    var dropOffLocation: PickupLocation? = PickupLocation(),
    var dropOff_Details: String? = "",
    var femaleFee: Double? = 0.0,
    var finalTotal: Double? = 0.0,
    var id: String? = "",
    var isDelivered: Boolean? = false,
    var isInvoiceIssued: Boolean? = false,
    var isPaid: Boolean? = false,
    var name: String? = "",
    var orderNumber: String? = "",
    var orderStatus: Int? = 0,
    var orderType: Int? = 0,
    var paymentType: Int? = 0,
    var phoneNumber: String? = "",
    var pickupLocation: PickupLocation? = PickupLocation(),
    var pickup_Details: String? = "",
    var profileImageURL: String? = "",
    var orderPaymentInfo: OrderPaymentInfo
)
{
fun getCourierPayToStore(context: Context?):String?{
    return if (paymentType == PaymentType.Cash)
        context?.getText(R.string.you_have_to_pay).toString()+
                finalTotal.toString()+" "+context?.getText(R.string.SAR)+" "+context?.getText(R.string.paid_cash_to_store)?.toString()
    else
        context?.getText(R.string.you_not_pay_to_store).toString()

}
}