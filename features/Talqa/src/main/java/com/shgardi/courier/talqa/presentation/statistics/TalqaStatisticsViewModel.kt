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
                        earnToday = response?.actualAchievementInDay?.toInt() ?: 0,
                        hoursByNumbers = response?.actualStayInTimeHours ?: 0.0,
                        hoursByPercentage = response?.percentageOfStainingTime?.toInt()
                            ?: 0,
                        bonus = response?.rewards?.formatDecimal().toString(),
                        numberOfAcceptedOrder = response?.acceptedOrders.toString(),
                        totalOrders = response?.totalOrder.toString(),
                        deliveredOrders = response?.acceptedOrders.toString(),
                        shiftCap = response?.dayPrice?.formatDecimal().toString(),
                        deliveryFee = response?.deliveryFees?.formatDecimal().toString(),
                        penaltiesAmount = response?.deductionsAmount?.formatDecimal()
                            .toString(),
                        penaltiesCount = response?.deductionsCount.toString(),
                        penaltiesPercentage = response?.deductionsPercentage?.toInt() ?: 0,
                        numberOfAcceptedOrderProgres = response?.acceptedOrders ?: 0,
                        totalOrdersInt = response?.totalOrder ?: 0,
                        remainingAmountToTransfer = response?.remainingAmountToTransfer?.toInt() ?:0,
                        earnedTodayPercentage = if (response?.dayPrice != 0.0) response?.actualAchievementInDay?.div(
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
