package com.mnasat.nashmi.courier.presentation.wallet

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.data.source.repositries.WalletRepo
import com.mnasat.nashmi.courier.domain.models.responses.AvailableClaimsResponse
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetUserClaimResponse
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class WalletViewModel : ViewModel() {

    companion object {
        var TAG = WalletViewModel::class.java.simpleName
    }

    val repo = WalletRepo()

    val transactionHistoryResponse = MutableLiveData<TransactionHistoryResponse>()
    val errorMessage = MutableLiveData<String>()

    fun getTransactionHistory() {
        GlobalScope.launch(Dispatchers.Main) {
            val response =
                    withTimeout(TIMEOUT) { ApiManager().networkInterface.getTransactionHistoryAsync().await() }


            if (!response.isSuccessful) {
                errorMessage.postValue("No Wallet Found For This User")
                return@launch
            }

            if (response.body()!!.transactionsList.isNullOrEmpty()) {
                errorMessage.postValue(response.code().toString().plus(" No Transactions Found"))
                return@launch
            }

            transactionHistoryResponse.postValue(response.body())
        }
    }


    val claimResponse = MutableLiveData<GetUserClaimResponse>()
    val claimError = MutableLiveData<String>()

    suspend fun claimMoney(request: UserClaimRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            val response = repo.claimMoney(request)
            if (response.isSuccessful)
                claimResponse.postValue(response.body())
            else {
                claimError.postValue(Parser.extractError(response.errorBody()?.string()))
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
}
