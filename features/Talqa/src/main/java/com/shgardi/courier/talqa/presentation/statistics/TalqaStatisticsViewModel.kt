package com.shgardi.courier.talqa.presentation.statistics

import androidx.lifecycle.viewModelScope
import com.shgardi.base.utils.datetime.DateFormats
import com.shgardi.base.utils.datetime.DateTimeUtils
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.courier.talqa.domain.GetTalqaStatisticsUseCase
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TalqaStatisticsViewModel @Inject constructor(
    private val getTalqaStatisticsUseCase: GetTalqaStatisticsUseCase
) : BaseViewModel<TalqaStatisticsUiState>() {


    override fun state(): kotlinx.coroutines.flow.Flow<TalqaStatisticsUiState> {
        return state.filterIsInstance()
    }

     fun getStatistics(shiftId: Int) {
        viewModelScope.launch {
            getTalqaStatisticsUseCase.invoke(shiftId).collect {
                val response = it.data!!.response
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(
                            TalqaStatisticsUiState(
                                date = DateTimeUtils.format(
                                    response.timeFrom, DateFormats.MMM_dd_yyyy
                                ),
                                earnToday = response.actualAchievementInDay.toInt(),
                                hoursByNumbers = response.actualStayInTimeHours.toInt(),
                                dayPrice =response.dayPrice.toInt(),
                                hoursByBersntage = response.percentageOfStainingTime.toInt(),
                                bonus =response.bonus,
                                numberOfAcceptedOrder = response.acceptedOrders,
                                totalOrders = response.totalOrder,
                                deliveredOrders = response.acceptedOrders,
                                shiftCap = response.dayPrice,
                                deliveryFee = response.deliveryFees,
                                rejectedOrders = response.rejectedOrderDeduction,
                                openingDeduction = response.stayInTimeDeduction
                            )
                        )
                    }

                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }
    }
}
