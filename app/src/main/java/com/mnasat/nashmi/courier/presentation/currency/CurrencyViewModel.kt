package com.mnasat.nashmi.courier.presentation.currency

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.responses.AvailableCurrenciesResponse
import com.mnasat.nashmi.courier.data.source.repositries.CurrencyRepo
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import kotlinx.coroutines.launch

class CurrencyViewModel : ViewModel() {


    private var repo = CurrencyRepo()

    internal val currenciesLiveData = MutableLiveData<AvailableCurrenciesResponse>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getAvailableCurrencies() {
        viewModelScope.launch {
            when (val response = repo.getAvailableCurrencies()) {
                is APICallResult.Success<*> -> {
                    currenciesLiveData.postValue(response.data as AvailableCurrenciesResponse?)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }


}