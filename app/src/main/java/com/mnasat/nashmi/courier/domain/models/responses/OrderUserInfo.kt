package com.mnasat.nashmi.courier.domain.models.responses

import com.shgardi.basecore.data.utils.images.imageIdentityURL

class OrderUserInfo(
    var orderId : String?,
    var userName : String?,
    var userPhone : String?,
    var userImage : String?,
    var isPhoneNumberDimmed : Boolean,
){
    fun loadProfilePictureUrlPath() = imageIdentityURL.plus(userImage)
}

