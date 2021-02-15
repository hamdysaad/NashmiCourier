package com.mnasat.nashmi.courier.revamp.order.newItemDetails

import android.os.Parcelable
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import kotlinx.android.parcel.Parcelize

@Parcelize
class ProductInfo(
        var nameLocalized: NameLocalized? = NameLocalized()
): Parcelable {
    fun getName() = if (getAppLanguage() == "en-US") nameLocalized?.en else nameLocalized?.ar

}