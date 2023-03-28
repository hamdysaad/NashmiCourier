package com.mnasat.nashmi.courier.presentation.finance.loyalty.faq

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.faq.FAQModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetLoyaltyFaqUseCase
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class LoyaltyFaqViewModel @Inject constructor(private val faqUseCase: GetLoyaltyFaqUseCase) :
    ViewModel() {


    val faqFlowState =
        MutableStateFlow<NetworkResource<List<FAQModel>?>>(NetworkResource.empty())

    init {
        getFaq()
    }

    private fun getFaq() {
        faqUseCase.invoke(Dispatchers.IO).onEach {
            faqFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

}