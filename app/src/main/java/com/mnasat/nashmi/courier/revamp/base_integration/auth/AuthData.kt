package com.mnasat.nashmi.courier.revamp.base_integration.auth

data  class AuthData (
    val accessToken : String? = null,
    val refreshToken : String? = null,
    val fullName : String? = null,
    val email : String? = null
)