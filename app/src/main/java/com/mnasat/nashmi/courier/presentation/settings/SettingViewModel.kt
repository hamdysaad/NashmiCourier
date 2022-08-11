package com.mnasat.nashmi.courier.presentation.settings

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.LocalizationUtils
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.ChangeLanguageUseCase
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel2
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val changeLanguageUseCase: ChangeLanguageUseCase
) : BaseViewModel2<BaseUiState, SettingsEvent>() {

    fun changeServerLanguage(context: Context, lang: String) {
        viewModelScope.launch {
            LocalizationUtils.changeAppLang(context)
            changeLanguageUseCase.invoke(lang).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerInitialState()
                        triggerEvent(SettingsEvent.RestartTheApp)
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    override fun state(): Flow<BaseUiState> {
        return state
    }

}