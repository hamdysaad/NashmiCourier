package com.mnasat.nashmi.courier.presentation.side_menu

import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.User

class SideMenuProfile(private  val user : User?) {


    fun getUserName( ) = user?.name ?: ""

    fun getProfileImageUrl() = imageIdentityURL + (user?.profilePictureUrl ?: "")
}