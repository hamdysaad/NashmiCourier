package shgardi.finance.wallet.presentation.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.domain.use_case.GetAvailableServicesUseCase
import shgardi.finance.wallet.presentation.uistate.WalletCourierUiState
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
        private val availableServicesUseCase: GetAvailableServicesUseCase,
) : BaseViewModel<WalletCourierUiState>() {

    fun getAvailableClaims() {
        viewModelScope.launch {
            availableServicesUseCase.invoke(Dispatchers.IO).collectLatest { resource ->
                when (resource.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        val response = resource.data?.response
                        if (response.isNullOrEmpty()) {
                            triggerUiState(WalletCourierUiState(list = null))
                            return@collectLatest
                        }

                        val availableClaims = response.filter { it.isAvailable }
                        if (availableClaims.isEmpty()) {
                            triggerUiState(WalletCourierUiState(list = null))
                            return@collectLatest
                        }

                        handleAvailableClaimsNavigation(availableClaims)
                    }

                    else -> triggerErrorState(resource.message)
                }
            }
        }
    }

    private fun handleAvailableClaimsNavigation(availableClaims: List<ClaimResponse>) {
        val isMultipleClaims = availableClaims.size > 1
        val uiState = WalletCourierUiState(
                list = availableClaims,
                openConfirmTransaction = !isMultipleClaims
        )
        triggerUiState(uiState)
    }

    override fun state(): Flow<WalletCourierUiState> {
        return state.filterIsInstance()
    }

}