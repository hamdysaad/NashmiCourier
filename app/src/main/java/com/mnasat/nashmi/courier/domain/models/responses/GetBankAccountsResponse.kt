package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BankAccountsResponse

data class GetBankAccountsResponse(
    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("response")
    @Expose
    var bankAccountsResponse: BankAccountsResponse? = null

)