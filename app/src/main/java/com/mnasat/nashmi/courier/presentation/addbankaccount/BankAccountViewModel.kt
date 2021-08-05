package com.mnasat.nashmi.courier.presentation.addbankaccount

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.source.repositries.BankAccountRepo
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.requests.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.BankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.responses.BanksList
import com.mnasat.nashmi.courier.domain.models.responses.CreateBankAccountResponse
import com.mnasat.nashmi.courier.domain.models.responses.MakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class BankAccountViewModel(private val bankAccountRepo: BankAccountRepo) : ViewModel() {

    var createBankAccountLiveData = MutableLiveData<Resource<CreateBankAccountResponse>>()
    var getBankAccountsLiveData = MutableLiveData<Resource<BankAccountsResponse>>()
    var getBankListLiveData = MutableLiveData<Resource<List<BanksList>?>>()

    var deleteBankLiveData = MutableLiveData<Resource<Int>>()
    var setBankAccountAsPrimaryLiveData = MutableLiveData<Resource<MakeBankAsPrimaryResponse>>()


    fun createBankAccount(request: CreateBankAccountRequest) {

        createBankAccountLiveData.postValue(
            Resource(
                status = Status.LOADING
            )
        )
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val createBankAccountResponse =
                    bankAccountRepo.createBankAccountAsync(request).await()

                if (createBankAccountResponse.status.equals(STATUS_SUCCESS, true))
                    createBankAccountLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = createBankAccountResponse.response
                        )
                    )
                else
                    createBankAccountLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = createBankAccountResponse.message
                        )
                    )
            } catch (e: Exception) {
                createBankAccountLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = R.string.anErrorOccured.toString()
                    )
                )
            }

        }


    }


    fun deleteBankAccount(bankId: String, position: Int) {
        deleteBankLiveData.postValue(Resource(status = Status.LOADING))
        val request = SetBankAccAsPrimaryModel(bankId)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val deleteBankAccountResponse =
                    bankAccountRepo.deleteBankAccountAsync(request).await()
                if (deleteBankAccountResponse.status.equals(STATUS_SUCCESS, true))
                    deleteBankLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = position
                        )
                    )
                else
                    deleteBankLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = deleteBankAccountResponse.message
                        )
                    )
            } catch (e: Exception) {
                deleteBankLiveData.postValue(Resource(status = Status.ERROR))
            }
        }
    }


    fun setPrimaryBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel(bankId)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val setBankAccountAsPrimaryResponse =
                    bankAccountRepo.setPrimaryBankAccountAsync(request).await()
                if (setBankAccountAsPrimaryResponse.status.equals(STATUS_SUCCESS, true))
                    setBankAccountAsPrimaryLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = setBankAccountAsPrimaryResponse.response
                        )
                    )
                else
                    setBankAccountAsPrimaryLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            message = setBankAccountAsPrimaryResponse.message
                        )
                    )
            } catch (e: Exception) {
                setBankAccountAsPrimaryLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = R.string.anErrorOccured.toString()
                    )
                )
            }
        }
    }

    fun getBankAccounts() {
        Timber.d("getting bank accounts")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                getBankAccountsLiveData.postValue(Resource(status = Status.LOADING))

                val getBankAccountsResponse = bankAccountRepo.getBankAccountsAsync().await()

                if (getBankAccountsResponse.status.equals(STATUS_SUCCESS, true))
                    getBankAccountsLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = getBankAccountsResponse.response
                        )
                    )
                else
                    getBankAccountsLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = getBankAccountsResponse.message
                        )
                    )
            } catch (e: Exception) {
                getBankAccountsLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = R.string.anErrorOccured.toString()
                    )
                )
            }
        }

    }


    fun getBanksList() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val getBankListResponse = bankAccountRepo.getBanksListAsync().await()

                if (getBankListResponse.status.equals(STATUS_SUCCESS, true))
                    getBankListLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = getBankListResponse.response
                        )
                    )
                else
                    getBankListLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = getBankListResponse.message
                        )
                    )

            } catch (e: Exception) {
                createBankAccountLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = R.string.anErrorOccured.toString()
                    )
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        bankAccountRepo.clearDisposables()
    }

}