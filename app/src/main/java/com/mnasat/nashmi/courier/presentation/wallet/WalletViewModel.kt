package com.mnasat.nashmi.courier.presentation.wallet

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.data.source.repositries.WalletRepo
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.domain.finance.wallet.use_case.GetWalletTransactionsUseCase
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.domain.usecases.wallet.GetChargeWalletConfiguration
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.WalletTransactionsUiStateItem
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import retrofit2.Response

class WalletViewModel(
    val getChargeWalletConfiguration: GetChargeWalletConfiguration,
    private val walletUseCase: GetWalletTransactionsUseCase,

    ) : ViewModel() {

    val transactionsFlowState = MutableStateFlow<PagingData<WalletTransactionsUiStateItem>>(
        PagingData.empty()
    )
    val recentTransactionsFlowState =
        MutableStateFlow<Resource<MutableList<WalletTransactionsUiStateItem>>>(Resource.empty())

    companion object {
        var TAG = WalletViewModel::class.java.simpleName
    }

    val repo = WalletRepo()

    val transactionHistoryResponse = MutableLiveData<TransactionHistoryResponse>()
    val errorMessage = MutableLiveData<String>()

    fun getTransactionHistory() {
        walletUseCase.invoke(Dispatchers.IO).onEach {
            transactionsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun getRecentTransactionHistory() {
        walletUseCase.getRecentTransactions(Dispatchers.IO).onEach {
            recentTransactionsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }


    val claimResponse = MutableLiveData<GetUserClaimResponse>()
    val claimError = MutableLiveData<String>()

    suspend fun claimMoney(request: UserClaimRequest) {
        viewModelScope.launch(Dispatchers.IO) {

            try {
                val response = repo.claimMoney(request)
                if (response.isSuccessful)
                    claimResponse.postValue(response.body())
                else {
                    claimError.postValue(Parser.extractError(response.errorBody()?.string()))
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }


    internal val banksResponseError = MutableLiveData<Int>()

    fun getAvailableClaims(): MutableLiveData<AvailableClaimsResponse> {

        val banksResponse = MutableLiveData<AvailableClaimsResponse>()

        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getAvailableClaims()) {
                is APICallResult.Success<*> -> {
                    banksResponse.postValue(response.data as AvailableClaimsResponse)
                    Log.e(TAG, "getAvailableClaims: " + response.data.response)
                }

                is APICallResult.Error<*> -> {
                    banksResponseError.postValue(response.toErrorMessage())
                }
            }
        }

        return banksResponse
    }


    fun getWalletConfigurations(): MutableLiveData<Resource<WalletConfigurationResponse>> {
        val chargeWalletLimitLiveData = MutableLiveData<Resource<WalletConfigurationResponse>>()

        chargeWalletLimitLiveData.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<GetWalletConfigurationResponse>() {
            override fun fetchData(): Deferred<Response<GetWalletConfigurationResponse>> {
                return getChargeWalletConfiguration.invoke()
            }

            override fun onError(messageError: DataLayerError) {
                chargeWalletLimitLiveData.postValue(Resource.Companion.error(null))
            }

            override fun onFetchSuccess(response: GetWalletConfigurationResponse?) {
                chargeWalletLimitLiveData.postValue(Resource.success(response?.response))
            }
        }

        return chargeWalletLimitLiveData
    }

}
