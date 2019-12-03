package com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction.TransactionHistoryResponse
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class WalletViewModel : ViewModel() {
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
}
