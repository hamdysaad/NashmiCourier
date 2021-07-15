package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class BankAccountsResponse(
    @SerializedName("pageIndex")
    @Expose
    var pageIndex: Int? = null,

    @SerializedName("totalPages")
    @Expose
    var totalPages: Int? = null,

    @SerializedName("totalCount")
    @Expose
    var totalCount: Int? = null,

    @SerializedName("hasPreviousPage")
    @Expose
    var hasPreviousPage: Boolean? = null,

    @SerializedName("hasNextPage")
    @Expose
    var hasNextPage: Boolean? = null,

    @SerializedName("items")
    @Expose
    var bankItems: List<BankItem>? = null

) : Parcelable