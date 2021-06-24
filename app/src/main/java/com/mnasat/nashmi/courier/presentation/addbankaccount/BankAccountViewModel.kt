package com.mnasat.nashmi.courier.presentation.addbankaccount

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.source.repositries.BankAccountRepo
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.requests.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.utiles.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import com.mnasat.nashmi.courier.presentation.utiles.default
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class BankAccountViewModel(private val bankAccountRepo: BankAccountRepo) : ViewModel() {

    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var createBankAccountLiveData = MutableLiveData< Resource<CreateBankAccountResponse> >()
    var getBankAccountsLiveData = MutableLiveData<Resource<BankAccountsResponse>>()
    var getBankListLiveData = MutableLiveData<Resource<List<BanksList>?>>()

    var deleteBankLiveData: LiveData<BanksListResponse> = bankAccountRepo.deleteBankAccountLiveData
    var messageLiveData: LiveData<String> = bankAccountRepo.messageLiveData
    var primaryLiveData: LiveData<GetMakeBankAsPrimaryResponse> = bankAccountRepo.primaryBankAccountLiveData
    var banksLitsLiveData: LiveData<BanksListResponse> = bankAccountRepo.banksLitsLiveData


    fun createBankAccount(request: CreateBankAccountRequest) {
        CoroutineScope(Dispatchers.IO).launch {
            val createBankAccountResponse =   bankAccountRepo.createBankAccountAsync(request).await()

            if (createBankAccountResponse.status.equals(STATUS_SUCCESS,true))
                createBankAccountLiveData.postValue(Resource(status = Status.SUCCESS,data = createBankAccountResponse.response))
            else
                createBankAccountLiveData.postValue(Resource(status = Status.ERROR,message = createBankAccountResponse.message))
        }

    }


    fun deleteBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel()
        request.id = bankId
        bankAccountRepo.deleteBankAccount(request)
    }


    fun setPrimaryBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel()
        request.id = bankId
        bankAccountRepo.setPrimaryBankAccount(request)
    }

        fun getBankAccounts() {
        Timber.d("getting bank accounts")
        CoroutineScope(Dispatchers.IO).launch {
            val getBankAccountsResponse =   bankAccountRepo.getBankAccountsAsync().await()

            if (getBankAccountsResponse.status.equals(STATUS_SUCCESS,true))
                getBankAccountsLiveData.postValue(Resource(status = Status.SUCCESS,data = getBankAccountsResponse.response))
            else
                getBankAccountsLiveData.postValue(Resource(status = Status.ERROR,message = getBankAccountsResponse.message))
        }
    }



    fun getBanksList() {
        CoroutineScope(Dispatchers.IO).launch {
            val getBankListResponse =   bankAccountRepo.getBanksListAsync().await()

            if (getBankListResponse.status.equals(STATUS_SUCCESS,true))
                getBankListLiveData.postValue(Resource(status = Status.SUCCESS,data = getBankListResponse.response))
            else
                getBankListLiveData.postValue(Resource(status = Status.ERROR,message = getBankListResponse.message))
        }
    }

    override fun onCleared() {
        super.onCleared()
        bankAccountRepo.clearDisposables()
    }

}