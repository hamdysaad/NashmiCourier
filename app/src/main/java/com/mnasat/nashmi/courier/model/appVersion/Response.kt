package com.mnasat.nashmi.courier.model.appVersion

data class Response(
    val id: String,
    val lastVersion: String,
    val minimumSupportVersion: String,
    val name: String
)