package com.mnasat.nashmi.courier.ui.fragment.notifications

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import com.mnasat.nashmi.repo.remote.retrofit.dto.Notifications.NotificationsResponse
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import java.lang.RuntimeException
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

class NotificationsViewModel : ViewModel() {

    private val PageIndex = 0
    private val PageSize = 50

    val notificationsResponse = MutableLiveData<NotificationsResponse>()
    val errorMesage = MutableLiveData<String>()

    suspend fun getNotifications() {
        if (NetworkingUtils.isNetworkConnected) {
            try {
                withTimeout(TIMEOUT) {
                    val response = ApiManager().networkInterface.getNotifications(PageIndex, PageSize).await()
                    if (response.isSuccessful) {
                        notificationsResponse.postValue(response.body())
                    } else {
                        errorMesage.postValue(response.message())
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

}