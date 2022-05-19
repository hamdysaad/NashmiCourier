package com.mnasat.nashmi.courier.presentation.authentications.login

import base.shgardi.basestructure.base.authentication.login.base.BaseLoginViewModel
import base.shgardi.basestructure.v3_login_sms.repo.AuthRepoV3
import com.mnasat.nashmi.courier.data.repositories.repositries.CourierLoginRepo

open class CourierLoginViewModel(val courierBaseRepo: CourierLoginRepo,  repoV3: AuthRepoV3) : BaseLoginViewModel(courierBaseRepo,repoV3) {

}