package com.mnasat.nashmi.courier.ui.activity.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LoginViewModel(application: Application) : AndroidViewModel(application), KoinComponent {

    val auth: Auth by inject()

    var tokenMutableLiveData = MutableLiveData<String>().default("")
    var refreshTokenMutableLiveData = MutableLiveData<String>().default("")

    val isLogin = MutableLiveData<String>()
    val status = MutableLiveData<String>()
    val isFCMTokenSent = MutableLiveData<Boolean>()
    val isComplete = MutableLiveData<Boolean>()
    val isActivated = MutableLiveData<Boolean>()
    val isSuspended = MutableLiveData<Boolean>()
    val observableLoginResponse = MutableLiveData<LoginResponse>()
    private val context = getApplication<Application>().applicationContext
    private var myJob: Job? = null


    fun addUser(user: User, verificationId: String? = null) {

        val loginRequest = LoginRequest()
        loginRequest.phoneNumber = user.phoneNumber
        loginRequest.userType = USER_TYPE
        loginRequest.deviceType = DEVICE_TYPE
        if (verificationId?.isNotEmpty() == true)
            loginRequest.userVerificationId = verificationId

        myJob = CoroutineScope(Dispatchers.Main).launch {
            //call retrofit
            FCMManager.prepareFCMToken {
                loginRequest.fcmToken = it
                PrefsUtils.saveFCMToken(context, it)
                FastSave.getInstance().saveString(FIREBASE_TOKEN, it)
            }
            val call: Call<LoginResponse> = ApiManager().networkInterface.login(loginRequest)
            call.enqueue(object : Callback<LoginResponse> {
                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.body() != null) {
                        val loginResponse: LoginResponse = response.body()!!

                        if (loginResponse.response != null)
                            Log.d("LoginViewModel", "response: " + loginResponse?.response?.isComplete)
                        Log.d("LoginViewModel", "fcmToken: " + loginRequest.fcmToken)
                        //case response fail display error message from backend
                        if (loginResponse.status == "Failure") {
                            Log.e("LoginTag", loginResponse.message)
                            status.value = loginResponse.status
                            isLogin.value = loginResponse.message
                            isFCMTokenSent.value = false

                            return
                        }

                        //update token and it will update ui
                        tokenMutableLiveData.value = loginResponse.response.access_token
                        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, loginResponse.response.access_token)
                        Log.d("LoginViewModel", "access token: " + loginResponse.response.access_token)


                        refreshTokenMutableLiveData.value = loginResponse.response.refreshToken
                        FastSave.getInstance().saveString(REFRESH_TOKEN, loginResponse.response.refreshToken)
                        Log.d("LoginViewModel", "refresh token: " + loginResponse.response.refreshToken)


                        //Save Access token
                        auth.saveAuthData(auth.getAuthData()?.also {
                            it.accessToken = loginResponse.response.access_token
                            it.refreshToken = loginResponse.response.refreshToken
                        })



                        isLogin.value = loginResponse.message
                        observableLoginResponse.value = loginResponse
                        isFCMTokenSent.value = true
                        isComplete.value = loginResponse.response.isComplete
                        isActivated.value = loginResponse.response.isActivated
                        isSuspended.value = loginResponse.response.isSuspended

                    }
                }
            })
        }
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }

}