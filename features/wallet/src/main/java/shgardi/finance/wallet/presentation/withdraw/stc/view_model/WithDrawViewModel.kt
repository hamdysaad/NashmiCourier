package shgardi.finance.wallet.presentation.withdraw.stc.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.pref.COUNTRY_CODE_SAUDI
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.ClaimMoneyResult
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.use_case.ClaimMoneyUseCase
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType
import shgardi.finance.wallet.presentation.withdraw.stc.ui_state.WithDrawStcUiState
import javax.inject.Inject

@HiltViewModel
class WithDrawViewModel @Inject constructor(
    private val claimMoneyUseCase: ClaimMoneyUseCase
) : ViewModel() {
    lateinit var withDrawStcUiState: WithDrawStcUiState

    val claimMoneyResponse = MutableStateFlow<ClaimMoneyResult>(ClaimMoneyResult.None)

    fun claimMoney(request: UserClaimRequest) {
        viewModelScope.launch {
            claimMoneyResponse.value = ClaimMoneyResult.Loading
            claimMoneyUseCase.invoke(request, Dispatchers.IO)
                .let { claimMoneyResponse.value = it }
        }

    }

    fun claimMoneyWithStc() {

        claimMoney(
            UserClaimRequest(
                amount = withDrawStcUiState.transactionValue,
                claimType = ClaimType.STCPay.value,
                mobileNumber = (COUNTRY_CODE_SAUDI + withDrawStcUiState.phoneNumber) ?: ""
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