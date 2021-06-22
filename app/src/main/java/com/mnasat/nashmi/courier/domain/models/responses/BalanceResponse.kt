package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class BalanceResponse(

    @SerializedName("response")
    @Expose
    var balance: Balance? = null

)