package base.shgardi.basestructure.data.service.requests

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class PaymentRequestDto(
    var amount: Float,
    var paymentType: Int,  /// online , cash ,...
    var currency: String = "SAR",
    var orderId: String? = null,
    var balanceClaimType: Int? = null,
    var methodType: Int? = null,// visa , mada ,...
    var donationPartnerId: String? = null
) : Parcelable
