package com.mnasat.nashmi.courier.presentation.authentications

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.domain.models.responses.GetChangePasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.domain.models.requests.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.responses.GetCheckPhoneNumberWithPasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.LoginWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.requests.SetUserPasswordModel
import com.mnasat.nashmi.courier.domain.models.responses.GetSetUserPasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.domain.models.responses.GetValidatePhoneNumberResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangePhoneRequest
import com.mnasat.nashmi.courier.domain.models.responses.ChangePhoneResponse
import com.mnasat.nashmi.courier.data.source.repositries.AuthRepository
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.presentation.utiles.FIREBASE_TOKEN
import com.mnasat.nashmi.courier.presentation.utiles.PrefsUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


class AuthViewModel() : ViewModel() {
    private var myJob: Job? = null

    fun prepareFCMToken() {
        myJob = CoroutineScope(Dispatchers.Main).launch {
            FCMManager.prepareFCMToken {
                FastSave.getInstance().saveString(FIREBASE_TOKEN, it)
                PrefsUtils.saveFCMToken(context, it)
            }

        }
    }


    private var authRepository = AuthRepository()
    var errorMessageLiveData: LiveData<String> = authRepository.errorMessageLiveData

    var userPasswordLiveDataGet: LiveData<GetSetUserPasswordResponse> = authRepository.userPasswordResponseLiveDataGet
    fun setUserPassword(request: SetUserPasswordModel) {
        authRepository.setUserPassword(request)
    }


    var getValidatePhoneNumberLiveData: LiveData<GetValidatePhoneNumberResponse> = authRepository.getValidatePhoneNumberLiveData
    fun validatePhoneNumber(request: ValidatePhoneNumberModel) {
        authRepository.validatePhoneNumber(request)
    }


    var getChangePasswordLiveData: LiveData<GetChangePasswordResponse> = authRepository.getChangePasswordLiveData
    fun changePassword(request: ChangeUserPasswordModel) {
        authRepository.changePassword(request)
    }

    var newChangePhoneNumberLiveData: LiveData<ChangePhoneResponse> = authRepository.newChangePhoneLiveData
    fun changePhoneNumber(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.changePhoneNumber(request)
    }

    fun newChangePhoneNumber(request: ChangePhoneRequest) {
        authRepository.newChangePhone(request)
    }

    var forgetPasswordLiveDataGet: LiveData<GetSetUserPasswordResponse> = authRepository.forgetPasswordLiveDataGet
    fun forgetPassword(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.forgetPassword(request)
    }

    var loginWithPasswordResponseLiveDataGet: LiveData<GetChangePasswordResponse> = authRepository.loginWithPasswordResponseLiveDataGet


    fun loginWithPassword(request: LoginWithPasswordModel) {
        authRepository.loginWithPassword(request)
    }


    var getCheckPhoneNumberLiveData: LiveData<GetCheckPhoneNumberWithPasswordResponse> = authRepository.getCheckPhoneNumberLiveData
    fun checkPhoneNumberWithPassword(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.checkPhoneNumberWithPassword(request)
    }


    var getCheckHasPasswordLiveData: LiveData<GetCheckPhoneNumberWithPasswordResponse> = authRepository.getCheckHasPasswordLiveData
    fun checkHasPassword() {
        authRepository.checkHasPassword()
    }
}