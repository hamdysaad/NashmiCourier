package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Question (
    @SerializedName("title")
    @Expose
    var title: String?,

    @SerializedName("answers")
    @Expose
    var answers: List<String>? = null


): Parcelable