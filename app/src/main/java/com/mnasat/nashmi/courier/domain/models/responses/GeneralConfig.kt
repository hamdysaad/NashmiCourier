package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.presentation.models.SquareSecret

class GeneralConfig {

    @SerializedName("maxAcceptDistance")
    var maxAcceptDistance: Int = 0

    @SerializedName("groceryFee")
    var groceryFee: Int = 0

    @SerializedName("pharmacyFee")
    var pharmacyFee: Int = 0

    @SerializedName("femaleFee")
    var femaleFee: Int = 0

    @SerializedName("underMaintenance")
    var underMaintenance: Boolean = false;

    @SerializedName("showHomeCategories")
    var showHomeCategories: Boolean = false

    @SerializedName("showAllAutoCompleteResult")
    var showAllAutoCompleteResult: Boolean = false

    @SerializedName("femaleFeature")
    var femaleFeature: Boolean = false

    @SerializedName("CompensationFeature")
    var compensationFeature: Boolean = false


    @SerializedName("complainFeature")
    var complainFeature: Boolean = false

    @SerializedName("showQuquePaymentMethod")
    var showPaymentType: Boolean = false

    @SerializedName("UseIntercomeChat")
    var useIntercomeChat: Boolean = false

    @SerializedName("forceUpdateDriverProfile")
    var forceUpdateDriverProfile: Boolean = false

    @SerializedName("courierAppSlogan")
    var courierAppSlogan: String? = ""

    @SerializedName("DistanceRaneg")
    var distanceRange: Int? =  1000

    @SerializedName("FoodRestriction")
    var foodRestriction: Boolean? =  false

   /* @SerializedName("EnableOrderCancelationForUser")
    var enableCancel: Boolean? =  false*/

    @SerializedName("HotlineAppearance")
    var hotlineAppearance: Boolean? = true

    @SerializedName("OrderCancelation")
    var orderCancelation: Boolean? = true

    val slogan: String?
        get() = (Gson().fromJson(
            courierAppSlogan,
            object : TypeToken<LocalizedName>() {}.type
        ) as? LocalizedName)?.getConcatenatedString()

    @SerializedName("squareSecrets")
    var squareSecrets: List<SquareSecret> = mutableListOf()

    companion object {
        var instance: GeneralConfig? = GeneralConfig()
    }

    data class LocalizedName(
        val ar: String? = "",
        val en: String? = ""
    ) {
        fun getConcatenatedString(): String = "$ar \n $en"
    }
}