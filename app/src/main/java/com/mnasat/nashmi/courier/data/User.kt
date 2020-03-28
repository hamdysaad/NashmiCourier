package com.mnasat.nashmi.courier.data

import android.graphics.Bitmap
import com.mnasat.nashmi.courier.utilis.GENDER_MALE

class User {
    //collect data
    var name: String = ""
    var email: String
    var gender: String= GENDER_MALE
    var profilePicture: String
    var token: String
    var deviceId: String
    var phoneNumber: String
    var nationalIdPicture: String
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

        profilePictureImg = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        token = ""
        deviceId = ""
        profilePictureUrl=""
        profilePicturePath=""
        imgLocalPath = ""

        areaId = 0
        cityId = 0

    }
}
