package base.shgardi.basestructure.online_payment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.payment.CancelPaymentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
open class OnlinePaymnetVM @Inject constructor(
    val chargeWalletRepo: PaymentRepo,
    val cancelPaymentUseCase: CancelPaymentUseCase
) : ViewModel() {


    val cancelPaymentStateFlow = MutableStateFlow<Resource<Boolean>>(Resource.empty())

    fun fetchCheckoutId(
        amount: String,
        orderId: String = "",
        paymentBrandSelected: HyperPayMethodType = HyperPayMethodType.VisaMaster
    ): LiveData<Resource<CheckoutIdRes?>> {

        return chargeWalletRepo.fetchCheckoutId(
            CheckoutIdRequest(
                amount = amount,
                orderId = orderId,
                currency = "SAR",
                methodType = paymentBrandSelected
            )
        )
    }


    fun checkPaymentChargeResult(
        resourcePath: String?,
        checkoutId: String
    ): LiveData<Resource<CheckPaymentResultRes?>> {

        if (resourcePath.isNullOrEmpty() || checkoutId.isNullOrEmpty())
            return MutableLiveData(Resource.error<CheckPaymentResultRes?>(null))

        return chargeWalletRepo.checkPaymentResultRes(resourcePath, checkoutId)
    }

    //    fun checkPaymentCancelResult(
//        checkoutId: String
//    ): LiveData<Resource<CheckPaymentResultRes?>> {
//
//        if ( checkoutId.isNullOrEmpty())
//            return MutableLiveData(Resource.error<CheckPaymentResultRes?>(null))
//
//        return chargeWalletRepo.cancelCheckPaymentResult(, checkoutId)
//    }
//
    fun cancelPayment(checkout: String) {
        cancelPaymentUseCase.invoke(checkout, Dispatchers.IO).onEach {
            cancelPaymentStateFlow.emit(it)
        }.launchIn(viewModelScope)

    }
}