package com.mnasat.nashmi.courier.ui.dialogs.cancel_order

import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.activity.suggest_complain.SuggestAndComplainRepo
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException


class CancellationReasonsRepo {

    private var repository: CancellationReasonsRepo? = null

    val instance: CancellationReasonsRepo?
        get() {
            if (repository == null) {
                repository = CancellationReasonsRepo()
            }
            return repository
        }


    suspend fun cancellationReasons(orderType: Int, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getCancellationReason(orderType).await()
                when {
                    result.code() == 200 -> responseListener.onSuccess(result)
                    else -> responseListener.onFailure()
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        } catch (e: TimeoutCancellationException) {
            e.printStackTrace()
        } catch (e: SSLHandshakeException){
            e.printStackTrace()
        } catch(e : UnknownHostException){
            e.printStackTrace()
        } catch(e : SSLException){
            e.printStackTrace()
        } catch(e : ConnectException){
            e.printStackTrace()
        }
    }

}