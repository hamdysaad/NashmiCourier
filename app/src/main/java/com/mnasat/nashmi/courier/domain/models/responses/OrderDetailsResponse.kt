package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class OrderDetailsResponse : AppBaseResponse() {

    @SerializedName("response")
    val response: OrderDetailsResponse? = null

    class OrderDetailsResponse {
        var order: OrderModel? = null
    }

}
