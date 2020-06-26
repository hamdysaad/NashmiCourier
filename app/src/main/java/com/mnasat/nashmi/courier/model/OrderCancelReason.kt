package com.mnasat.nashmi.courier.model

import com.google.gson.annotations.SerializedName

class OrderCancelReason {

    @SerializedName("id")
    var id: Int = 0

    @SerializedName("name")
    var name: String = ""

    @SerializedName("isChecked")
    var isChecked: Boolean = false
}