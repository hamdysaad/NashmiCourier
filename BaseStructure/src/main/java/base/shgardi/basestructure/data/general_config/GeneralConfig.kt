package base.shgardi.basestructure.data.general_config

import com.google.gson.annotations.SerializedName

class GeneralConfig  {

    @SerializedName(alternate = ["MaxAcceptDistance"], value = "maxAcceptDistance")
    var maxAcceptDistance: Int = 10  //in Km

    @SerializedName(alternate = ["GroceryFee"], value = "groceryFee")
    var groceryFee: Double = 0.0  //in SRA

    @SerializedName(alternate = ["PharmacyFee"], value = "pharmacyFee")
    var pharmacyFee: Double = 0.0  //in SRA

    @SerializedName(alternate = ["FemaleFee"], value = "femaleFee")
    var femaleFee: Double = 0.0  //in SRA

    @SerializedName(alternate = ["FemaleFeature"], value = "femaleFeature")
    var femaleFeature: Boolean = true

    @SerializedName(alternate = ["UseIntercomeChat"], value = "useIntercomeChat")
    var useIntercomeChat: Boolean = true

    @SerializedName(alternate = ["FilterFeature"], value = "filterFeature")
    var filterFeature: Boolean = true

    //disable all orders and services
    @SerializedName(alternate = ["UnderMaintenance"], value = "underMaintenance")
    var underMaintenance: Boolean = false

    //disable all orders and services
    @SerializedName(alternate = ["EnableOrderCancelationForUser"], value = "enableOrderCancelationForUser")
   private var enableOrderCancelationForUser: Boolean? = false

    //disable all orders and services
    @SerializedName(alternate = ["EnableChangePaymentMethod"], value = "enableChangePaymentMethod")
    var enableChangePaymentMethod: Boolean? = true

    //disable competition section
    @SerializedName(alternate = ["ViewChampionsCompetition"], value = "viewChampionsCompetition")
    var viewChampionsCompetition: Boolean? = false


    @SerializedName(alternate = ["ShowDonationSection"], value = "showDonationSection")
    var showDonationSection: Boolean? = false

    //delay before search in google
    @SerializedName(
            alternate = ["PlacesApiWaitingTimeInSeconds"], value = "placesApiWaitingTimeInSeconds"
    )
    var placesApiWaitingTimeInSeconds: Int? = 0

    //delay before search in google
    @SerializedName(alternate = ["DealsAutoScrollingTimeInSecond"], value = "dealsAutoScrollingTimeInSecond")
    var dealsAutoScrollingTimeInSecond: Int? = 0

    @SerializedName(alternate = ["hotlineAppearance"], value = "HotlineAppearance")
    var hotlineAppearance: Boolean? = true

    @SerializedName(alternate = ["ChangeCourier" , "changecourier"], value = "changeCourier")
    var changeCourier: Boolean? = null

    fun enableOrderCancelationForUser() = enableOrderCancelationForUser ?: false

}