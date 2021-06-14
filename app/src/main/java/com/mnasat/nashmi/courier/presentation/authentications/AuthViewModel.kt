package com.mnasat.nashmi.courier.presentation.authentications

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import com.mnasat.nashmi.courier.model.auth.login_with_password.LoginWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordResponse
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberResponse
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

    var userPasswordLiveData: LiveData<SetUserPasswordResponse> = authRepository.userPasswordResponseLiveData
    fun setUserPassword(request: SetUserPasswordModel) {
        authRepository.setUserPassword(request)
    }


    var validatePhoneNumberLiveData: LiveData<ValidatePhoneNumberResponse> = authRepository.validatePhoneNumberLiveData
    fun validatePhoneNumber(request: ValidatePhoneNumberModel) {
        authRepository.validatePhoneNumber(request)
    }


    var changePasswordLiveData: LiveData<ChangePasswordResponse> = authRepository.changePasswordLiveData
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

    var forgetPasswordLiveData: LiveData<SetUserPasswordResponse> = authRepository.forgetPasswordLiveData
    fun forgetPassword(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.forgetPassword(request)
    }

    var loginWithPasswordResponseLiveData: LiveData<ChangePasswordResponse> = authRepository.loginWithPasswordResponseLiveData


    fun loginWithPassword(request: LoginWithPasswordModel) {
        authRepository.loginWithPassword(request)
    }


    var checkPhoneNumberLiveData: LiveData<CheckPhoneNumberWithPasswordResponse> = authRepository.checkPhoneNumberLiveData
    fun checkPhoneNumberWithPassword(request: CheckPhoneNumberWithPasswordModel) {
        authRepository.checkPhoneNumberWithPassword(request)
    }


    var checkHasPasswordLiveData: LiveData<CheckPhoneNumberWithPasswordResponse> = authRepository.checkHasPasswordLiveData
    fun checkHasPassword() {
        authRepository.checkHasPassword()
    }
}