package com.mnasat.nashmi.courier.data

import android.graphics.Bitmap

class User {
    //collect data
    var name: String = "Mohamed Taha"
    var email: String
    var gender: String
    var profilePicture: Bitmap
    var token: String
    var deviceId: String
    var phoneNumber: String

    init {
        email = "m.ahmed.taha251@gmail.com"
        gender = "Male"
        profilePicture = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        token = "9841df5674e33d4106048010a79c87dccf8a020ad4243dc002b864909fa91174"
        deviceId = ""
        phoneNumber = "01117178454"
    }
}
