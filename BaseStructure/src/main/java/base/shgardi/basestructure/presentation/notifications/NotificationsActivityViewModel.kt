package base.shgardi.basestructure.presentation.notifications

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.NotificationType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.wrappers.contextwrapper.ShgardiContextWrapper
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.domain.usecaes.notifications.UnreadCount
import base.shgardi.basestructure.domain.usecaes.notifications.UnreadCountUseCase
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.INBOX_TAB_POSITION
import base.shgardi.basestructure.presentation.notifications.NotificationsPagerAdapter.Companion.NOTIFICATIONS_TAB_POSITION
import base.shgardi.basestructure.presentation.notifications.inbox.InboxEvents
import base.shgardi.basestructure.presentation.notifications.notifications.NotificationsEvents
import base.shgardi.basestructure.utils.Event
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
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
open class NotificationsActivityViewModel @Inject constructor(
    private val unreadCountUseCase: UnreadCountUseCase,
    private val resourceWrapper: ResourcesWrapper,
    private val contextWrapper: ShgardiContextWrapper
) : ViewModel() {

    private var currentTab = NOTIFICATIONS_TAB_POSITION

    private val _events = MutableLiveData<Event<NotificationsActivityEvents>>()
    val events: LiveData<Event<NotificationsActivityEvents>> = _events

    private val _notificationsEvents = MutableLiveData<Event<NotificationsEvents>>()
    val notificationsEvents: LiveData<Event<NotificationsEvents>> = _notificationsEvents

    private val _inboxEvents = MutableLiveData<Event<InboxEvents>>()
    val inboxEvents: LiveData<Event<InboxEvents>> = _inboxEvents

    private val _uiState = MutableStateFlow(NotificationsActivityUiState())
    val uiState: StateFlow<NotificationsActivityUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        triggerEvent(
            NotificationsActivityEvents.Error(
                throwable.localizedMessage
                    ?: resourceWrapper.getString(R.string.anErrorOccured)
            )
        )
    }

    val onTabSelectedListener = object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab?) {
            currentTab = tab?.position ?: NOTIFICATIONS_TAB_POSITION
        }

        override fun onTabUnselected(tab: TabLayout.Tab?) {}
        override fun onTabReselected(tab: TabLayout.Tab?) {}
    }

    protected fun triggerEvent(event: NotificationsActivityEvents) {
        viewModelScope.launch(Dispatchers.Main) {
            _events.value = Event(event)
        }
    }

    fun onBackBtnClicked() {
        triggerEvent(NotificationsActivityEvents.Back)
    }

    fun reloadUnreadCount() {
        viewModelScope.launch(exceptionHandler) {
            if (!contextWrapper.isInternetConnected()) {
                triggerEvent(NotificationsActivityEvents.Error(resourceWrapper.getString(R.string.no_internet_connection)))
                return@launch
            }
            unreadCountUseCase().collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        updateUiState(it.data)
                        notifyFragments(it.data)
                    }
                    Status.ERROR -> triggerEvent(
                        NotificationsActivityEvents.Error(
                            it.getErrorMessage(
                                resourceWrapper
                            )
                        )
                    )
                    else -> {
                        //Ignore
                    }
                }
            }
        }
    }

    private fun notifyFragments(data: UnreadCount?) {
        viewModelScope.launch(exceptionHandler + Dispatchers.Main) {
            data?.let {
                when (currentTab) {
                    NOTIFICATIONS_TAB_POSITION -> if (it.notificationsUnreadCount > 0) {
                        triggerRefreshNotificationsEvent()
                    }
                    INBOX_TAB_POSITION -> if (it.inboxUnreadCount > 0) {
                        triggerRefreshInboxEvent()
                    }
                    else -> throw throw (IndexOutOfBoundsException("Trying to update page of tab in none existing position"))
                }
            }
        }
    }

    private fun updateUiState(data: UnreadCount?) {
        viewModelScope.launch(exceptionHandler + Dispatchers.Main) {
            data?.let {
                _uiState.value = when (currentTab) {
                    NOTIFICATIONS_TAB_POSITION -> NotificationsActivityUiState(unreadInboxCount = it.inboxUnreadCount)
                    INBOX_TAB_POSITION -> NotificationsActivityUiState(unreadNotificationsCount = it.notificationsUnreadCount)
                    else -> throw throw (IndexOutOfBoundsException("Trying to update page of tab in none existing position"))
                }
            }
        }
    }

    fun getCurrentUnreadNotificationsCount() = uiState.value.unreadNotificationsCount
    fun getCurrentUnreadInboxCount() = uiState.value.unreadInboxCount
    fun resetInboxCount() {
        _uiState.value = _uiState.value.copy(unreadInboxCount = 0)
    }

    fun resetNotificationsCount() {
        _uiState.value = _uiState.value.copy(unreadNotificationsCount = 0)
    }

    fun whenNewNotificationReceived(type: NotificationType) {
        when (type) {
            NotificationType.NOTIFICATION -> {
                if (currentTab == NOTIFICATIONS_TAB_POSITION) triggerRefreshNotificationsEvent()
                else reloadUnreadCount()
            }
            NotificationType.INBOX -> {
                if (currentTab == INBOX_TAB_POSITION) triggerRefreshInboxEvent()
                else reloadUnreadCount()
            }
        }
    }

    private fun triggerRefreshInboxEvent() {
        viewModelScope.launch {
            _inboxEvents.value = Event(InboxEvents.Refresh(scrollToTop = true))
        }
    }

    private fun triggerRefreshNotificationsEvent() {
        viewModelScope.launch {
            _notificationsEvents.value =
                Event(NotificationsEvents.Refresh(scrollToTop = true))
        }
    }
}