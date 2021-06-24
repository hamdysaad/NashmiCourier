package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.requests.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.*
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Deferred
import retrofit2.Response

const val PAGE_INDEX = 1
const val PAGE_SIZE = 10
class BankAccountRepo(val apiServices: ApiEndpointInterface) {
    private val disposables = CompositeDisposable()

    fun createBankAccountAsync(request: CreateBankAccountRequest): Deferred<BaseResponse<CreateBankAccountResponse>> {
        return  apiServices.createBankAccountAsync(request)
    }


    fun getBankAccountsAsync(): Deferred<BaseResponse<BankAccountsResponse>> {
      return  apiServices.getBankAccountAsync(PAGE_INDEX, PAGE_SIZE)
    }


    var _banksListLiveData : MutableLiveData<BanksListResponse> = MutableLiveData()
    var banksLitsLiveData :LiveData<BanksListResponse> = _banksListLiveData

    fun getBanksListAsync(): Deferred<BaseResponse<List<BanksList>?>> {
       return apiServices.getBanksListAsync(HashMap<String , Any>().apply { put("isActive" , true) })

//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(object : Observer<Response<BanksListResponse>> {
//                    override fun onComplete() {
//
//                    }
//
//                    override fun onSubscribe(d: Disposable) {
//                        disposables.add(d)
//                    }
//
//                    override fun onNext(response: Response<BanksListResponse>) {
//                        val banksListResponse = response.body()
//                        _banksListLiveData.postValue(banksListResponse)
//
//                    }
//
//                    override fun onError(e: Throwable) {
//                        e.printStackTrace()
//                    }
//                })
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




    var _primaryBankAccountLiveData : MutableLiveData<GetMakeBankAsPrimaryResponse> = MutableLiveData()
    var primaryBankAccountLiveData :LiveData<GetMakeBankAsPrimaryResponse> = _primaryBankAccountLiveData
    fun setPrimaryBankAccount(request : SetBankAccAsPrimaryModel) {
        ApiManager().networkInterface.setPrimaryBankAccount(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<Response<GetMakeBankAsPrimaryResponse>> {
                    override fun onComplete() {

                    }

                    override fun onSubscribe(d: Disposable) {
                        disposables.add(d)
                    }

                    override fun onNext(response: Response<GetMakeBankAsPrimaryResponse>) {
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