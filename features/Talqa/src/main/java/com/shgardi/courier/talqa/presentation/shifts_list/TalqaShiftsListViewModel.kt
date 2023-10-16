package com.shgardi.courier.talqa.presentation.shifts_list

import androidx.lifecycle.viewModelScope
import com.shgardi.base.utils.datetime.DateTimeUtils
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.basecore.utils.formatDecimal
import com.shgardi.courier.talqa.domain.GetDriverShiftsListUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaShiftsListViewModel @Inject constructor(
    private val getDriverShiftsListUseCase: GetDriverShiftsListUseCase
) : BaseViewModel<TalqaShiftsListUiState>() {

    val dateFilterState = MutableStateFlow(DateFilterUIState())

    override fun state(): Flow<TalqaShiftsListUiState> {
        return state.filterIsInstance<TalqaShiftsListUiState>()
            .combine(dateFilterState) { state, date ->
                if (date.to == null || date.from == null) state
                else {
                    val filteredList = state.copy(
                        shiftsList = state.shiftsList.filter {
                            (DateTimeUtils.convertUtcToDeviceTimeZone(it.startingTime) >= date.from)
                                    && (DateTimeUtils.convertUtcToDeviceTimeZone(it.startingTime) <= getTheEndOfTheDay(date.to))
                        }
                    )
                    filteredList
                }
            }
    }

    private fun getTheEndOfTheDay(date: Long): Long {
        return DateTimeUtils.removeMinute(DateTimeUtils.addDay(date))
    }

    fun getShiftsList(programId: String) {
        viewModelScope.launch {
            getDriverShiftsListUseCase.invoke(programId).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(
                            TalqaShiftsListUiState(
                                startingDate = it.data?.response?.startDate,
                                endingDate = it.data?.response?.endDate,
                                shiftsList = it.data?.response?.talqaDriverProgramShifts?.map { item ->
                                    ShiftItemUiState(
                                        shiftStatus = item.programShiftStatus,
                                        startingTime = item.timeFrom,
                                        endingTime = item.timeTo,
                                        shiftIncome = (item.actualAchievementInDay?.formatDecimal()
                                            ?: 0.0).toString(),
                                        shiftId = item.shiftId,
                                        hasStatistics = item.isStatisticsCalculated
                                    )
                                } ?: emptyList()
                            ))
                    }

                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }
    }

    data class DateFilterUIState(
        val from: Long? = null,
        val to: Long? = null,
    )

}