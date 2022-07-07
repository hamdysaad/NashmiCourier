package com.mnasat.nashmi.courier.domain.models.requests

data class ChangeDriverStatusModel(
    var isOnline: Boolean? = null,
    var latitude: Double? = null,
    var longitude: Double? = null
)