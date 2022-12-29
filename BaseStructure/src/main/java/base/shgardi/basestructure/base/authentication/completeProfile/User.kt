package base.shgardi.basestructure.base.authentication.completeProfile

import base.shgardi.basestructure.app_base.CURRENT_LOCATION
import base.shgardi.basestructure.data.identity.UserType
import com.google.android.gms.maps.model.LatLng

class User(//collect data
    var id: String? = "",
    var name: String? = "",
    var email: String? = "",
    var userType: Int? = UserType.USER.typeId,
    var profilePicturePath: String? = "",
    var CurrentLatLng: String? = "",
    var isComplete: Boolean? = false,
    var isActivated: Boolean? = false,
    var hasPassword: Boolean? = false,
    var isForgetPassword: Boolean? = false,
    var hasEnteredPassword: Boolean? = null,
    var isChangingPhone: Boolean? = false,
    var isSuspended: Boolean? = false,
    var phoneNumber: String? = "",
    var profilePictureUrl: String? = "",
    var imgLocalPath: String? = "",
    var gender: String? = "",
    var favoritePlaceId: String? = "0",
    var favoritePlaceDetails: String? = "",
    var favoritePlaceName: String = CURRENT_LOCATION,
    var twitterAccount: String? = "",
    var instagramAccount: String? = "",
    var commercialRegisteration: String? = "",
    var nationalIdImageUrl: String? = "",
    var partnerId: String? = "",


    var licenseNumber: String? = "",
    var licenseNumberPicture: String? = "",
    var vehicleRegistrationImageURL: String? = "",


    var commercialRegisterationPhoto: String? = "",


    var nationalId: String? = "",
    var nationalityImage: String? = "",


    var cityId: Int? = 0,
    var areaId: Int? = 0,
    var verified: Boolean? = false,
    var enteredPassword: Boolean? = false,
    var natilonalityWithProfileImage: String? = "",
    var isNewDriver: Boolean? = false,
    var courierConfirmUpdateDocumentDialog: Boolean? = false,

    var emailConfirmed: Boolean = false,
    var shouldShowVerifyEmailScreen: Boolean = false,
    var isDedicatedCourier: Boolean = false
) {


    fun setCurrentLocation(latLng: LatLng?) {
        CurrentLatLng = latLng?.latitude?.toString().plus(",").plus(latLng?.longitude)
    }

    fun getCurrentLocation(): LatLng? {

        try {
            return CurrentLatLng?.split(",")?.let {
                LatLng(it[0].toDouble(), it[1].toDouble())
            }
        } catch (ex: Exception) {
            return null
        }

    }

}
