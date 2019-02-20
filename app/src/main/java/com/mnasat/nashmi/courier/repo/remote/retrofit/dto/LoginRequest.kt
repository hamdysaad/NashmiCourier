package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

class LoginRequest() {
    var phoneNumber: String = "+201117178454"
    var userType: String
    var deviceType: String
    var deviceId: String

    init {
        userType = "Driver"
        deviceType = "Android"
        deviceId = ""
    }

}