package com.mnasat.nashmi.courier.ui.dialogs.cancel_order

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class CancellationReasonsRepo : BaseRepository() {

    private var repository: CancellationReasonsRepo? = null

    val instance: CancellationReasonsRepo?
        get() {
            if (repository == null) {
                repository = CancellationReasonsRepo()
            }
            return repository
        }

    suspend fun getCancellationReason(orderType: Int?, orderStatus: Int?): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCancellationReason(orderType,orderStatus).await()
        })
    }

//    suspend fun cancellationReasons(orderType: Int, responseListener: ResponseListener) {
//        try {
//            withTimeout(TIMEOUT) {
//                val result = ApiManager().networkInterface.getCancellationReason(orderType).await()
//                when {
//                    result.code() == 200 -> responseListener.onSuccess(result)
//                    else -> responseListener.onFailure()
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
//    }

}