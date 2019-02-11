package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

class CompleteProfileRequest {
    var fullName: String = "+201117178454"
    var email: String
    var gender: String
    var profilePicture: String
    var nationalIdPicture: String

    init {
        email = "User"
        gender = "Android"
        profilePicture = ""
        nationalIdPicture = ""
    }
}