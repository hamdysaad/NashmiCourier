package com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class SetBankAccAsPrimaryModel(
    @SerializedName("id")
    @Expose
    var id: String? = null

) : Parcelable