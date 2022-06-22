package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class BankAccountsMainData(
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean? = null,

    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean? = null,

    @SerializedName("pageIndex")
    var pageIndex: Int? = null,

    @SerializedName("totalPages")
    var totalPages: Int? = null,

    @SerializedName("totalCount")
    val totalCount: Int? = null,


    @SerializedName("items")
    @Expose
    var bankItems: List<BankItem>? = null
)
