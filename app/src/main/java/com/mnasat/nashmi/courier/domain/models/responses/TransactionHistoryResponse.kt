package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class TransactionHistoryResponse(
    @SerializedName("response")
    @Expose
    var transactionsList: List<TransactionsList> = emptyList(),
) : AppBaseResponse(), Serializable