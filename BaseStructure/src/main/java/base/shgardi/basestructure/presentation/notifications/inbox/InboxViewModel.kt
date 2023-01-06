package base.shgardi.basestructure.presentation.notifications.inbox

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.domain.usecaes.notifications.GetInboxUseCase
import base.shgardi.basestructure.domain.usecaes.notifications.SetReadInboxUseCase
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class InboxViewModel @Inject constructor(
    private val getInboxUseCase: GetInboxUseCase,
    private val setReadInboxUseCase: SetReadInboxUseCase,
    private val resourceWrapper: ResourcesWrapper
) : ViewModel() {

    private val _events = MutableLiveData<Event<InboxEvents>>()
    val events: LiveData<Event<InboxEvents>> = _events

    private val _uiState = MutableStateFlow(InboxListUiState())
    val uiState: StateFlow<InboxListUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        triggerEvent(
            InboxEvents.Error(
                throwable.localizedMessage
                    ?: resourceWrapper.getString(R.string.anErrorOccured)
            )
        )
    }

    fun loadList() {
        viewModelScope.launch {
            getInboxUseCase.invoke().cachedIn(this).collect {
                _uiState.value = InboxListUiState(it)
            }
        }
    }


    private fun triggerEvent(event: InboxEvents) {
        viewModelScope.launch(Dispatchers.Main) {
            _events.value = Event(event)
        }
    }

    fun swipeRefresh() {
        triggerEvent(InboxEvents.Refresh())
    }

    fun setRead(forceRead: Boolean = false, currentInboxCount: Int) {
        Timber.i("From set read: forceRead: $forceRead ^ currentInboxCount: $currentInboxCount")
        viewModelScope.launch {
            if (forceRead || currentInboxCount > 0) {
                setReadInboxUseCase().collect {
                    if (it.status == Status.SUCCESS)
                        triggerEvent(InboxEvents.ResetCount)
                }
            }
        }
    }

}