package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
data class MakeBankAsPrimaryResponse (
    @SerializedName("name")
    @Expose
    var name: String? = null,

    @SerializedName("bankId")
    @Expose
    var bankId: String? = null,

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

) : Parcelable