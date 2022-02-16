package com.mnasat.nashmi.courier.presentation.side_menu

import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.image_url.imageIdentityURL

class SideMenuProfile(private  val user : User?) {


    fun getUserName( ) = user?.name ?: ""

    fun getProfileImageUrl() = imageIdentityURL + (user?.profilePictureUrl ?: "")
}