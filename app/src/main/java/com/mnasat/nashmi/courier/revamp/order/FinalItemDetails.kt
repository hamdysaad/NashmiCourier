package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ItemDetailsModel(
        var itemDetails: String? = null,
        var note: String? = null,
        var price: Double = 0.0,
        var info: LocalizedName = LocalizedName(),
        var additions: MutableList<LocalizedName>? = null,
        var options: MutableList<LocalizedName>? = null,
        var removes: MutableList<LocalizedName>? = null,
        var skus: MutableList<LocalizedName>? = null
) : Parcelable

@Parcelize
data class LocalizedName(
        var ar: String = "",
        var en: String = ""
) : Parcelable {
    fun getName() = if (getAppLanguage() == "en-US") en else ar

}