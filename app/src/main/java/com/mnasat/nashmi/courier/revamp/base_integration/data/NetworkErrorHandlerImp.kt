package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.gson.Gson
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import timber.log.Timber
import java.io.IOException
import java.lang.Exception
import java.net.SocketTimeoutException
import java.net.UnknownHostException


class NetworkErrorHandlerImp : NetworkErrorHandler {

    override fun getErrorFromBody(errorBody: String?): String? {
        Timber.e("getErrorFromBody $errorBody")
        val context  = NashmiApplication.instance?.applicationContext
        return try {
            Gson().fromJson(errorBody  , AppErrorBaseResponse::class.java).getError()
        }catch (ex : Exception){
            context?.getString(R.string.anErrorOccured)
        }

    }

    override fun getHttpExceptionError(error: Throwable): String? {

        Timber.e(error)

        val context  = NashmiApplication.instance?.applicationContext

       return when(error){

            is SocketTimeoutException -> context?.getString(R.string.no_connection_error_message)
            is  UnknownHostException -> context?.getString(R.string.no_connection_error_message)
            is  IOException -> context?.getString(R.string.no_connection_error_message)

           else -> context?.getString(R.string.anErrorOccured)
       }

    }

}