package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.home.main.ResponseListener
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class MainActivityRepo @Inject constructor(
    private val networkInterface: ApiServices
) {


    suspend fun getDriverStates(orderId: String, responseListener: ResponseListener) {
//        try {
//            withTimeout(TIMEOUT) {
//                val result = networkInterface.getDriverStateAsync(orderId).await()
//                when {
//                    result.code() == 200 -> responseListener.onSuccess(result)
//                    result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
//                    else -> responseListener.onFailure(result)
//                }
//            }
//        } catch (e: RuntimeException) {
//            e.printStackTrace()
//        } catch (e: Throwable) {
//            e.printStackTrace()
//        } catch (e: TimeoutCancellationException) {
//            e.printStackTrace()
//        } catch (e: SSLHandshakeException) {
//            e.printStackTrace()
//        } catch (e: UnknownHostException) {
//            e.printStackTrace()
//        } catch (e: SSLException) {
//            e.printStackTrace()
//        } catch (e: ConnectException) {
//            e.printStackTrace()
//        }

    }

}
