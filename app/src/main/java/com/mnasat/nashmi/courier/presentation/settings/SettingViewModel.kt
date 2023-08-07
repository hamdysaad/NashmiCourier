package com.mnasat.nashmi.courier.presentation.settings

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.shgardi.auth.domain.ChangeLanguageUseCase
import com.shgardi.basecore.data.utils.localization.LocalizationUtils
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val changeLanguageUseCase: ChangeLanguageUseCase
) : BaseViewModel2<BaseUiState, SettingsEvent>() {

    fun changeServerLanguage(context: Context) {
        CoroutineScope(Dispatchers.Default).launch {
            changeLanguageUseCase.invoke(getAppLanguage())
        }
        LocalizationUtils.changeAppLang(context)
        triggerEvent(SettingsEvent.RestartTheApp)
    }

    override fun state(): Flow<BaseUiState> {
        return state
    }

}