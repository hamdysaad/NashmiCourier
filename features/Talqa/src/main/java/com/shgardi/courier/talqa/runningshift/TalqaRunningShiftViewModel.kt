package com.shgardi.courier.talqa.runningshift

import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.runningshift.uistate.ShiftUiState
import com.shgardi.courier.talqa.runningshift.uistate.ZoneUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject

@HiltViewModel
internal class TalqaRunningShiftViewModel @Inject constructor() : BaseViewModel<ShiftUiState>() {

    override fun state(): Flow<ShiftUiState> {
        return state.filterIsInstance()
    }

    init {
        loadDummyData()
    }

    private fun loadDummyData() {
        launchInViewModelScope {
            triggerLoadingState()
            delay(3000)
            triggerUiState(
                ShiftUiState(
                    zone = ZoneUiState(
                        isInZone = true,
                        zoneName = "Zone name"
                    ),
                    isRunning = false,
                    remainingTimeToEnd = "01 : 20",
                    remainingTimeToStart = "01:55:33",
                    monthlySalary = 5000.0,
                    todayIncome = 173.0
                )
            )
        }
    }

}