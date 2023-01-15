package shgardi.finance.wallet.presentation.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.domain.use_case.GetAvailableServicesUseCase
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val availableServicesUseCase: GetAvailableServicesUseCase,
) : ViewModel() {

    val availableClaimsResponse =
        MutableStateFlow<NetworkResource<AvailableClaimsResponse?>>(NetworkResource.empty())

    fun getAvailableClaims() {
        availableServicesUseCase.invoke(Dispatchers.IO).onEach {
            availableClaimsResponse.emit(it)
        }.launchIn(viewModelScope)
    }

}