package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

class CompleteProfileRequest {
    var fullName: String = ""
    var email: String
    var gender: String
    var profilePicture: String
    var nationalIdPicture: String
    var licenseNumberPicture: String
    var licenseNumber: String
    var areaId: String
    var cityId: String
    var nationalId: String


    init {
        email = ""
        gender = ""
        profilePicture = ""
        licenseNumberPicture = ""
        licenseNumber = ""
        nationalIdPicture = ""
        areaId = ""
        cityId = ""
        nationalId = ""

    }
}