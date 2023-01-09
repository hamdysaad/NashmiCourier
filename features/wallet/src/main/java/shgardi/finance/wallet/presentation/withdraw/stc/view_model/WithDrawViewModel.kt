package shgardi.finance.wallet.presentation.withdraw.stc.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.use_case.ClaimMoneyUseCase
import shgardi.finance.wallet.presentation.withdraw.ClaimType
import shgardi.finance.wallet.presentation.withdraw.stc.ui_state.WithDrawStcUiState
import javax.inject.Inject

@HiltViewModel
class WithDrawViewModel @Inject constructor(
    private val claimMoneyUseCase: ClaimMoneyUseCase
) : ViewModel() {
    lateinit var withDrawStcUiState: WithDrawStcUiState

    val claimMoneyResponse =
        MutableStateFlow<NetworkResource<UserClaimModel?>>(NetworkResource.empty())

    fun claimMoney(request: UserClaimRequest) {
        claimMoneyUseCase.invoke(
            request, Dispatchers.IO
        ).onEach {
            claimMoneyResponse.emit(it)
        }.launchIn(viewModelScope)
    }

    fun claimMoneyWithStc() {

        claimMoney(
            UserClaimRequest(
                amount = withDrawStcUiState.transactionValue,
                claimType = ClaimType.STCPay.value,
                mobileNumber = withDrawStcUiState.phoneNumber ?: ""
            )
        )
    }

    fun claimMoneyWithBankAccount(amount:Double,bankId:String?) {
        claimMoney(
            UserClaimRequest(
                amount = amount,
                claimType = ClaimType.NCBBank.value,
                bankAccountId = bankId ?: ""
            )
        )
    }


}