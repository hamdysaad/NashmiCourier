package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class BanksListResponse (
    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("response")
    @Expose
    var response: List<BanksList>? = null

)