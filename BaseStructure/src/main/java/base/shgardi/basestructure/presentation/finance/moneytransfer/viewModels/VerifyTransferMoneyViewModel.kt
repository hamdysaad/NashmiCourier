package base.shgardi.basestructure.presentation.finance.moneytransfer.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.data.AppBaseResponse
import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.money_transfer.entity.ConfirmTransferRequest
import base.shgardi.basestructure.domain.finance.money_transfer.use_case.ConfirmMoneyTransferUseCase
import base.shgardi.basestructure.domain.finance.money_transfer.use_case.ResendOtpMoneyTransferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class VerifyTransferMoneyViewModel @Inject constructor(
        private val confirmMoneyTransferUseCase: ConfirmMoneyTransferUseCase,
        private val resendOtpMoneyTransferUseCase: ResendOtpMoneyTransferUseCase,
        savedStateHandle: SavedStateHandle
) : ViewModel() {
    val confirmTransferFlowState = MutableStateFlow<Resource<AppBaseResponse>>(Resource.empty())
    val resendOtpFlowState = MutableStateFlow<Resource<AppBaseResponse>>(Resource.empty())
    val confirmTransferRequest = ConfirmTransferRequest()
    var request: WalletTransferRequest = WalletTransferRequest()

    fun confirmTransfer(code: String) {
        confirmTransferRequest.otpToken = code
        confirmTransferRequest.id = request.userId
        confirmMoneyTransferUseCase.invoke(confirmTransferRequest, Dispatchers.IO).onEach {
            confirmTransferFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun resendOtp() {
        confirmTransferRequest.id = request.userId
        resendOtpMoneyTransferUseCase.invoke(confirmTransferRequest.id, Dispatchers.IO).onEach {
            resendOtpFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

}