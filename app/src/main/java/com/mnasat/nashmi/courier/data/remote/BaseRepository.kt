package com.mnasat.nashmi.courier.data.remote

import com.mnasat.nashmi.courier.data.remote.NetworkConstants.clientSideError
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.forbidden
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.genericError
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.genericException
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.serverSideError
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.socketTimeoutException
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.sslHandshakeException
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.successWithoutBody
import com.mnasat.nashmi.courier.data.remote.NetworkConstants.unknownHostException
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