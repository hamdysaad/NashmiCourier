package com.shgardi.courier.talqa.shifts_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.courier.talqa.domain.GetDriverShiftsListUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaShiftsListViewModel @Inject constructor(
    private val getDriverShiftsListUseCase: GetDriverShiftsListUseCase
): ViewModel() {

    private val _shiftListUiState = MutableStateFlow<TalqaShiftsListUiState?>(null)
    val dateFilterState = MutableStateFlow(DateFilterUIState())

//    val uiState = _shiftListUiState.combine(_dateFilterState) { u1, u2 ->
//        if (u2.from == null || u2.to == null) return@combine u1?.shiftsList
//        else {
//            val localDate = SimpleDateFormat("dd/MM/yyyy")
//            u1?.shiftsList?.filter {
//                val dateInLong = localDate.parse(it.date)
//                dateInLong.toStringDateWithoutTime()
//                dateInLong!!.after(Date(u2.from)) && dateInLong.before(Date(u2.to))
//            }
//        }
//    }

    fun getShiftsList(programId: String) {
        viewModelScope.launch {
            val shiftsListResponse = getDriverShiftsListUseCase.invoke(programId)
            if (shiftsListResponse.status == Status.SUCCESS) {
                dateFilterState.value =
                    DateFilterUIState(
                        shiftsListResponse.data?.response?.startDate?.toLong()?.times(1000L),
                        shiftsListResponse.data?.response?.endDate?.toLong()?.times(1000L)
                    )
            }
        }
    }

    data class DateFilterUIState(
        val from: Long? = null,
        val to: Long? = null,
    )
}