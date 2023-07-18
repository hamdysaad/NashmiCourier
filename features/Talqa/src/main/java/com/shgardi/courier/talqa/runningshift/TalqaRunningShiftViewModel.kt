package com.shgardi.courier.talqa.runningshift

import android.os.CountDownTimer
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats
import com.shgardi.courier.talqa.dateTimeUtils.DateTimeUtils
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import com.shgardi.courier.talqa.runningshift.uistate.ShiftUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
internal class TalqaRunningShiftViewModel @Inject constructor(
    private val talqaHandler: TalqaRunningShiftHandler
) : BaseViewModel<ShiftUiState>() {

    override fun state(): Flow<ShiftUiState> {
        return state.filterIsInstance()
    }

    private val _toStartTimeState = MutableStateFlow("")
    val toStartTimeState: StateFlow<String> = _toStartTimeState

    private val _toEndTimeState = MutableStateFlow("")
    val toEndTimeState: StateFlow<String> = _toEndTimeState

    private var toStartTimer: CountDownTimer? = null
    private var toEndTimer: CountDownTimer? = null

    init {
        observeRunningShift()
    }

    private fun observeRunningShift() {
        triggerLoadingState()
        launchInViewModelScope {
            talqaHandler.talqaRunningShiftState
                .filterNotNull()
                .map { it.response }
                .filterNotNull()
                .collectLatest {
                    val current = System.currentTimeMillis()
                    val isRunning = current >= it.timeFrom
                    if (isRunning) {
                        triggerToEndTimer(it.timeTo - current)
                    } else {
                        triggerToStartTimer(it.timeFrom - current)
                    }
                    triggerUiState(
                        ShiftUiState(
                            zoneName = it.zoneName,
                            isRunning = isRunning,
                            monthlySalary = it.monthlySalary,
                            todayIncome = it.dayPrice,
                            timeFrom = DateTimeUtils.format(it.timeFrom, DateFormats.TIME_HM_12),
                            timeTo = DateTimeUtils.format(it.timeTo, DateFormats.TIME_HM_12)
                        )
                    )
                }
        }
    }


    private fun triggerToStartTimer(time: Long) {
        cancelAllTimers()
        toStartTimer = object : CountDownTimer(time, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _toStartTimeState.value =
                    DateTimeUtils.formatCountDownTimerHMS(millisUntilFinished)
            }

            override fun onFinish() {
                val shiftState = state.value as? ShiftUiState
                if (shiftState != null) {
                    triggerUiState(shiftState.copy(isRunning = true))
                }
            }

        }
        toStartTimer?.start()
    }

    private fun triggerToEndTimer(time: Long) {
        cancelAllTimers()
        toEndTimer = object : CountDownTimer(time, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _toEndTimeState.value =
                    DateTimeUtils.formatCountDownTimerHM(millisUntilFinished)
            }

            override fun onFinish() {
                talqaHandler.loadTalqaRunningShift()
            }

        }
        toEndTimer?.start()
    }

    private fun cancelAllTimers() {
        toStartTimer?.cancel()
        toEndTimer?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelAllTimers()
    }

}