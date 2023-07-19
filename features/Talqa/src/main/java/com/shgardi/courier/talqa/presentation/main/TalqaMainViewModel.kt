package com.shgardi.courier.talqa.presentation.main

import androidx.lifecycle.viewModelScope
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats.DD_MONTH_YY
import com.shgardi.courier.talqa.dateTimeUtils.DateTimeUtils.format
import com.shgardi.courier.talqa.domain.GetTalqaRunningProgramUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TalqaMainViewModel @Inject constructor(
    private val getTalqaRunningProgramUseCase: GetTalqaRunningProgramUseCase
) : BaseViewModel<TalqaMainUiState>() {
    private var programId: Int? = null

    init {
        getTalqaProgram()
    }

    private fun getTalqaProgram() {
        viewModelScope.launch {
            getTalqaRunningProgramUseCase.invoke().collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        programId = it.data?.response?.programId
                        triggerUiState(
                            TalqaMainUiState(
                                programId = it.data?.response?.programId,
                                startingDate = format(it.data?.response?.startDate!!, DD_MONTH_YY),
                                endingDate = format(it.data?.response?.endDate!!, DD_MONTH_YY),
                                totalProgramSalary = it.data?.response?.totalProgramSalary!!,
                                monthlySalary = String.format(
                                    Locale.ENGLISH,
                                    "%.2f",
                                    it.data?.response!!.monthlySalary
                                ),
                                isHasProgram = it.data?.response!!.programId != null
                            )
                        )
                    }

                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    fun getProgramId(): Int? {
        return programId
    }

    override fun state(): Flow<TalqaMainUiState> {
        return state.filterIsInstance()
    }

}