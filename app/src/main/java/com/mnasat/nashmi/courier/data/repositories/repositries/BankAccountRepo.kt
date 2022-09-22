package com.mnasat.nashmi.courier.data.repositories.repositries

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BankAccountsResponse
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksListResponse
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount.MakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.*
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.Deferred
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

const val PAGE_INDEX = 1
const val PAGE_SIZE = 10
@Singleton
class BankAccountRepo @Inject constructor(val apiServices: ApiServices) {
    private val disposables = CompositeDisposable()

    fun createBankAccountAsync(request: CreateBankAccountRequest): Deferred<Response<CreateBankAccountResponse>> {
        return  apiServices.createBankAccountAsync(request)
    }


    fun getBankAccountsAsync(): Deferred<BaseResponse<BankAccountsResponse>> {
      return  apiServices.getBankAccountAsync(PAGE_INDEX, PAGE_SIZE)
    }


    fun getBanksListAsync(): Deferred<BaseResponse<List<BanksList>?>> {
       return apiServices.getBanksListAsync(HashMap<String , Any>().apply { put("isActive" , true) })
    }


    var _deleteBankAccountLiveData : MutableLiveData<BanksListResponse> = MutableLiveData()
    var deleteBankAccountLiveData :LiveData<BanksListResponse> = _deleteBankAccountLiveData

    var messageLiveData : MutableLiveData<String> = MutableLiveData()

    fun deleteBankAccountAsync(request : SetBankAccAsPrimaryModel): Deferred<BaseResponse<List<BanksList>?>> {
       return  apiServices.deleteBankAccountAsync(request)
    }

    fun setPrimaryBankAccountAsync(request : SetBankAccAsPrimaryModel): Deferred<BaseResponse<MakeBankAsPrimaryResponse>> {
       return  apiServices.setPrimaryBankAccountAsync(request)
    }


    fun clearDisposables() {
        disposables.dispose()
    }
}