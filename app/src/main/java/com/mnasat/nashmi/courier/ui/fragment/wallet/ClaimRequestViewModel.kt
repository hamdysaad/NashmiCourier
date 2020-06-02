package com.mnasat.nashmi.courier.ui.fragment.wallet

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.currency.AvailableCurrenciesResponse
import com.mnasat.nashmi.courier.model.currency.CurrencyItem
import com.mnasat.nashmi.courier.repo.currency.CurrencyRepo
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.utilis.Parser
import kotlinx.coroutines.launch
import java.util.*

class ClaimRequestViewModel : ViewModel() {


    private var repo = ClaimRepo()

    internal val claimsLiveData = MutableLiveData<ArrayList<ClaimItem>>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    // todo we can related functions to the same viewmodel for good packaging so add it to WalletViewModel + function is not called
    fun getAvailableCurrencies() {
        viewModelScope.launch {
            when (val response = repo.getAvailableClaims()) {
                is APICallResult.Success<*> -> {
                    val orders = Parser.getAvailableClaims(response.data
                            as AvailableClaimsResponse?)
                    claimsLiveData.postValue(orders)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }


}