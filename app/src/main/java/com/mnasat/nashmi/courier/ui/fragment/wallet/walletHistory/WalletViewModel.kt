package com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.availableClaimResponse.AvailableClaimsResponse
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.model.userClaimResponse.UserClaimResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction.TransactionHistoryResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class WalletViewModel : ViewModel() {

    companion object{
        var TAG = WalletViewModel::class.java.simpleName
    }

    val repo = WalletRepo()

    val transactionHistoryResponse = MutableLiveData<TransactionHistoryResponse>()
    val errorMessage = MutableLiveData<String>()

    fun getTransactionHistory() {
        GlobalScope.launch(Dispatchers.Main) {
            val response =
                    withTimeout(TIMEOUT) { ApiManager().networkInterface.getTransactionHistory().await() }


            if (!response.isSuccessful) {
                errorMessage.postValue("No Wallet Found For This User")
                return@launch
            }

            if (response.body()!!.response.isNullOrEmpty()) {
                errorMessage.postValue(response.code().toString().plus(" No Transactions Found"))
                return@launch
            }

            transactionHistoryResponse.postValue(response.body())
        }
    }


    val claimResponse = MutableLiveData<UserClaimResponse>()
    val claimError = MutableLiveData<String>()

    suspend fun claimMoney(request: UserClaimRequest) {
        viewModelScope.launch {
            when (val response = repo.claimMoney(request)) {
                is APICallResult.Success<*> -> {
                    claimResponse.postValue((response.data as UserClaimResponse))
                }

                is APICallResult.Error<*> -> {
                    claimError.postValue(response.toErrorMessage().toString())
                }
            }
        }
    }

    internal val banksResponse = MutableLiveData<AvailableClaimsResponse>()
    internal val banksResponseError = MutableLiveData<Int>()

    fun getAvailableClaims() {
        viewModelScope.launch {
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
    }
}
