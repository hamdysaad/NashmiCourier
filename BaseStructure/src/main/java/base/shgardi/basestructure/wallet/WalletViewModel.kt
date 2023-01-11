package base.shgardi.basestructure.wallet

import androidx.databinding.ObservableField
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data.service.response.WalletFirstStat
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.finance.payment.GetAvailableWalletAmount
import base.shgardi.basestructure.domain.finance.payment.GetProviderIdForChargeWalletUseCase
import base.shgardi.basestructure.domain.finance.wallet.use_case.*
import base.shgardi.basestructure.wallet.uistates.ChargeWalletUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
open class WalletViewModel @Inject constructor(
    private val getAvailableWalletAmount: GetAvailableWalletAmount,
    private val getProviderIdForChargeWalletUseCase: GetProviderIdForChargeWalletUseCase,
    private val getChargeWalletConfigurationUseCase: GetChargeWalletConfigurationUseCase,
    private val chargeWalletWithCodeUseCase: ChargeWalletWithCodeUseCase,
    private val getWalletFirstStateUseCase: GetWalletFirstStateUseCase,
    private val changeWalletFirstStateUseCase: ChangeWalletFirstStateUseCase
) : ViewModel() {
    val amountFlowState = MutableStateFlow<Resource<String>>(Resource.empty())
    val chargeWithCodeFlowState = MutableStateFlow<Resource<ChargeWalletWithCodeModel?>>(Resource.empty())
    val walletUiStateFlowState = MutableStateFlow<Resource<WalletUiState>>(Resource.empty())
    val chargeWalletUiStateFlowState =
        MutableStateFlow<Resource<ChargeWalletUiState>>(Resource.empty())
    var requiredChargedAmount: Float = 0f
    val providerCheckoutFlowState =
        MutableStateFlow<Resource<Pair<String?, String?>>>(Resource.empty())

    val getWalletFirstStateFlowState = MutableStateFlow<Resource<Boolean?>>(Resource.empty())


    val walletUiState: WalletUiState = WalletUiState()

    private fun fetchWalletValue() {
        getAvailableWalletAmount.invoke(Dispatchers.IO).onEach {
            amountFlowState.emit(it)
            walletUiState.walletAmount = ObservableField(it.data)
            walletUiStateFlowState.emit(
                Resource(
                    status = it.status,
                    data = walletUiState,
                    message = it.message
                )
            )
        }.launchIn(viewModelScope)
        // getWalletValue.value = true
    }


    fun getProviderIdForChargeWallet(paymentMethod: Int, requiredAmount: Float? = null) {
        getProviderIdForChargeWalletUseCase.invoke(
            Dispatchers.IO,
            requiredAmount ?: requiredChargedAmount,
            paymentMethod
        ).onEach {
            providerCheckoutFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    init {
        fetchWalletValue()
    }


    fun getChargeWalletConfig() {
        getChargeWalletConfigurationUseCase.invoke(Dispatchers.IO).onEach { response ->
            chargeWalletUiStateFlowState.emit(
                Resource(
                    status = response.status,
                    data = ChargeWalletUiState().apply {
                        minAmountToCharge = response.data?.minimumAmount?:0F
                        maxAmountToCharge = response.data?.maximumAmount?:0F
                    },
                    message = response.message
                )
            )
        }.launchIn(viewModelScope)
    }


    fun chargeWalletWithCode(code :String) {
        chargeWalletWithCodeUseCase.invoke(Dispatchers.IO,code).onEach {
            chargeWithCodeFlowState.emit(it)
        }.launchIn(viewModelScope)
    }


    fun getWalletFirstState() {
        getWalletFirstStateUseCase.invoke(Dispatchers.IO).onEach {
            getWalletFirstStateFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun changeWalletFistState(state: Boolean) {
        changeWalletFirstStateUseCase.invoke(WalletFirstStat(state), Dispatchers.IO).onEach {
            getWalletFirstStateFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun updateWalletValue() {
        fetchWalletValue()
    }

}