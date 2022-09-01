package com.mnasat.nashmi.courier.presentation.models

import android.content.Context
import android.os.Parcelable
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import io.intercom.android.sdk.utilities.ImageUtils
import kotlinx.android.parcel.Parcelize
import java.lang.Exception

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
    fun getName(): String = "${info?.getName()} ${skus?.get(0)?.localizedName?.getName()}"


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
data class CustomOrderItemHandler(
    var additions: MutableList<ItemModel>? = null,
    var removals: MutableList<ItemModel>? = null,
    var note: String? = "",
    var totalPrice: Double? = 0.0,
    var sandwichPrice: Double? = 0.0,
    var itemName: String? = "",
    var quantity: Int? = 0,
    var image: String? = "",
    var sandSize: String? = ""

) : Parcelable {
    fun getFullUrl() = image

    fun getItemPrice(context: Context) =
        totalPrice.toString().plus(" ").plus(context.getString(R.string.currency_unit))

    fun getProductName() =
        try {
            itemName?.trim()?.let { it.substring(0, it.lastIndexOf(" ")) }
        } catch (e: Exception) {
            itemName
        }

    fun getSkuName() = itemName?.trim()?.let { it.substring(it.lastIndexOf(" ") + 1) }


}