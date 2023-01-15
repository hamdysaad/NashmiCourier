package com.mnasat.nashmi.courier.domain.models.responses

import androidx.annotation.Keep
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.presentation.models.SquareSecret

@Keep
class GeneralConfig {

    var complaintSuggestionEmail: String = ""

    val videoTutorial: Boolean = true
    val videoTutorialLink: String? = null

    @SerializedName(
        alternate = ["CourierBalanceLimitToAcceptOrder"],
        value = "courierBalanceLimitToAcceptOrder"
    )
    var courierBalanceLimitToAcceptOrder: String? = null

    @SerializedName(alternate = ["MaxAcceptDistance"], value = "maxAcceptDistance")
    var maxAcceptDistance: Int = 0

    @SerializedName(alternate = ["GroceryFee"], value = "groceryFee")
    var groceryFee: Int = 0

    @SerializedName(alternate = ["PharmacyFee"], value = "pharmacyFee")
    var pharmacyFee: Int = 0

    @SerializedName(alternate = ["FemaleFee"], value = "femaleFee")
    var femaleFee: Int = 0

    @SerializedName(alternate = ["UnderMaintenance"], value = "underMaintenance")
    var underMaintenance: Boolean = false;

    @SerializedName(alternate = ["ShowHomeCategories"], value = "showHomeCategories")
    var showHomeCategories: Boolean = false

    @SerializedName(alternate = ["ShowAllAutoCompleteResult"], value = "showAllAutoCompleteResult")
    var showAllAutoCompleteResult: Boolean = false

    @SerializedName(alternate = ["FemaleFeature"], value = "femaleFeature")
    var femaleFeature: Boolean = false

    @SerializedName(alternate = ["compensationFeature"], value = "CompensationFeature")
    var compensationFeature: Boolean = false


    @SerializedName(alternate = ["ComplainFeature"], value = "complainFeature")
    var complainFeature: Boolean = false

    @SerializedName(alternate = ["ShowQuquePaymentMethod"], value = "showQuquePaymentMethod")
    var showPaymentType: Boolean = false

    @SerializedName(alternate = ["useIntercomeChat"], value = "UseIntercomeChat")
    var useIntercomeChat: Boolean = false

    @SerializedName(alternate = ["ForceUpdateDriverProfile"], value = "forceUpdateDriverProfile")
    var forceUpdateDriverProfile: Boolean = false

    @SerializedName(alternate = ["CourierAppSlogan"], value = "courierAppSlogan")
    var courierAppSlogan: String? = ""

    @SerializedName(alternate = ["distanceRaneg"], value = "DistanceRaneg")
    var distanceRange: Int? = 1000

    @SerializedName(alternate = ["oneToOneTimerAcceptance"], value = "OneToOneTimerAcceptance")
    var oneToOneTimerAcceptance: Int? = 0

    @SerializedName(alternate = ["foodRestriction"], value = "FoodRestriction")
    var foodRestriction: Boolean? = false
//
//    @SerializedName(alternate = ["ShowDonationSection"], value = "showDonationSection")
//    var showDonationSection: Boolean? = false

    @SerializedName(
        alternate = ["ShowDonationSectionForCourier"],
        value = "showDonationSectionForCourier"
    )
    var showDonationSectionForCourier: Boolean? = false

    @SerializedName(alternate = ["editDocuments"], value = "EditDocuments")
    var editDocuments: Boolean? = false

    @SerializedName(alternate = ["isPremiumProgramAvailable"], value = "IsPremiumProgramAvailable")
    var isPremiumProgramAvailable: Boolean = true

    @SerializedName(alternate = ["orderRunningWithdrawal"], value = "OrderRunningWithdrawal")
    var orderRunningWithdrawal: Boolean = true

    /* @SerializedName("EnableOrderCancelationForUser")
     var enableCancel: Boolean? =  false*/

    @SerializedName(alternate = ["hotlineAppearance"], value = "HotlineAppearance")
    var hotlineAppearance: Boolean = true

    var isPouchEnabled: Boolean? = false
    var pouchVideoUrl: String? = null
    var applyPouchUrlForm: String? = null
    var applyPouchUrlFormAr: String? = null
    var mcitcShowMenuItem: Boolean? = false

    @SerializedName(alternate = ["orderCancellation"], value = "OrderCancellation")
    var orderCancellation: Boolean? = false

    @SerializedName(
        alternate = ["CanAcceptOnlineWithNegativeBalance"],
        value = "canAcceptOnlineWithNegativeBalance"
    )
    var canAcceptOnlineWithNegativeBalance: Boolean? = true

    val slogan: String?
        get() = (Gson().fromJson(
            courierAppSlogan,
            object : TypeToken<LocalizedName>() {}.type
        ) as? LocalizedName)?.getConcatenatedString()

    @SerializedName(alternate = ["SquareSecrets"], value = "squareSecrets")
    var squareSecrets: List<SquareSecret> = mutableListOf()


    fun getCourierBalanceLimitToAcceptOrder(): Float {
        return courierBalanceLimitToAcceptOrder?.toFloat() ?: 0f
    }

    fun getCanAcceptOnlineWithNegativeBalance(): Boolean {
        return canAcceptOnlineWithNegativeBalance ?: true
    }

    companion object {
        var instance: GeneralConfig? = GeneralConfig()
    }

    @Keep
    data class LocalizedName(
        val ar: String? = "",
        val en: String? = ""
    ) {
        fun getConcatenatedString(): String = "$ar \n $en"
    }
}