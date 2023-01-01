package base.shgardi.basestructure.presentation

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.Event
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


abstract class BaseViewModel2<U : BaseUiState, E : BaseEvent> : ViewModel() {

    private val _event = MutableLiveData<Event<E>>()
    val event: LiveData<Event<E>> = _event

    private val _state: MutableStateFlow<BaseUiState> = MutableStateFlow(BaseUiState())
    protected val state = _state.asStateFlow()

    protected val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        throwable.printStackTrace()
        triggerErrorState(throwable.localizedMessage)
    }

    protected fun triggerUiState(uiState: BaseUiState) {
        viewModelScope.launch {
            _state.value = uiState
        }
    }

    protected fun triggerErrorState(
        errorMessage: String?,
        @StringRes errorResId: Int = R.string.anErrorOccured
    ) {
        viewModelScope.launch {
            triggerUiState(
                BaseUiState(
                    isError = true,
                    errorMessage = errorMessage,
                    errorResId = errorResId
                )
            )
            delay(100)
            triggerInitialState()
        }
    }

    protected fun triggerLoadingState() {
        triggerUiState(BaseUiState(isLoading = true))
    }

    protected fun triggerInitialState() {
        triggerUiState(BaseUiState())
    }

    protected fun triggerEvent(e: E) {
        viewModelScope.launch {
            _event.value = Event(e)
        }
    }

    fun loadingState() = state.map { it.isLoading }.distinctUntilChanged()

    fun errorState() = state.filter { it.isError }.mapNotNull { it.errorMessage to it.errorResId }

    abstract fun state(): Flow<U>


    protected fun launchInViewModelScope(launch: suspend (CoroutineScope) -> Unit) {
        viewModelScope.launch(exceptionHandler) {
            launch.invoke(this)
        }
    }
}