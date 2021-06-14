package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.source.repositries.BankAccountRepo
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.GetBankAccountsResponse
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.models.responses.BanksListResponse
import com.mnasat.nashmi.courier.presentation.utiles.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.presentation.utiles.default
import retrofit2.Response

class BankAccountViewModel : ViewModel() {

    var repository: BankAccountRepo? = null
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var bankAccountLiveData =
        MutableLiveData<com.mnasat.nashmi.courier.model.bank_account.create_bank_account.Response>()
    var bankAccountError = MutableLiveData<String>()
    var getBankAccountsLiveData = MutableLiveData<GetBankAccountsResponse>()

    init {
        repository = BankAccountRepo().instance
    }

    fun createBankAccount(request: BankAccountModel): MutableLiveData<com.mnasat.nashmi.courier.model.bank_account.create_bank_account.Response> {
        repository!!.createBankAccount(request, object : ResponseListener {
            override fun onFailure() {

            }

            override fun onSuccess(response: Response<*>) {
                val bankAccountResponse = response.body() as CreateBankAccountResponse
                bankAccountLiveData.postValue(bankAccountResponse.response)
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

    var primaryLiveData: LiveData<SetBankAccAsPrimaryResponse> =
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