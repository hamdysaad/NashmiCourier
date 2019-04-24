package com.mnasat.nashmi.courier

import retrofit2.Response

interface ResponseListener {
     fun onSuccess(response: Response<*>)
     fun onFailure(response: Response<*>)
     fun onFailure()

}