package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.mnasat.nashmi.courier.utilis.catalogURL
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import com.mnasat.nashmi.courier.utilis.orderingURL
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ItemDetailsModel(
        var itemDetails: String? = null,
        var note: String? = null,
        var price: Double = 0.0,
        var info: LocalizedName? = LocalizedName(),
        var additions: MutableList<ItemModel>? = null,
        var options: MutableList<ItemModel>? = null,
        var removes: MutableList<ItemModel>? = null,
        var skus: MutableList<ItemSkus>? = null
) : Parcelable {
    fun getName(): String? = "${info?.getName()} ${skus?.get(0)?.localizedName?.getName()}"


}

@Parcelize
data class ItemModel(
        var id: String? = "",
        var price: Double? = 0.0,
        var localizedName: LocalizedName? = LocalizedName()
) : Parcelable

@Parcelize
data class ItemSkus(
        var localizedName: LocalizedName? = LocalizedName(),
        var id: String? = "",
        var price: Double? = 0.0,
        var priceAfterDiscount: Double? = 0.0,
        var hasDiscount: Boolean? = false
) : Parcelable

@Parcelize
data class LocalizedName(
        var ar: String = "",
        var en: String = ""
) : Parcelable {
    fun getName() = if (getAppLanguage() == "en-US") en else ar

}

@Parcelize
data class CustomItemHandler(
        var additions: MutableList<ItemModel>? = null,
        var removals: MutableList<ItemModel>? = null,
        var note: String? = "",
        var totalPrice: Double? = 0.0,
        var sandwichPrice: Double? = 0.0,
        var itemName: String? = "",
        var quantity: Int? = 0,
        var image: String? = "",
        var sandSize: String? = ""

) : Parcelable