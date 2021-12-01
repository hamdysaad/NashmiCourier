package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.App_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason

class CancellationReasonResponse : AppBaseResponse() {

    @SerializedName("response")
    val response: MutableList<OrderCancelReason> = mutableListOf()
}