package com.mnasat.nashmi.courier.ui.activity.main

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class MainActivityRepo: BaseRepository() {


    suspend fun getDriverStates(orderId: String, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getDriverStateAsync(orderId).await()
                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                    else -> responseListener.onFailure(result)
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: TimeoutCancellationException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }

    }


    suspend fun getBalance(responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getBalance().await()
                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    result.code() == 500 -> responseListener.onFailure()
                    else -> responseListener.onFailure(result)
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: TimeoutCancellationException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException) {
            e.printStackTrace()
        } catch (e: UnknownHostException) {
            e.printStackTrace()
        } catch (e: SSLException) {
            e.printStackTrace()
        } catch (e: ConnectException) {
            e.printStackTrace()
        }
    }

    suspend fun getNewDriverState(orderId: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNewDriverStateAsync(orderId).await()
        })
    }
}
