package base.shgardi.basestructure.base.authentication

import android.content.Context
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data.identity.UserType
import javax.inject.Inject

class ProfilePref @Inject constructor(context: Context?) : BasePreferenceStorage(context) , ShgardiProfilePref{

    val profileDataLD = MutableLiveData<User>()


    val userType = 0
    val id = ""
    val UserToken = "UserToken"
    val RefreshToken = "RefreshToken"
    val UserName = "UserName"
    val phoneNumber = "phoneNumber"
    val isComplete = "isComplete"
    val hasPassword = "hasPassword"
    val hasEnteredPassword = "hasEnteredPassword"
    val isChangingPhone = "isChangingPhone"
    val isForgetPassword = "isForgetPassword"
    val isActivated = "isActivated"
    val isSuspended = "isSuspended"
    val UserEmail = "UserEmail"
    val UserGender = "UserGender"
    val UserImgLocalPath = "UserImgLocalPath"
    val UserProfilePictureUrl = "UserProfilePictureUrl"
    val UserprofilePicturePath = "UserprofilePicturePath"
    val CurrentLatLng = "CurrentLatLng"
    val FavoritePlaceId = "FavoritePlaceId"
    val TwitterAccount = "TwitterAccount"
    val InstagramAccount = "InstagramAccount"
    val CommercialRegisteration = "CommercialRegisteration"
    val NationalIdImageUrl = "nationalIdImageUrl"
    val LicenseNumberPicture = "licenseNumberPicture"
    val NationalId = "nationalId"
    val PartnerId = "nationalId"
    val isNewDriver = "isNewDriver"
    val vehicleRegistrationImageURL = "VehicleRegistrationImageURL"

    val oldUserNeedUpdate: Boolean?
        get() = (getBoolean("isActivated", false) && !getBoolean(
            "isComplete",
            false
        ))

    val newUserWaitForReview: Boolean?
        get() = (!getBoolean("isActivated", false) && getBoolean(
            "isComplete",
            false
        ))

    override fun getUserInfo(): User {

        val user = User()

        user.name = getString("UserName", "")
        user.phoneNumber = getString("phoneNumber", "")
        user.isComplete = getBoolean("isComplete", false)
        user.hasPassword = getBoolean("hasPassword", false)
        user.hasEnteredPassword = getBoolean("hasEnteredPassword", false)
        user.isChangingPhone = getBoolean("isChangingPhone", false)
        user.isForgetPassword = getBoolean("isForgetPassword", false)
        user.isActivated = getBoolean("isActivated", false)
        user.isSuspended = getBoolean("isSuspended", false)
        user.email = getString("UserEmail", "")
        user.gender = getString("UserGender", "")
        user.imgLocalPath = getString("UserImgLocalPath", "")
        user.profilePictureUrl = getString("UserProfilePictureUrl", "")
        user.profilePicturePath = getString("UserprofilePicturePath", "")
        user.CurrentLatLng = getString("CurrentLatLng", "")
        user.favoritePlaceId = getString("FavoritePlaceId", "0")
        user.favoritePlaceDetails = getString("FavoritePlaceDetails", "")
        user.favoritePlaceName = getString("FavoritePlaceName", "")!!
        user.userType = getInt("userType", 0)
        user.twitterAccount = getString("TwitterAccount", "")
        user.instagramAccount = getString("InstagramAccount", "")
        user.commercialRegisteration = getString("CommercialRegisteration", "")
        user.commercialRegisterationPhoto = getString("commercialRegisterationPhoto", "")
        user.nationalIdImageUrl = getString("nationalIdImageUrl", "")
        user.licenseNumberPicture = getString("licenseNumberPicture", "")
        user.nationalId = getString("nationalId", "")
        user.id = getString("id", "")
        user.nationalityImage = getString("nationalityImage", "")
        user.licenseNumber = getString("licenseNumber", "")
        user.cityId = getInt("cityId", 0)
        user.areaId = getInt("areaId", 0)
        user.natilonalityWithProfileImage = getString("natilonalityWithProfileImage", "")
        user.enteredPassword = getBoolean("enteredPassword", false)
        user.verified = getBoolean("verified", false)
        user.partnerId = getString("partnerId", "")
        user.vehicleRegistrationImageURL = getString("VehicleRegistrationImageURL", "")
        user.isNewDriver = getBoolean("isNewDriver", false)
        user.courierConfirmUpdateDocumentDialog = getBoolean("courierConfirmUpdateDocumentDialog", false)

        user.emailConfirmed = getBoolean(EMAIL_CONFIRMED_TAG,false)
        user.shouldShowVerifyEmailScreen = getBoolean(SHOULD_SHOW_VERIFY_EMAIL_SCREEN_TAG,false)

        return user
    }

    override  fun setUserInfo(user: User) {

        putString("UserName", user.name)
        putString("phoneNumber", user.phoneNumber)
        putBoolean("isComplete", user.isComplete ?: false)
        putBoolean("hasPassword", user.hasPassword ?: false)
        putBoolean("hasEnteredPassword", user.hasEnteredPassword ?: false)
        putBoolean("isChangingPhone", user.isChangingPhone ?: false)
        putBoolean("isForgetPassword", user.isForgetPassword ?: false)
        putBoolean("isActivated", user.isActivated ?: false)
        putBoolean("isSuspended", user.isSuspended ?: false)
        putString("UserEmail", user.email)
        putString("UserGender", user.gender)
        putString("UserImgLocalPath", user.imgLocalPath)
        putString("UserProfilePictureUrl", user.profilePictureUrl)
        putString("UserprofilePicturePath", user.profilePicturePath)
        putString("CurrentLatLng", user.CurrentLatLng)
        putString("FavoritePlaceId", user.favoritePlaceId)
        putString("FavoritePlaceDetails", user.favoritePlaceDetails)
        putString("FavoritePlaceName", user.favoritePlaceName)
        putInt("userType", user.userType ?: UserType.USER.typeId)
        putString("TwitterAccount", user.twitterAccount)
        putString("InstagramAccount", user.instagramAccount)
        putString("CommercialRegisteration", user.commercialRegisteration)
        putString("commercialRegisterationPhoto", user.commercialRegisterationPhoto)
        putString("nationalIdImageUrl", user.nationalIdImageUrl)
        putString("licenseNumberPicture", user.licenseNumberPicture)
        putString("nationalId", user.nationalId)
        putString("id", user.id)
        putString("licenseNumber", user.licenseNumber)
        putString("nationalityImage", user.nationalityImage)
        putInt("cityId", user.cityId ?: 0)
        putInt("areaId", user.areaId ?: 0)
        putString("natilonalityWithProfileImage", user.natilonalityWithProfileImage)
        putString("partnerId", user.partnerId)
        putBoolean("enteredPassword", user.enteredPassword ?: false)
        putBoolean("verified", user.verified ?: false)
        putBoolean("isNewDriver", user.isNewDriver ?: false)
        putBoolean("courierConfirmUpdateDocumentDialog", user.courierConfirmUpdateDocumentDialog ?: false)
        putString("VehicleRegistrationImageURL", user.vehicleRegistrationImageURL)

        putBoolean(EMAIL_CONFIRMED_TAG, user.emailConfirmed)
        putBoolean(SHOULD_SHOW_VERIFY_EMAIL_SCREEN_TAG, user.shouldShowVerifyEmailScreen)
        profileDataLD.postValue(user)
    }

    override fun clear() {
        pref?.edit()?.clear()?.apply()
    }

    companion object{
        const val EMAIL_CONFIRMED_TAG = "emailConfirmed"
        const val SHOULD_SHOW_VERIFY_EMAIL_SCREEN_TAG = "showVerifyEmailScreen"
    }

}