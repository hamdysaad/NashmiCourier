package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.source.repositries.BankAccountRepo
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetCreateBankAccountResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetBankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.requests.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.GetMakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.models.responses.BanksListResponse
import com.mnasat.nashmi.courier.domain.models.responses.CreateBankAccountResponse
import com.mnasat.nashmi.courier.presentation.utiles.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.presentation.utiles.default
import retrofit2.Response

class BankAccountViewModel : ViewModel() {

    var repository: BankAccountRepo? = null
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var bankAccountLiveData =
        MutableLiveData<CreateBankAccountResponse>()
    var bankAccountError = MutableLiveData<String>()
    var getBankAccountsLiveData = MutableLiveData<GetBankAccountsResponse>()

    init {
        repository = BankAccountRepo().instance
    }

    fun createBankAccount(request: CreateBankAccountRequest): MutableLiveData<CreateBankAccountResponse> {
        repository!!.createBankAccount(request, object : ResponseListener {
            override fun onFailure() {

            }

            override fun onSuccess(response: Response<*>) {
                val bankAccountResponse = response.body() as GetCreateBankAccountResponse
                bankAccountLiveData.postValue(bankAccountResponse.createBankAccountResponse)
            }

            override fun onFailure(response: Response<*>) {
                bankAccountError.postValue(response.message())

            }
        })
        return bankAccountLiveData
    }

    var deleteBankLiveData: LiveData<BanksListResponse> = repository!!.deleteBankAccountLiveData
    var messageLiveData: LiveData<String> = repository!!.messageLiveData
    fun deleteBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel()
        request.id = bankId
        repository!!.deleteBankAccount(request)
    }

    var primaryLiveData: LiveData<GetMakeBankAsPrimaryResponse> =
        repository!!.primaryBankAccountLiveData

    fun setPrimaryBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel()
        request.id = bankId
        repository!!.setPrimaryBankAccount(request)
    }

    fun getBankAccounts(): MutableLiveData<GetBankAccountsResponse> {
        Log.d("TestingBank ", "getting bank accounts")

        repository!!.getBankAccounts(object : ResponseListener {
            override fun onFailure() {

            }

            override fun onSuccess(response: Response<*>) {
                val bankAccountResponse = response.body() as GetBankAccountsResponse
                getBankAccountsLiveData.postValue(bankAccountResponse)
            }

            override fun onFailure(response: Response<*>) {

            }
        })
        return getBankAccountsLiveData
    }


    var banksLitsLiveData: LiveData<BanksListResponse> = repository!!.banksLitsLiveData
    fun getBanksList() {
        repository!!.getBanksList()
    }


    override fun onCleared() {
        super.onCleared()
        repository?.clearDisposables()
    }

}