package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.App_base.data.ApiConstants
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.repo.remote.retrofit.FlavorType


object ApiConstants {

    val BASE_URL = getBaseUrl()

     private fun getBaseUrl(): String {
        return ApiConstants.getBaseUrl()

       /* return when (BuildConfig.QA) {
            FlavorType.DEVELOPING.value -> "http://dev.nashmi.co/"
            FlavorType.STAGING.value-> "http://stage.nashmi.co/"
            FlavorType.PRODUCTION.value -> "https://api.nashmi.co/"
            else -> "http://dev.nashmi.co/"
        }*/

    }
}