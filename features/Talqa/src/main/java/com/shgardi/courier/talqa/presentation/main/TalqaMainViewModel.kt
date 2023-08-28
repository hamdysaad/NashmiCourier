package com.shgardi.courier.talqa.presentation.main

import androidx.lifecycle.viewModelScope
import com.shgardi.base.utils.datetime.DateFormats
import com.shgardi.base.utils.datetime.DateTimeUtils
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.basecore.utils.formatDecimal
import com.shgardi.courier.talqa.domain.GetTalqaRunningProgramUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaMainViewModel @Inject constructor(
    private val getTalqaRunningProgramUseCase: GetTalqaRunningProgramUseCase
) : BaseViewModel<TalqaMainUiState>() {
    private var programId: Long? = null

    init {
        getTalqaProgram()
    }

    private fun getTalqaProgram() {
        viewModelScope.launch {
            getTalqaRunningProgramUseCase.invoke().collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        if (it.data?.response == null) {
                            triggerUiState(TalqaMainUiState(isHasProgram = false))
                            return@collectLatest
                        }
                        val response = it.data!!.response!!
                        programId = response.programId
                        triggerUiState(
                            TalqaMainUiState(
                                program = TalqaMainUiState.Program(
                                    programId = programId,
                                    startingDate = DateTimeUtils.format(response.startDate, DateFormats.DD_MONTH_YY),
                                    endingDate = DateTimeUtils.format(response.endDate, DateFormats.DD_MONTH_YY),
                                    monthlySalary = response.monthlySalary.formatDecimal(),
                                ),
                                isHasProgram = true
                            )
                        )
                    }

                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    fun getProgramId(): Long? {
        return programId
    }

    override fun state(): Flow<TalqaMainUiState> {
        return state.filterIsInstance()
    }

}