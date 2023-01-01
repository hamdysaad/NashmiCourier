package base.shgardi.basestructure.presentation.base_donation.donate.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.base_donation.use_case.GetOnlinePaymentProviderCheckout
import base.shgardi.basestructure.domain.base_donation.use_case.GetWalletPaymentStatuesUseCase
import base.shgardi.basestructure.online_payment.PaymentTypeEnum
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class DonateViewModel @Inject constructor(
    private val getOnlinePaymentCheckoutUseCase: GetOnlinePaymentProviderCheckout,
    private val paymentWithWalletUseCase: GetWalletPaymentStatuesUseCase,
) : ViewModel() {
    val donateWithWalletFlowState = MutableStateFlow<Resource<Boolean>>(Resource.empty())
    val donateWithOnlineFlowState = MutableStateFlow<Resource<String>>(Resource.empty())

    fun donate(paymentType: Int, amount: Float, paymentMethod: Int, partnerId: String) {
        if (paymentType == PaymentTypeEnum.Online.value)
            getOnlinePaymentCheckoutUseCase.invoke(Dispatchers.IO, amount, paymentMethod, partnerId)
                .onEach {
                    donateWithOnlineFlowState.emit(it)
                }.launchIn(viewModelScope)
        else
            paymentWithWalletUseCase.invoke(Dispatchers.IO, partnerId, amount).onEach {
                donateWithWalletFlowState.emit(it)
            }.launchIn(viewModelScope)
    }
}