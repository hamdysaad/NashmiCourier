package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.shgardi.generalconfig.GeneralConfigSingle
import com.shgardi.network.Status
import com.shgardi.notifications.usecases.UnreadCountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val unreadCountUseCase: UnreadCountUseCase,
    private val generalConfigSingle: GeneralConfigSingle
) : ViewModel() {

    val getGeneralConfigLiveData =generalConfigSingle.generalConfigState
    val errorMessage = MutableLiveData<String>()


    private val _unreadNotificationsCount = MutableLiveData<NotificationsCountUiState>()
    val unreadNotificationsCount: LiveData<NotificationsCountUiState> = _unreadNotificationsCount
    val navigateToMapLiveData = MutableLiveData<String>()
    fun loadUnreadNotificationsCount() {
        viewModelScope.launch {
            unreadCountUseCase().catch {
                //ignore
            }.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        it.data?.let { count ->
                            updateUnreadCountUiState(
                                NotificationsCountUiState(
                                    unreadNotificationsCount = count.notificationsUnreadCount,
                                    unreadInboxCount = count.inboxUnreadCount
                                )
                            )
                        }
                    }
                    else -> {
                        //Ignore
                    }
                }
            }
        }
    }

    private fun updateUnreadCountUiState(notificationsCountUiState: NotificationsCountUiState) {
        viewModelScope.launch {
            _unreadNotificationsCount.value = notificationsCountUiState
        }
    }

    fun setResultCountState(updateCountState: NotificationsCountUiState) {
        updateUnreadCountUiState(updateCountState)
    }

    fun getGeneralConfigModel()  = generalConfigSingle.getGeneralConfigModel()


}