package com.mnasat.nashmi.courier.presentation.base


import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.NetworkConstants
import base.shgardi.basestructure.data_layer.APICallResult
import kotlinx.coroutines.Deferred
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException


open class BaseViewModel : ViewModel() {

    protected suspend fun <T : Any> callApi(call: Deferred<retrofit2.Response<T>>): Any {
        try {

            val response = call.await()

            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    return APICallResult.Success(apiResponse) //a.k.a 200
                } ?: run {
                    return APICallResult.Success(NetworkConstants.successWithoutBody) //a.k.a 204
                }
            } else {
                when (response.code()) {
                    in 400..402, in 404..450 -> APICallResult.Error(NetworkConstants.clientSideError)
                    403 -> APICallResult.Error(NetworkConstants.forbidden)
                    in 500..598 -> APICallResult.Error(NetworkConstants.serverSideError)
                }
            }

        } catch (exception: Exception) {
            return when (exception) {
                is UnknownHostException -> APICallResult.Error(
                    NetworkConstants.unknownHostException
                )
                is SocketTimeoutException -> APICallResult.Error(NetworkConstants.socketTimeoutException)
                is SSLHandshakeException -> APICallResult.Error(NetworkConstants.sslHandshakeException)
                else -> APICallResult.Error(NetworkConstants.genericException)
            }
        }

        return APICallResult.Error(NetworkConstants.genericError)
    }

    fun getParsingErrorMessage(errorBody: String?): String? {
        val infoObject = JSONObject(errorBody)
        return infoObject.getString("message")
    }



}
