package com.mnasat.nashmi.courier.presentation.authentications.login

import base.shgardi.basestructure.base.authentication.login.base.BaseLoginViewModel
import com.mnasat.nashmi.courier.data.source.repositries.CourierLoginRepo

open class CourierLoginViewModel(val courierBaseRepo: CourierLoginRepo) : BaseLoginViewModel(courierBaseRepo) {

}