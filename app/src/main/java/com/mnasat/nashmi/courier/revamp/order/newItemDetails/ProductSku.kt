package com.mnasat.nashmi.courier.revamp.order.newItemDetails

import android.os.Parcelable
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import kotlinx.android.parcel.Parcelize

@Parcelize
class ProductSku(
        var localizedName: LocalizedName? = LocalizedName()
) : Parcelable {
    fun getName() =
            if (getAppLanguage() == "en-US") localizedName?.en else localizedName?.ar

}