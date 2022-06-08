package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class MonthData : Serializable {
    @SerializedName("dayData")
    @Expose
    var dayData: List<DayData> = emptyList()

    @SerializedName("month")
    @Expose
    var month: Int = 0

}