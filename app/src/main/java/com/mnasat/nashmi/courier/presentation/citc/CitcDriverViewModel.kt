package com.mnasat.nashmi.courier.presentation.citc

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseViewModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.CitcResponse
import com.mnasat.nashmi.courier.domain.usecases.citc.CitcDriverUseCase
import kotlinx.coroutines.launch

class CitcDriverViewModel(
    private val citcDriverUseCase: CitcDriverUseCase
): BaseViewModel<CitcDriverUiState, BaseEvent>() {

    fun getCitcDriverStatus(driverId: String, observe: (CitcResponse) -> Unit) {
        viewModelScope.launch(exceptionHandler) {
            triggerLoadingState()
            val it = citcDriverUseCase(driverId)
            when (it.status) {
                Status.SUCCESS -> {
                    triggerUiState(CitcDriverUiState(isLinkShown = true))
                    observe(it.data?.response!!)
                }
                else -> {
                    triggerErrorState(it.message)
                }
            }
        }
    }

    override val loadingUiState: CitcDriverUiState
        get() = CitcDriverUiState(isLoading = true)

    override fun errorState(errorMessage: String?, errorResId: Int): CitcDriverUiState {
        return CitcDriverUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    override fun initialUiState(): CitcDriverUiState {
        return CitcDriverUiState()
    }

}