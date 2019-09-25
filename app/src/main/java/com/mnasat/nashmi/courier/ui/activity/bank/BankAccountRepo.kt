package com.mnasat.nashmi.courier.ui.activity.bank

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.model.regions.RegionsBaseResponse
import com.mnasat.nashmi.courier.utilis.IS_TOKEN_REFRESHED
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import retrofit2.Response

class BankAccountRepo {
    private val disposables = CompositeDisposable()
    private var repository: BankAccountRepo? = null


    val instance: BankAccountRepo?
        get() {
            if (repository == null) {
                repository = BankAccountRepo()
            }
            return repository
        }


    fun createBankAccount(request: BankAccountModel, responseListener: ResponseListener) {
        ApiManager().networkInterface.createBankAccount(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<CreateBankAccountResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<CreateBankAccountResponse>) {
                        val statusCode = response.code()
                        if (statusCode == 200) {
                            responseListener.onSuccess(response)
                        } else if (statusCode != 500) {
                            if (FastSave.getInstance().getString(IS_TOKEN_REFRESHED, "") == "false") {
                                return
                            }
                        } else {
                            responseListener.onFailure()
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })
    }


    fun clearDisposables() {
        disposables.dispose()
    }
}