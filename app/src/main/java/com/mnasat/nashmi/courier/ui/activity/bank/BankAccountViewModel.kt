package com.mnasat.nashmi.courier.ui.activity.bank

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.GetBankAccountsResponse
import com.mnasat.nashmi.courier.utilis.*
import retrofit2.Response

class BankAccountViewModel : ViewModel() {

    var repository :BankAccountRepo? =null
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var bankAccountLiveData = MutableLiveData<com.mnasat.nashmi.courier.model.bank_account.create_bank_account.Response>()
    var getBankAccountsLiveData = MutableLiveData<GetBankAccountsResponse>()

    init {
        repository = BankAccountRepo().instance
    }

    fun createBankAccount(request: BankAccountModel): MutableLiveData<com.mnasat.nashmi.courier.model.bank_account.create_bank_account.Response> {
        repository!!.createBankAccount(request,object :ResponseListener{
            override fun onFailure() {

            }

            override fun onSuccess(response: Response<*>) {
                val bankAccountResponse = response.body() as CreateBankAccountResponse
                bankAccountLiveData.postValue(bankAccountResponse.response)
            }

            override fun onFailure(response: Response<*>) {

            }
        })
        return bankAccountLiveData
    }


    fun getBankAccounts(): MutableLiveData<GetBankAccountsResponse> {
        repository!!.getBankAccounts(object :ResponseListener{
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

    override fun onCleared() {
        super.onCleared()
        repository?.clearDisposables()
    }

}