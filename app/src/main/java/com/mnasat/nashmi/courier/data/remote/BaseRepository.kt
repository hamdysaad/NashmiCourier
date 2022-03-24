package com.mnasat.nashmi.courier.data.remote

import base.shgardi.basestructure.NetworkConstants.clientSideError
import base.shgardi.basestructure.NetworkConstants.forbidden
import base.shgardi.basestructure.NetworkConstants.genericError
import base.shgardi.basestructure.NetworkConstants.genericException
import base.shgardi.basestructure.NetworkConstants.serverSideError
import base.shgardi.basestructure.NetworkConstants.socketTimeoutException
import base.shgardi.basestructure.NetworkConstants.sslHandshakeException
import base.shgardi.basestructure.NetworkConstants.successWithoutBody
import base.shgardi.basestructure.NetworkConstants.unknownHostException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

open class BaseRepository {

    protected suspend fun <T : Any> callApi(call: suspend () -> Response<T>): Any {
        try {

            val response = call.invoke()

            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    return APICallResult.Success(apiResponse) //a.k.a 200
                } ?: run {
                    return APICallResult.Success(successWithoutBody) //a.k.a 204
                }
            } else {
                when (response.code()) {
                    in 400..402, in 404..450 -> APICallResult.Error(clientSideError)
                    403 -> APICallResult.Error(forbidden)
                    in 500..598 -> APICallResult.Error(serverSideError)
                }
            }

        } catch (exception: Exception) {
            exception.printStackTrace()
            return when (exception) {
                is UnknownHostException -> APICallResult.Error(
                    unknownHostException
                )
                is SocketTimeoutException -> APICallResult.Error(socketTimeoutException)
                is SSLHandshakeException -> APICallResult.Error(sslHandshakeException)
                else -> APICallResult.Error(genericException)
            }
        }

        return APICallResult.Error(genericError)
    }
}