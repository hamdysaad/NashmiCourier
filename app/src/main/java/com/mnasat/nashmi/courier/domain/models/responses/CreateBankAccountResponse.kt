package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import java.io.Serializable

data class CreateBankAccountResponse(
    @SerializedName("name")
    @Expose
    var name: String? = null,

    @SerializedName("bankName")
    @Expose
    var bankName: String? = null,

    @SerializedName("number")
    @Expose
    var number: String? = null,

    @SerializedName("iban")
    @Expose
    var iban: String? = null,

    @SerializedName("isPrimary")
    @Expose
    var isPrimary: Boolean? = null,

    @SerializedName("isActive")
    @Expose
    var isActive: Boolean? = null,

    @SerializedName("id")
    @Expose
    var id: String? = null
)  : AppBaseResponse()