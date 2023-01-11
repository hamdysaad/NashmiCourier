package base.shgardi.basestructure.presentation

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.Event
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Deprecated("Use BaseViewModel2")
abstract class BaseViewModel<U : BaseUiState, E : BaseEvent> : ViewModel() {

    private val initialState: U by lazy { initialUiState() }
    protected abstract val loadingUiState: U

    private val _event = MutableLiveData<Event<E>>()
    val event: LiveData<Event<E>> = _event

    private val _state: MutableStateFlow<U> = MutableStateFlow(initialState)
    val state = _state.asStateFlow()

    protected val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        triggerErrorState(throwable.localizedMessage)
    }

    abstract fun initialUiState(): U

    abstract fun errorState(errorMessage: String?, errorResId: Int): U

    protected fun triggerUiState(uiState: U) {
        viewModelScope.launch {
            _state.value = uiState
        }
    }

    protected fun triggerEvent(e: E) {
        viewModelScope.launch {
            _event.value = Event(e)
        }
    }

    //This is because of flow doesn't collect same value twice(in case if we triggered same error state)
    protected fun triggerErrorState(
        errorMessage: String? = null,
        @StringRes errorResId: Int = R.string.anErrorOccured
    ) {
        viewModelScope.launch {
            triggerUiState(errorState(errorMessage, errorResId))
            delay(100)
            triggerUiState(initialUiState())
        }

    }

    protected fun triggerLoadingState() {
        triggerUiState(loadingUiState)
    }
}