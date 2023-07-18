package com.shgardi.courier.talqa.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.data.utils.datetime.DateUtils
import com.shgardi.basecore.data.utils.datetime.DateUtils.convertLongToDate
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.basecore.utils.toStringDateWithoutTime
import com.shgardi.courier.talqa.domain.GetTalqaRunningProgramUseCase
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TalqaMainViewModel @Inject constructor(
    private val getTalqaRunningProgramUseCase: GetTalqaRunningProgramUseCase
) : ViewModel() {

    val uiState = MutableStateFlow<NetworkResource<TalqaMainUiState>>(NetworkResource.loading())
    var programId: Int? = null

    init {
        getTalqaProgram()
    }

    private fun getTalqaProgram() {
        viewModelScope.launch {
            uiState.value = getTalqaRunningProgramUseCase.invoke().map {
                programId = it?.response?.programId
                TalqaMainUiState(
                    programId = it?.response?.programId,
                    startingDate = convertLongToDate(it?.response?.startDate?.toLong()),
                    endingDate = convertLongToDate(it?.response?.endDate?.toLong()),
                    totalProgramSalary = it?.response?.totalProgramSalary!!,
                    monthlySalary = it.response.monthlySalary.toString(),
                    isHasProgram = it.response.programId != null
                )
            }
        }
    }

}