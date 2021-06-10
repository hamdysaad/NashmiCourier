package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class MonthData : Serializable {
    @SerializedName("dayData")
    @Expose
    var dayData: List<DayData>? = null

    @SerializedName("month")
    @Expose
    var month: Int? = null

    companion object {
        private const val serialVersionUID = 5243322700430535352L
    }
}