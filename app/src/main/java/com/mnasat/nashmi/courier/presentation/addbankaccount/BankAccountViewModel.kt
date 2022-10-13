package com.mnasat.nashmi.courier.presentation.addbankaccount

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.data.repositories.repositries.BankAccountRepo
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.BankAccountUseCase
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.DeleteBankAccountUseCase
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case.SetBankAccountPrimaryUseCase
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.responses.CreateBankAccountResponse
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.MainBankAccountUiState
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class BankAccountViewModel @Inject constructor(
    private val bankAccountRepo: BankAccountRepo,
    private val bankAccountUseCase: BankAccountUseCase,
    private val setBankAccountPrimaryUseCase: SetBankAccountPrimaryUseCase,
    private val deleteBankAccountUseCase: DeleteBankAccountUseCase
) : ViewModel() {

    var createBankAccountLiveData = MutableLiveData<Resource<CreateBankAccountResponse>>()
    var getBankListLiveData = MutableLiveData<Resource<List<BanksList>?>>()

    val bankAccountsFlowState =
        MutableStateFlow<PagingData<MainBankAccountUiState>>(PagingData.empty())

    val actionBankAccountsFlowState =
        MutableStateFlow<Resource<BankAccountModel>>(Resource.empty())

    fun getBankAccountsList(type: Int, coroutineScope: CoroutineScope) {
        bankAccountUseCase.getBankAccounts(Dispatchers.IO, type, coroutineScope).onEach {
            bankAccountsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }


    fun createBankAccount(request: CreateBankAccountRequest) {

        createBankAccountLiveData.postValue(
            Resource(
                status = Status.LOADING
            )
        )
        object : CallDeferedDataLayer<CreateBankAccountResponse>() {
            override fun fetchData(): Deferred<Response<CreateBankAccountResponse>> {
                return bankAccountRepo.createBankAccountAsync(request)
            }

            override fun onError(messageError: DataLayerError) {
            }

            override fun onFetchSuccess(response: CreateBankAccountResponse?) {
                createBankAccountLiveData.postValue(
                    Resource(
                        status = Status.SUCCESS,
                        data = response
                    )
                )
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                createBankAccountLiveData.postValue(
                    Resource.error(getErrorMessage(errorBody))
                )
                return super.onFetchErrorFromBody(errorBody)
            }
        }


    }

    fun getErrorMessage(errorBody: String?): String? {
        val infoObject = JSONObject(errorBody)
        return infoObject.getString("message")
    }

    fun deleteBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel(bankId)
        deleteBankAccountUseCase.invoke(Dispatchers.IO, request)
            .catch { }.onEach {
                actionBankAccountsFlowState.value = it
            }.launchIn(viewModelScope)
    }


    fun setPrimaryBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel(bankId)
        setBankAccountPrimaryUseCase.invoke(Dispatchers.IO, request)
            .catch { }.onEach {
                actionBankAccountsFlowState.value = it
            }.launchIn(viewModelScope)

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