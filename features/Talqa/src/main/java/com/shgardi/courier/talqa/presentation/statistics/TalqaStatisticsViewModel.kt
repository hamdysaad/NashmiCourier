package com.shgardi.courier.talqa.presentation.statistics

import androidx.lifecycle.viewModelScope
import com.shgardi.base.utils.datetime.DateFormats
import com.shgardi.base.utils.datetime.DateTimeUtils.format
import com.shgardi.basecore.presentation.bases.BaseViewModel
import com.shgardi.basecore.utils.formatDecimal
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
            triggerLoadingState()
            val apiResponse = getTalqaStatisticsUseCase.invoke(shiftId)
            if (apiResponse.status == Status.SUCCESS && apiResponse.data?.response != null) {
                val response = apiResponse.data?.response!!
                triggerUiState(
                    TalqaStatisticsUiState(
                        date = format(
                            response.timeFrom, DateFormats.MMM_dd_yyyy
                        ),
                        earnToday = response.actualAchievementInDay.formatDecimal(),
                        hoursByNumbers = response.actualStayInTimeHours,
                        hoursByPercentage = response.percentageOfStainingTime.toInt(),
                        bonus = response.bonus.formatDecimal(),
                        numberOfAcceptedOrder = response.acceptedOrders.toString(),
                        totalOrders = response.totalOrder.toString(),
                        deliveredOrders = response.acceptedOrders.toString(),
                        shiftCap = response.dayPrice.formatDecimal(),
                        deliveryFee = response.deliveryFees.formatDecimal(),
                        rejectedOrders = response.rejectedOrderDeduction.formatDecimal(),
                        openingDeduction = response.stayInTimeDeduction.formatDecimal(),
                        penaltiesAmount = response.penaltiesAmount.formatDecimal(),
                        penaltiesCount = response.penaltiesCount.toString(),
                        penaltiesPercentage = response.penaltiesPercentage.toInt(),
                        numberOfAcceptedOrderProgres = response.acceptedOrders,
                        totalOrdersInt = response.totalOrder,
                        remainingAmountToTransfer = response.remainingAmountToTransfer.formatDecimal(),
                        earnedTodayPercentage = if (response.dayPrice != 0.0) response.actualAchievementInDay.div(
                            response.dayPrice
                        ).times(100).toInt() else 0
                    )
                )
            }else {
                triggerErrorState(apiResponse.message)
            }
        }
    }
}
