package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.courier.talqa.shifts_list.ShiftItem
import com.shgardi.courier.talqa.shifts_list.TalqaShiftsListUiState
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetDriverShiftsListUseCase @Inject constructor(
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend fun invoke(programId: String): NetworkResource<TalqaShiftsListUiState>{
        return withContext(dispatcher){
            repository.getTalqaProgramShifts(programId).map {response->
                TalqaShiftsListUiState(
                    startingDate = response?.startDate ?: "",
                    endingDate = response?.endDate ?: "",
                    shiftsList = response?.talqaDriverProgramShifts?.map {
                        ShiftItem(
                            shiftStatus = it.programShiftStatus,
                            startingTime = it.timeFrom,
                            endingTime = it.timeTo,
                            shiftIncome = it.actualAchievementInDay.toString(),
                            date = ""
                        )
                    } ?: emptyList()
                )
            }
        }
    }
}