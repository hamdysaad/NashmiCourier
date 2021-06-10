package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class BalanceRepo {


    private var repository: BalanceRepo? = null

    val instance: BalanceRepo?
        get() {
            if (repository == null) {
                repository = BalanceRepo()
            }
            return repository
        }

    suspend fun getOrdersPerYear(currentYear: String, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getOrdersPerYear(currentYear).await()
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


    suspend fun getOrdersPerWeek(dateFrom: String, dateTo: String, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getOrdersPerWeek(dateFrom, dateTo).await()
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

    suspend fun getOrdersPerDay(createdAt: String, responseListener: ResponseListener) {
        try {
            withTimeout(TIMEOUT) {
                val result = ApiManager().networkInterface.getOrdersPerDay(createdAt).await()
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
}