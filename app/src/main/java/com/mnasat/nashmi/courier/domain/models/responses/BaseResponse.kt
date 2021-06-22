package com.mnasat.nashmi.courier.domain.models.responses

open class BaseResponse<T>(t: T?) {

    var response = t
    var status: String? = null
    var message: String? = null

}