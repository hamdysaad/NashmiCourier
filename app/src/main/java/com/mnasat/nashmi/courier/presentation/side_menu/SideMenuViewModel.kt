package com.mnasat.nashmi.courier.presentation.side_menu

import androidx.lifecycle.viewModelScope
import app.shgardi.generalconfig.GeneralConfigSingle

import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcResponse
import com.mnasat.nashmi.courier.domain.usecases.citc.GetMCITCDriverStatus
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SideMenuViewModel @Inject constructor(
    private val getMCITCDriverStatus: GetMCITCDriverStatus,
    private val generalConfigSingle: GeneralConfigSingle
) : BaseViewModel2<BaseUiState, BaseEvent>() {

    override fun state(): Flow<BaseUiState> {
        return state.filterIsInstance()
    }


    val citcRegistration = MutableStateFlow<CitcResponse?>(null)

    init {
        getCitcDriverStatus()
    }


    private fun getCitcDriverStatus() {
        viewModelScope.launch(exceptionHandler + Dispatchers.IO) {
            val citcShowMenu = generalConfigSingle.getGeneralConfigModel().isMcitcShowMenuItem()
            if (citcShowMenu) {
                val it = getMCITCDriverStatus()
                when (it.status) {
                    Status.SUCCESS -> {
                        citcRegistration.value = it.data?.response
                    }
                    else -> {
                        citcRegistration.value = null
                    }
                }
            }
        }
    }

//    override val loadingUiState: BaseUiState
//        get() = BaseUiState(isLoading = true)
//
//    override fun errorState(errorMessage: String?, errorResId: Int): BaseUiState {
//        return BaseUiState(
//            isError = true,
//            errorMessage = errorMessage,
//            errorResId = errorResId
//        )
//    }
//
//    override fun initialUiState(): BaseUiState {
//        return BaseUiState()
//    }

}