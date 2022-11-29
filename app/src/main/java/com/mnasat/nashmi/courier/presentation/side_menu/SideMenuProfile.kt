package com.mnasat.nashmi.courier.presentation.side_menu

import base.shgardi.basestructure.base.authentication.completeProfile.User
import com.shgardi.basecore.data.utils.imageIdentityURL

class SideMenuProfile(private  val user : User?) {


    fun getUserName( ) = user?.name ?: ""

    fun getProfileImageUrl() = imageIdentityURL + (user?.profilePictureUrl ?: "")
}