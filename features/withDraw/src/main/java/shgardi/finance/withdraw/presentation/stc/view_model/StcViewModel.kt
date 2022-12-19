package shgardi.finance.withdraw.presentation.stc.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import shgardi.finance.withdraw.domain.entity.UserClaimModel
import shgardi.finance.withdraw.domain.entity.UserClaimRequest
import shgardi.finance.withdraw.domain.use_case.ClaimMoneyUseCase
import shgardi.finance.withdraw.presentation.ClaimType
import shgardi.finance.withdraw.presentation.stc.ui_state.WithDrawStcUiState
import javax.inject.Inject

@HiltViewModel
class StcViewModel @Inject constructor(
    private val claimMoneyUseCase: ClaimMoneyUseCase,
) : ViewModel() {
    lateinit var withDrawStcUiState: WithDrawStcUiState

    val claimMoneyResponse =
        MutableStateFlow<NetworkResource<UserClaimModel>>(NetworkResource.empty())

    fun claimMoney() {

        claimMoneyUseCase.invoke(
            UserClaimRequest(
                amount = withDrawStcUiState.transactionValue,
                claimType = ClaimType.STCPay.value,
                mobileNumber = withDrawStcUiState.phoneNumber ?: ""
            ), Dispatchers.IO
        ).onEach {
            claimMoneyResponse.emit(it)
        }.launchIn(viewModelScope)
    }

}