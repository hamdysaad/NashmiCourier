package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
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

    @SerializedName("compensationFeature")
    var compensationFeature: Boolean = false

    @SerializedName("showQuquePaymentMethod")
    var showPaymentType: Boolean = false


    var useIntercomeChat: Boolean = false

    @SerializedName("forceUpdateDriverProfile")
    var forceUpdateDriverProfile: Boolean = false

    @SerializedName("squareSecrets")
    var squareSecrets: List<SquareSecret> = mutableListOf()

    companion object {
        var instance: GeneralConfig? = GeneralConfig()
    }
}