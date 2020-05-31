package com.mnasat.nashmi.courier.viewmodel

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

class CurrencyViewModel : ViewModel() {


    private var repo = CurrencyRepo()

    internal val currenciesLiveData = MutableLiveData<ArrayList<CurrencyItem>>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getAvailableCurrencies() {
        viewModelScope.launch {
            when (val response = repo.getAvailableCurrencies()) {
                is APICallResult.Success<*> -> {
                    val orders = Parser.getAvailableCurrencies(response.data
                            as AvailableCurrenciesResponse?)
                    currenciesLiveData.postValue(orders)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }


}