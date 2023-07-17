package com.shgardi.courier.talqa.shifts_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.courier.talqa.domain.GetDriverShiftsListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class TalqaShiftsListViewModel @Inject constructor(
    private val getDriverShiftsListUseCase: GetDriverShiftsListUseCase
): ViewModel() {

    private val _shiftListUiState = MutableStateFlow<List<ShiftItem>>(emptyList())
    private val _dateFilterState = MutableStateFlow(DateFilterUIState())
    val uiState = _shiftListUiState.combine(_dateFilterState) { u1, u2 ->
        if (u2.from == null || u2.to == null) return@combine u1
        else {
            val localDate = SimpleDateFormat("dd/MM/yyyy")
            u1.filter {
                val dateInLong = localDate.parse(it.date)
                dateInLong.after(Date(u2.from)) && dateInLong.before(Date(u2.to))
            }
        }
    }

    private fun getShiftsList(programId: String){
        viewModelScope.launch {
            val test = getDriverShiftsListUseCase.invoke(programId)
        }
    }

    data class DateFilterUIState(
        val from: Long? = null,
        val to: Long? = null,
    )
}