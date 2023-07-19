package com.shgardi.courier.talqa.shifts_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.courier.talqa.domain.GetDriverShiftsListUseCase
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaShiftsListViewModel @Inject constructor(
    private val getDriverShiftsListUseCase: GetDriverShiftsListUseCase
) : ViewModel() {

    val dateFilterState = MutableStateFlow(DateFilterUIState())
    var shiftsList = listOf<ShiftItemUiState>()
    val getShiftListResponseUiState = MutableStateFlow<NetworkResource<TalqaShiftsListUiState>>(NetworkResource.loading())

    fun getShiftsList(programId: String) {
        viewModelScope.launch {
            val shiftsListResponse = getDriverShiftsListUseCase.invoke(programId)
            getShiftListResponseUiState.value = shiftsListResponse.map {
                TalqaShiftsListUiState(
                    startingDate = it?.response?.startDate,
                    endingDate = it?.response?.endDate,
                    shiftsList = it?.response?.talqaDriverProgramShifts?.map { item->
                        ShiftItemUiState(
                            shiftStatus = item.programShiftStatus,
                            startingTime = item.timeFrom,
                            endingTime = item.timeTo,
                            shiftIncome = item.actualAchievementInDay.toString(),
                            shiftId = item.shiftId,
                        )
                    } ?: emptyList()
                )
            }
            if (shiftsListResponse.status == Status.SUCCESS) {
                shiftsList = shiftsListResponse.data?.response?.talqaDriverProgramShifts?.map {
                    ShiftItemUiState(
                        shiftStatus = it.programShiftStatus,
                        startingTime = it.timeFrom,
                        endingTime = it.timeTo,
                        shiftIncome = it.actualAchievementInDay.toString(),
                        shiftId = it.shiftId,
                    )
                } ?: emptyList()
            }
        }
    }

    fun updateDate(first: Long?, second: Long?) {
        dateFilterState.value = DateFilterUIState(first, second)
    }

    data class DateFilterUIState(
        val from: Long? = null,
        val to: Long? = null,
    )
}