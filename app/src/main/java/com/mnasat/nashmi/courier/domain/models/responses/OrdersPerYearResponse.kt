package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class OrdersPerYearResponse (
    @SerializedName("orders")
    @Expose
    var orders: Int? = null,

    @SerializedName("profits")
    @Expose
    var profits: Double? = null,

    @SerializedName("date")
    @Expose
    var date: String? = null,

    @SerializedName("dateFrom")
    @Expose
    var dateFrom: String? = null,

    @SerializedName("dateTo")
    @Expose
    var dateTo: String? = null,

    @SerializedName("orderDate")
    @Expose
    var orderDate: String? = null

)