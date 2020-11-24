package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

class LoginRequest() {
    var phoneNumber: String = "+201117178454"
    var userType: String
    var deviceType: String
    var fcmToken: String
    var userVerificationId: String = ""


    init {
        userType = "Driver"
        deviceType = "Android"
        fcmToken = ""
        userVerificationId = ""
    }

}