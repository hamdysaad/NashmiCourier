package com.mnasat.nashmi.courier.presentation.currency

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.CurrencyRepo
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(val currencyRepo: CurrencyRepo) : ViewModel() {


    val currenciesLiveData = MutableLiveData<Resource<List<CurrenciesResponse>?>>()

    fun getAvailableCurrencies() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = currencyRepo.getAvailableCurrenciesAsync().await()

                if (response.status.equals(STATUS_SUCCESS, true))
                    currenciesLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = response.response
                        )
                    )
                else
                    currenciesLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = response.message
                        )
                    )
            } catch (e: Exception) {
                currenciesLiveData.postValue(Resource(status = Status.ERROR, message = e.message))
            }

        }

    }


}