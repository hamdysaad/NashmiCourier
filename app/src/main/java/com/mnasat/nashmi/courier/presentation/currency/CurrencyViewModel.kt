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


}