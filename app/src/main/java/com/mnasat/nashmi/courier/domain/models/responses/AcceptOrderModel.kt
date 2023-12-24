package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName

data class AcceptOrderModel( @SerializedName("orderId") var orderId: String)