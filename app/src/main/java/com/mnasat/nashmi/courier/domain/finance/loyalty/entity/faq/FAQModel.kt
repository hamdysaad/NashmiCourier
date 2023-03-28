package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.faq

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.thoughtbot.expandablerecyclerview.models.ExpandableGroup
import kotlinx.android.parcel.Parcelize


class FAQModel(title: String?, items: List<LoyaltyQuestion?>?): ExpandableGroup<LoyaltyQuestion?>(title, items){
    var question : LoyaltyQuestion? = null
}


@Parcelize
data class LoyaltyQuestion (
    @SerializedName("title")
    @Expose
    var title: String?,

    @SerializedName("answers")
    @Expose
    var answers: List<String>? = null


): Parcelable