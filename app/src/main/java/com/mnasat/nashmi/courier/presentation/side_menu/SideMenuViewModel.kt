package com.mnasat.nashmi.courier.presentation.side_menu

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcResponse
import com.mnasat.nashmi.courier.domain.usecases.citc.GetMCITCDriverStatus
import kotlinx.coroutines.launch

class SideMenuViewModel(
    private val getMCITCDriverStatus: GetMCITCDriverStatus
): BaseViewModel<BaseUiState,BaseEvent>() {


    fun getMCITCDriverStatus(observe: (CitcResponse) -> Unit) {
        viewModelScope.launch(exceptionHandler) {
            triggerLoadingState()
            val it = getMCITCDriverStatus()
            when (it.status) {
                Status.SUCCESS -> {
                    triggerUiState(initialUiState())
                    observe(it.data?.response!!)
                }
                else -> {
                    triggerErrorState(it.message)
                }
            }
        }
    }

    override val loadingUiState: BaseUiState
        get() = BaseUiState(isLoading = true)

    override fun errorState(errorMessage: String?, errorResId: Int): BaseUiState {
        return BaseUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    override fun initialUiState(): BaseUiState {
        return BaseUiState()
    }

}