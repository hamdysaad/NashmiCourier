package com.mnasat.nashmi.courier.ui.activity.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App_base.auth.Auth
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import com.mnasat.nashmi.courier.model.auth.login_with_password.LoginWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordResponse
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberResponse
import com.mnasat.nashmi.courier.model.changePhone.ChangePhoneRequest
import com.mnasat.nashmi.courier.model.changePhone.ChangePhoneResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response


class AuthRepository : KoinComponent {

    val auth : Auth by inject()

    private val disposables = CompositeDisposable()
    var _errorMessageLiveData: MutableLiveData<String> = MutableLiveData()
    var errorMessageLiveData: LiveData<String> = _errorMessageLiveData


    var _userPasswordResponseLiveData: MutableLiveData<SetUserPasswordResponse> = MutableLiveData()
    var userPasswordResponseLiveData: LiveData<SetUserPasswordResponse> = _userPasswordResponseLiveData

    fun setUserPassword(request: SetUserPasswordModel) {
        ApiManager().networkInterface.setUserPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<SetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<SetUserPasswordResponse>) {
                        val userPasswordResponse = response.body()
                        when {
                            response.isSuccessful ->  {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = userPasswordResponse?.response?.accessToken
                                    it.refreshToken  = userPasswordResponse?.response?.refreshToken
                                })
                                _userPasswordResponseLiveData.postValue(userPasswordResponse)
                            }
                            else -> _errorMessageLiveData.postValue(userPasswordResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _validatePhoneNumberResponseLiveData: MutableLiveData<ValidatePhoneNumberResponse> = MutableLiveData()
    var validatePhoneNumberLiveData: LiveData<ValidatePhoneNumberResponse> = _validatePhoneNumberResponseLiveData

    fun validatePhoneNumber(request: ValidatePhoneNumberModel) {
        ApiManager().networkInterface.validatePhoneNumber(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ValidatePhoneNumberResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<ValidatePhoneNumberResponse>) {
                        val validatePhoneNumberResponse = response.body()
                        when {
                            response.isSuccessful -> _validatePhoneNumberResponseLiveData.postValue(validatePhoneNumberResponse)
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _checkPhoneWithPasswordResponseLiveData: MutableLiveData<CheckPhoneNumberWithPasswordResponse> = MutableLiveData()
    var checkPhoneNumberLiveData: LiveData<CheckPhoneNumberWithPasswordResponse> = _checkPhoneWithPasswordResponseLiveData

    fun checkPhoneNumberWithPassword(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.checkPhoneNumberWithPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<CheckPhoneNumberWithPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<CheckPhoneNumberWithPasswordResponse>) {
                        val validatePhoneNumberResponse = response.body()
                        when {
                            response.isSuccessful -> _checkPhoneWithPasswordResponseLiveData.postValue(validatePhoneNumberResponse)
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _changePhoneNumberResponseLiveData: MutableLiveData<SetUserPasswordResponse> = MutableLiveData()
    var newChangePhoneLiveData: MutableLiveData<ChangePhoneResponse> = MutableLiveData()
    var changePhoneNumberLiveData: LiveData<SetUserPasswordResponse> = _changePhoneNumberResponseLiveData

    fun changePhoneNumber(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.changePhoneNumber(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<SetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<SetUserPasswordResponse>) {
                        val validatePhoneNumberResponse = response.body()
                        when {
                            response.isSuccessful -> {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = validatePhoneNumberResponse?.response?.accessToken
                                    it.refreshToken  = validatePhoneNumberResponse?.response?.refreshToken
                                })

                                _changePhoneNumberResponseLiveData.postValue(validatePhoneNumberResponse)
                            }
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    fun newChangePhone(request: ChangePhoneRequest) {
        ApiManager().networkInterface.newChangePhoneNumber(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ChangePhoneResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<ChangePhoneResponse>) {
                        val validatePhoneNumberResponse = response.body()
                        when {
                            response.isSuccessful -> {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = validatePhoneNumberResponse?.response?.access_token
                                    it.refreshToken  = validatePhoneNumberResponse?.response?.refreshToken
                                })

                                newChangePhoneLiveData.postValue(validatePhoneNumberResponse)
                            }
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }






    var _forgetPasswordResponseLiveData: MutableLiveData<SetUserPasswordResponse> = MutableLiveData()
    var forgetPasswordLiveData: LiveData<SetUserPasswordResponse> = _forgetPasswordResponseLiveData

    fun forgetPassword(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.forgetPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<SetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<SetUserPasswordResponse>) {
                        val validatePhoneNumberResponse = response.body()
                        when {
                            response.isSuccessful -> {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = validatePhoneNumberResponse?.response?.accessToken
                                    it.refreshToken  = validatePhoneNumberResponse?.response?.refreshToken
                                })

                                _forgetPasswordResponseLiveData.postValue(validatePhoneNumberResponse)
                            }
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _checkHasPasswordResponseLiveData: MutableLiveData<CheckPhoneNumberWithPasswordResponse> = MutableLiveData()
    var checkHasPasswordLiveData: LiveData<CheckPhoneNumberWithPasswordResponse> = _checkHasPasswordResponseLiveData

    fun checkHasPassword() {
        ApiManager().networkInterface.checkHasPassword()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<CheckPhoneNumberWithPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<CheckPhoneNumberWithPasswordResponse>) {
                        val checkHasResponse = response.body()
                        when {
                            response.isSuccessful -> _checkHasPasswordResponseLiveData.postValue(checkHasResponse)
                            else -> _errorMessageLiveData.postValue(checkHasResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _changePasswordResponseLiveData: MutableLiveData<ChangePasswordResponse> = MutableLiveData()
    var changePasswordLiveData: LiveData<ChangePasswordResponse> = _changePasswordResponseLiveData

    fun changePassword(request: ChangeUserPasswordModel) {
        ApiManager().networkInterface.changePassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ChangePasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<ChangePasswordResponse>) {
                        val changePasswordResponse = response.body()
                        when {
                            response.isSuccessful -> {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = changePasswordResponse?.response?.accessToken
                                    it.refreshToken  = changePasswordResponse?.response?.refreshToken
                                })

                                _changePasswordResponseLiveData.postValue(changePasswordResponse)
                            }
                            else -> _errorMessageLiveData.postValue(changePasswordResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _loginWithPasswordResponseLiveData: MutableLiveData<ChangePasswordResponse> = MutableLiveData()
    var loginWithPasswordResponseLiveData: LiveData<ChangePasswordResponse> = _loginWithPasswordResponseLiveData

    fun loginWithPassword(request: LoginWithPasswordModel) {
        ApiManager().networkInterface.loginWithPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<ChangePasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<ChangePasswordResponse>) {
                        val changePasswordResponse = response.body()
                        when {
                            response.isSuccessful -> {

                                //Save Access token
                                auth.saveAuthData(auth.getAuthData()?.also {
                                    it.accessToken  = changePasswordResponse?.response?.accessToken
                                    it.refreshToken  = changePasswordResponse?.response?.refreshToken
                                })

                                _loginWithPasswordResponseLiveData.postValue(changePasswordResponse)
                            }
                            else -> _errorMessageLiveData.postValue(changePasswordResponse?.message)
                        }


                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }

}