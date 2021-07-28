package com.mnasat.nashmi.courier.presentation.models

import android.graphics.Bitmap
import com.mnasat.nashmi.courier.presentation.utiles.GENDER_MALE

class User {
    //collect data
    var name: String = ""
    var email: String
    var gender: String = GENDER_MALE
    var profilePicture: String
    var token: String
    var deviceId: String
    var favoritePlaceId: String = "0"
    var CurrentLatLng: String = ""


    var phoneNumber: String
    var countryCode: Int
    var numberWithoutCountryCode: String

    var isForgetPassword: Boolean = false
    var isChangingPhone: Boolean = false


    var enteredPassword: Boolean
    var verified: Boolean
    var hasPassword: Boolean
    var isComplete: Boolean = false
    var isActivated: Boolean = false
    var isSuspended: Boolean = false

    var nationalIdPicture: String
    var licenseNumberPicture: String
    var nationalId: String
    var profilePictureImg: Bitmap
    var imgLocalPath: String
    var profilePictureUrl: String
    var profilePicturePath: String
    var areaId: Int
    var cityId: Int

    var accessToken: String
    var refreshToken: String

    init {
        email = ""
        gender = "Male"
        accessToken = ""
        refreshToken = ""
        profilePicture = ""
        token = ""
        deviceId = ""
        phoneNumber = ""
        nationalIdPicture = ""
        nationalId = ""
        licenseNumberPicture = ""

        profilePictureImg = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        token = ""
        deviceId = ""
        profilePictureUrl = ""
        profilePicturePath = ""
        imgLocalPath = ""

        areaId = 0
        cityId = 0
        countryCode = 0
        numberWithoutCountryCode = ""

        enteredPassword = false
        verified = false
        hasPassword = false

        isForgetPassword = false
        isChangingPhone = false

        isSuspended = false
        isActivated = false
        isComplete = false


    }
}
