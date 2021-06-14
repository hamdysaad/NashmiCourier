package com.mnasat.nashmi.courier.domain.models.requests

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class CancelOrderModel : Parcelable {
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("cancellationReasonId")
    @Expose
    var cancellationReasonId: String? = null

    @SerializedName("CancellationReasonDesc")
    @Expose
    var cancellationReasonDesc: String? = null

}