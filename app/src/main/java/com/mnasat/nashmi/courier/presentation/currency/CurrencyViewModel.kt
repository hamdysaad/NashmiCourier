package com.mnasat.nashmi.courier.presentation.currency

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.CurrencyRepo
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CurrencyViewModel @Inject constructor(val currencyRepo: CurrencyRepo) : ViewModel() {


    val currenciesLiveData = MutableLiveData<NetworkResource<List<CurrenciesResponse>?>>()

    fun getAvailableCurrencies() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = currencyRepo.getAvailableCurrenciesAsync().await()

                if (response.status.equals(STATUS_SUCCESS, true))
                    currenciesLiveData.postValue(
                        NetworkResource(
                            status = Status.SUCCESS,
                            data = response.response
                        )
                    )
                else
                    currenciesLiveData.postValue(
                        NetworkResource(
                            status = Status.ERROR,
                            message = response.message
                        )
                    )
            } catch (e: Exception) {
                currenciesLiveData.postValue(NetworkResource(status = Status.ERROR, message = e.message))
            }

        }

    }


}