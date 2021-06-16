package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App_base.auth.Auth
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
import com.mnasat.nashmi.courier.data.remote.ApiManager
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


    var _userPasswordResponseLiveDataGet: MutableLiveData<GetSetUserPasswordResponse> = MutableLiveData()
    var userPasswordResponseLiveDataGet: LiveData<GetSetUserPasswordResponse> = _userPasswordResponseLiveDataGet

    fun setUserPassword(request: SetUserPasswordModel) {
        ApiManager().networkInterface.setUserPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetSetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetSetUserPasswordResponse>) {
                        val userPasswordResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful ->  {
                                _userPasswordResponseLiveDataGet.postValue(userPasswordResponse)
                            }
                            else -> _errorMessageLiveData.postValue(userPasswordResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _Get_validatePhoneNumberResponseLiveData: MutableLiveData<GetValidatePhoneNumberResponse> = MutableLiveData()
    var getValidatePhoneNumberLiveData: LiveData<GetValidatePhoneNumberResponse> = _Get_validatePhoneNumberResponseLiveData

    fun validatePhoneNumber(request: ValidatePhoneNumberModel) {
        ApiManager().networkInterface.validatePhoneNumber(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetValidatePhoneNumberResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetValidatePhoneNumberResponse>) {
                        val validatePhoneNumberResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> _Get_validatePhoneNumberResponseLiveData.postValue(validatePhoneNumberResponse)
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _Get_checkPhoneWithPasswordResponseLiveData: MutableLiveData<GetCheckPhoneNumberWithPasswordResponse> = MutableLiveData()
    var getCheckPhoneNumberLiveData: LiveData<GetCheckPhoneNumberWithPasswordResponse> = _Get_checkPhoneWithPasswordResponseLiveData

    fun checkPhoneNumberWithPassword(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.checkPhoneNumberWithPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetCheckPhoneNumberWithPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetCheckPhoneNumberWithPasswordResponse>) {
                        val validatePhoneNumberResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> _Get_checkPhoneWithPasswordResponseLiveData.postValue(validatePhoneNumberResponse)
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _changePhoneNumberResponseLiveDataGet: MutableLiveData<GetSetUserPasswordResponse> = MutableLiveData()
    var newChangePhoneLiveData: MutableLiveData<ChangePhoneResponse> = MutableLiveData()
    var changePhoneNumberLiveData: LiveData<GetSetUserPasswordResponse> = _changePhoneNumberResponseLiveDataGet

    fun changePhoneNumber(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.changePhoneNumber(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetSetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetSetUserPasswordResponse>) {
                        val validatePhoneNumberResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> {
                                _changePhoneNumberResponseLiveDataGet.postValue(validatePhoneNumberResponse)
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






    var _forgetPasswordResponseLiveDataGet: MutableLiveData<GetSetUserPasswordResponse> = MutableLiveData()
    var forgetPasswordLiveDataGet: LiveData<GetSetUserPasswordResponse> = _forgetPasswordResponseLiveDataGet

    fun forgetPassword(request: CheckPhoneNumberWithPasswordModel) {
        ApiManager().networkInterface.forgetPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetSetUserPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetSetUserPasswordResponse>) {
                        val validatePhoneNumberResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> {
                                _forgetPasswordResponseLiveDataGet.postValue(validatePhoneNumberResponse)
                            }
                            else -> _errorMessageLiveData.postValue(validatePhoneNumberResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _Get_checkHasPasswordResponseLiveData: MutableLiveData<GetCheckPhoneNumberWithPasswordResponse> = MutableLiveData()
    var getCheckHasPasswordLiveData: LiveData<GetCheckPhoneNumberWithPasswordResponse> = _Get_checkHasPasswordResponseLiveData

    fun checkHasPassword() {
        ApiManager().networkInterface.checkHasPassword()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetCheckPhoneNumberWithPasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetCheckPhoneNumberWithPasswordResponse>) {
                        val checkHasResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> _Get_checkHasPasswordResponseLiveData.postValue(checkHasResponse)
                            else -> _errorMessageLiveData.postValue(checkHasResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _Get_changePasswordResponseLiveData: MutableLiveData<GetChangePasswordResponse> = MutableLiveData()
    var getChangePasswordLiveData: LiveData<GetChangePasswordResponse> = _Get_changePasswordResponseLiveData

    fun changePassword(request: ChangeUserPasswordModel) {
        ApiManager().networkInterface.changePassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetChangePasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetChangePasswordResponse>) {
                        val changePasswordResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> {
                                _Get_changePasswordResponseLiveData.postValue(changePasswordResponse)
                            }
                            else -> _errorMessageLiveData.postValue(changePasswordResponse?.message)
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()

                    }

                })

    }


    var _loginWithPasswordResponseLiveDataGet: MutableLiveData<GetChangePasswordResponse> = MutableLiveData()
    var loginWithPasswordResponseLiveDataGet: LiveData<GetChangePasswordResponse> = _loginWithPasswordResponseLiveDataGet

    fun loginWithPassword(request: LoginWithPasswordModel) {
        ApiManager().networkInterface.loginWithPassword(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetChangePasswordResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(responseGet: Response<GetChangePasswordResponse>) {
                        val changePasswordResponse = responseGet.body()
                        when {
                            responseGet.isSuccessful -> {
                                _loginWithPasswordResponseLiveDataGet.postValue(changePasswordResponse)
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