package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.image_url.imageIdentityURL

class OrderUserInfo(
    var orderId : String? ,
    var userName : String? ,
    var userPhone : String? ,
    var userImage : String?
){
    fun loadProfilePictureUrlPath() = imageIdentityURL.plus(userImage)
}

