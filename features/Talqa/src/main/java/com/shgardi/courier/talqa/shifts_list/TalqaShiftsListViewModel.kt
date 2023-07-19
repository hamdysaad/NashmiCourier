package com.shgardi.courier.talqa.shifts_list

import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.domain.GetDriverShiftsListUseCase
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaShiftsListViewModel @Inject constructor(
    private val getDriverShiftsListUseCase: GetDriverShiftsListUseCase
) : BaseViewModel<TalqaShiftsListUiState>() {

    val dateFilterState = MutableStateFlow(DateFilterUIState())
    var shiftsList = listOf<ShiftItemUiState>()


    override fun state(): Flow<TalqaShiftsListUiState> {
        return state.filterIsInstance()
    }

    fun getShiftsList(programId: String) {
        viewModelScope.launch {
            getDriverShiftsListUseCase.invoke(programId).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(TalqaShiftsListUiState(
                            startingDate = it.data?.response?.startDate,
                            endingDate = it.data?.response?.endDate,
                            shiftsList = it.data?.response?.talqaDriverProgramShifts?.map { item ->
                                ShiftItemUiState(
                                    shiftStatus = item.programShiftStatus,
                                    startingTime = item.timeFrom,
                                    endingTime = item.timeTo,
                                    shiftIncome = item.actualAchievementInDay.toString(),
                                    shiftId = item.shiftId,
                                )
                            } ?: emptyList()
                        ))
                    }
                    else ->{
                        triggerErrorState(it.message)
                    }
                }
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