package com.mnasat.nashmi.courier.revamp.order.orderExtraInfo

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class ExtraStoreInfo(
        var Driver: Driver? = Driver(),
        var Partner: Partner? = Partner(),
        var Customer: Customer? = Customer()
) : Parcelable, Serializable

@Parcelize
data class Driver(
        var FareDueAmount: Double? = 0.0,
        var WalletDueAmount: Double? = 0.0,
        var PayToStoreAmount: Double? = 0.0,
        var TakeFromCustomerAmount: Double? = 0.0
) : Parcelable, Serializable

@Parcelize
data class Partner(
        var WalletDueAMount: Double? = 0.0
) : Parcelable, Serializable

@Parcelize
data class Customer(
        var FinalPrice: Double? = 0.0,
        var OrderPrice: Double? = 0.0,
        var OrderDeliveryFare: Double? = 0.0,
        var OrderOrignalPrice: Double? = 0.0,
        var OrderDeliveryDiscount: Double? = 0.0

) : Parcelable, Serializable