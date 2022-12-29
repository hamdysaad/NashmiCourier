package base.shgardi.basestructure.presentation.rate

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.viewpager2.widget.ViewPager2
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.models.request.RatedUser
import base.shgardi.basestructure.domain.usecaes.rate.RateOrderUseCase
import base.shgardi.basestructure.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RateOrderViewModel @Inject constructor(
    private val rateOrderUseCase: RateOrderUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RateOrderUiState())
    val uiState: StateFlow<RateOrderUiState> = _uiState.asStateFlow()

    private val _events = MutableLiveData<Event<RateOrderEvents>>()
    val events: LiveData<Event<RateOrderEvents>> = _events

    var orderModel: UnratedOrderModel? = null
    var currentPage = 0

    val requestRateResultObserversList: MutableList<MutableLiveData<Event<Unit>>> =
        mutableListOf()

    private val ratedUsers = HashMap<Int, RatedUser>()

    val onPageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            currentPage = position
            updateUiState(position)
        }
    }

    fun init(order: UnratedOrderModel) {
        orderModel = order
        for (i in 0 until getSize()) {
            requestRateResultObserversList.add(MutableLiveData())
        }
        updateUiState(0)
    }

    fun onNextClicked() {
        viewModelScope.launch {
            requestRateResultObserversList[currentPage].value = Event(Unit)
        }
    }

    fun onCancelClicked() {
        if (currentPage == 0) {
            updateEvent(RateOrderEvents.DISMISS())
        } else {
            updateEvent(RateOrderEvents.BACK)
        }
    }

    fun getUsersList(): List<UnratedOrderModel.User> {
        return orderModel?.getUsersList() ?: emptyList()
    }

    private fun getSize() = getUsersList().size


    private fun updateEvent(event: RateOrderEvents) {
        viewModelScope.launch {
            _events.value = Event(event)
        }
    }

    private fun updateUiState(position: Int) {
        viewModelScope.launch {
            updateUiState(
                RateOrderUiState(
                    nextBtn = if (canGoNext()) R.string.next else R.string.btn_submit,
                    cancelBtn = if (position < 1) R.string.btn_cancel else R.string.back
                )
            )
        }
    }

    private fun updateUiState(uiState: RateOrderUiState) {
        viewModelScope.launch {
            _uiState.value = uiState
        }
    }

    private fun triggerLoadingState(loading: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = loading,
                isError = false
            )
        }
    }

    private fun triggerErrorState(errorMessage: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isError = true,
                errorMessage = errorMessage
            )
        }
    }

    fun goNext(ratedUser: RatedUser) {
        ratedUsers[currentPage] = ratedUser
        if (canGoNext()) updateEvent(RateOrderEvents.NEXT)
        else submitRate()
    }

    private fun submitRate() {
        viewModelScope.launch {
            triggerLoadingState(true)
            rateOrderUseCase.invoke(orderModel!!.orderId, ratedUsers.values.toList())
                .collectLatest {
                    triggerLoadingState(false)
                    when (it.status) {
                        Status.SUCCESS -> updateEvent(RateOrderEvents.DISMISS(true))
                        else -> {
                            triggerErrorState(it.message)
                        }
                    }
                }
        }
    }

    private fun canGoNext(): Boolean {
        return currentPage < getSize() - 1
    }


    fun onCloseClicked() {
        updateEvent(RateOrderEvents.DISMISS())
    }

}