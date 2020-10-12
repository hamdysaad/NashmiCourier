package com.mnasat.nashmi.courier.revamp.order.itemDetails

import com.google.gson.annotations.SerializedName

data class ProductAdditions(


        @SerializedName("name")
        var name: String? = "",

        @SerializedName("price")
        var price: Int? = 0,

        @SerializedName("maxCount")
        var maxCount: Int? = 0,

        @SerializedName("componentId")
        var componentId: String? = "",


        var isSelected: Boolean? = false


)