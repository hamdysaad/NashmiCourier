package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class TransactionsList : Serializable {
    @SerializedName("monthData")
    @Expose
    var monthData: List<MonthData>? = null

    @SerializedName("year")
    @Expose
    var year: Int? = null

    companion object {
        private const val serialVersionUID = -7912534075547901031L
    }
}