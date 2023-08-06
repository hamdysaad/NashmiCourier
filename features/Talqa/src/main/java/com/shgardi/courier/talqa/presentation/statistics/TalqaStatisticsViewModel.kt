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
import java.text.DecimalFormat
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
            if (apiResponse.status == Status.SUCCESS) {
                val decimalFormat = DecimalFormat("#.#")
                val response = apiResponse.data?.response
                triggerUiState(
                    TalqaStatisticsUiState(
                        date = DateTimeUtils.format(
                            response?.timeFrom ?: 0, DateFormats.MMM_dd_yyyy
                        ),
                        earnToday = response?.actualAchievementInDay?.toInt() ?: 0,
                        hoursByNumbers = response?.actualStayInTimeHours ?: 0.0,
                        hoursByPercentage = response?.percentageOfStainingTime?.toInt()
                            ?: 0,
                        bonus = decimalFormat.format(response?.bonus).toString(),
                        numberOfAcceptedOrder = response?.acceptedOrders.toString(),
                        totalOrders = decimalFormat.format(response?.totalOrder).toString(),
                        deliveredOrders = decimalFormat.format(response?.acceptedOrders).toString(),
                        shiftCap = decimalFormat.format(response?.dayPrice).toString(),
                        deliveryFee = decimalFormat.format(response?.deliveryFees).toString(),
                        rejectedOrders = decimalFormat.format(response?.rejectedOrderDeduction)
                            .toString(),
                        openingDeduction = decimalFormat.format(response?.stayInTimeDeduction)
                            .toString(),
                        penaltiesAmount = decimalFormat.format(response?.penaltiesAmount)
                            .toString(),
                        penaltiesCount = decimalFormat.format(response?.penaltiesCount).toString(),
                        penaltiesPercentage = response?.penaltiesPercentage?.toInt() ?: 0,
                        numberOfAcceptedOrderProgres = if (response?.acceptedOrders != 0) response?.acceptedOrders?.div(
                            response.totalOrder
                        )
                            ?.times(100) ?: 0 else 0,
                        totalOrdersInt = response?.totalOrder ?: 0,
                        earnedTodayPercentage = if (response?.actualAchievementInDay != 0.0) response?.actualAchievementInDay?.div(
                            response.dayPrice
                        )
                            ?.times(100)?.toInt() ?: 0 else 0
                    )
                )
            }
        }
    }
}
