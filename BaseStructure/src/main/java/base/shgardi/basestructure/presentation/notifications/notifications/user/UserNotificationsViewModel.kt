package base.shgardi.basestructure.presentation.notifications.notifications.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.domain.usecaes.notifications.GetUserNotificationsUseCase
import base.shgardi.basestructure.domain.usecaes.notifications.SetReadNotificationsUseCase
import base.shgardi.basestructure.presentation.notifications.notifications.NotificationsEvents
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserNotificationsViewModel @Inject constructor(
    private val getNotificationsUseCase: GetUserNotificationsUseCase,
    private val setReadNotificationsUseCase: SetReadNotificationsUseCase,
    private val resourceWrapper: ResourcesWrapper
) : ViewModel() {

    private val _events = MutableLiveData<Event<NotificationsEvents>>()
    val events: LiveData<Event<NotificationsEvents>> = _events

    private val _uiState = MutableStateFlow(UserNotificationsListUiState())
    val uiState: StateFlow<UserNotificationsListUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        triggerEvent(
            NotificationsEvents.Error(
                throwable.localizedMessage
                    ?: resourceWrapper.getString(R.string.anErrorOccured)
            )
        )
    }


    fun loadList() {
        viewModelScope.launch {
            getNotificationsUseCase.invoke().cachedIn(this).collect {
                _uiState.value = UserNotificationsListUiState(it)
            }
        }
    }


    private fun triggerEvent(event: NotificationsEvents) {
        viewModelScope.launch(Dispatchers.Main) {
            _events.value = Event(event)
        }
    }

    fun swipeRefresh() {
        triggerEvent(NotificationsEvents.Refresh())
    }

    fun setRead(forceRead: Boolean = false, currentNotificationsCount: Int) {
        viewModelScope.launch {
            if (forceRead || currentNotificationsCount > 0) {
                setReadNotificationsUseCase().collect {
                    if (it.status == Status.SUCCESS)
                        triggerEvent(NotificationsEvents.ResetCount)
                }
            }
        }
    }
}