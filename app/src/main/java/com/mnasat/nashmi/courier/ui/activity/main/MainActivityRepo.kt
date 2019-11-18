package com.mnasat.nashmi.courier.ui.activity.main

import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.observers.DisposableSingleObserver
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class MainActivityRepo {


    suspend fun getDriverStates(responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getDriverState().await()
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
