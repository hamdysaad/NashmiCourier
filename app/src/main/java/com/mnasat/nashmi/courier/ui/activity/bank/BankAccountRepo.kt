package com.mnasat.nashmi.courier.ui.activity.bank

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.GetBankAccountsResponse
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryResponse
import com.mnasat.nashmi.courier.model.banks_list.BanksListResponse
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

const val PAGE_INDEX = 1
const val PAGE_SIZE = 10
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




    fun getBankAccounts(responseListener: ResponseListener) {
        ApiManager().networkInterface.getBankAccount(PAGE_INDEX, PAGE_SIZE)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetBankAccountsResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<GetBankAccountsResponse>) {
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


    var _banksListLiveData : MutableLiveData<BanksListResponse> = MutableLiveData()
    var banksLitsLiveData :LiveData<BanksListResponse> = _banksListLiveData

    fun getBanksList(){
        ApiManager().networkInterface.getBanksList()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<BanksListResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<BanksListResponse>) {
                        val banksListResponse = response.body()
                        _banksListLiveData.postValue(banksListResponse)

                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })
    }


    var _deleteBankAccountLiveData : MutableLiveData<BanksListResponse> = MutableLiveData()
    var deleteBankAccountLiveData :LiveData<BanksListResponse> = _deleteBankAccountLiveData

    var messageLiveData : MutableLiveData<String> = MutableLiveData()

    fun deleteBankAccount(request : SetBankAccAsPrimaryModel) {
        ApiManager().networkInterface.deleteBankAccount(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<BanksListResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<BanksListResponse>) {
                        if (response.body() != null) {
                            val deleteBankAccountResponse = response.body() as BanksListResponse
                            _deleteBankAccountLiveData.postValue(deleteBankAccountResponse)
                            if (response.code() != 200) {
                                messageLiveData.postValue(deleteBankAccountResponse.message)
                            }
                        }
                    }

                    override fun onError(e: Throwable) {
                        e.printStackTrace()
                    }
                })
    }




    var _primaryBankAccountLiveData : MutableLiveData<SetBankAccAsPrimaryResponse> = MutableLiveData()
    var primaryBankAccountLiveData :LiveData<SetBankAccAsPrimaryResponse> = _primaryBankAccountLiveData
    fun setPrimaryBankAccount(request : SetBankAccAsPrimaryModel) {
        ApiManager().networkInterface.setPrimaryBankAccount(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<SetBankAccAsPrimaryResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<SetBankAccAsPrimaryResponse>) {
                        val response = response.body()
                        _primaryBankAccountLiveData.postValue(response)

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