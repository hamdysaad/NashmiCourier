package com.mnasat.nashmi.courier.presentation.side_menu

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.general_config.GetGeneralConfigUseCase
import base.shgardi.basestructure.presentation.BaseEvent
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcResponse
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.usecases.citc.GetMCITCDriverStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class SideMenuViewModel(
    private val getMCITCDriverStatus: GetMCITCDriverStatus,
): BaseViewModel<BaseUiState,BaseEvent>() {


    val citcRegistration = MutableStateFlow<CitcResponse?>(null)

    init {
        getCitcDriverStatus()
    }


    private fun getCitcDriverStatus() {
        viewModelScope.launch(exceptionHandler + Dispatchers.IO) {
            val citcShowMenu =  GeneralConfig.instance?.mcitcShowMenuItem ?: false
           if(citcShowMenu){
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