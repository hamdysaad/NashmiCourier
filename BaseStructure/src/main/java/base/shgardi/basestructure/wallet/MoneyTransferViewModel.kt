package base.shgardi.basestructure.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data.service.response.WalletTransferRequest
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.wallet.entity.AddMoneyTransferRequestModel
import base.shgardi.basestructure.domain.finance.wallet.entity.MoneyTransferConfigModel
import base.shgardi.basestructure.domain.finance.wallet.use_case.AddMoneyTransferRequestUseCase
import base.shgardi.basestructure.domain.finance.wallet.use_case.GetMoneyTransferConfigurationsUseCase
import base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state.MoneyTransferUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class MoneyTransferViewModel @Inject constructor(
    private val transferMoneyConfig: GetMoneyTransferConfigurationsUseCase,
    private val moneyTransferRequestUseCase: AddMoneyTransferRequestUseCase
) : ViewModel() {
    val moneyTransferUiState = MoneyTransferUiState()


    val getTransferMoneyConfigFlowState =
        MutableStateFlow<Resource<MoneyTransferConfigModel?>>(Resource.empty())

    val addMoneyTransferFlowState =
        MutableStateFlow<Resource<AddMoneyTransferRequestModel?>>(Resource.empty())

    var request: WalletTransferRequest = WalletTransferRequest()

    fun getMoneyTransferConfig() {
        transferMoneyConfig.invoke(Dispatchers.IO).onEach {
            getTransferMoneyConfigFlowState.emit(it)
        }.launchIn(viewModelScope)
    }


    fun addTransferRequest() {
        moneyTransferRequestUseCase.invoke(request, Dispatchers.IO).onEach {
            addMoneyTransferFlowState.emit(it)
        }.launchIn(viewModelScope)
    }
}