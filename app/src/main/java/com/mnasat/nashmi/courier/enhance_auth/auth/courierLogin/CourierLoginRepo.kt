package com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin

import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.data.BaseApiService
import base.shgardi.basestructure.base.authentication.AuthRepo
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.base.authentication.login.base.BaseLoginRepo
import base.shgardi.basestructure.data_layer.ContextProviders

class CourierLoginRepo(
    auth: Auth,
    apiService: BaseApiService,
    profilePref: ProfilePref,
    contextProviders: ContextProviders,
    app: App
) : AuthRepo(auth, apiService, profilePref, contextProviders  , app) {


    init {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            userType = UserType.DRIVER
        })
    }

}