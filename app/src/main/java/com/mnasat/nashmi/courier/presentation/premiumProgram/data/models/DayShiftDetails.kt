package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal
import ir.mahozad.android.PieChart
import ir.mahozad.android.unit.Dimension
import kotlin.math.roundToInt
import kotlin.time.times

data class DayShiftDetails(
    val acceptOrder: Int = 0,
    val actualAmount: Double? = 0.0,
    val cancelOrder: Int = 0,
    val declinedOrder: Int = 0,
    val endDate: String? = "",
    val shiftHours: Int = 0,
    val startDate: String? = "",
    val timeFrom: String? = "",
    val timeOutOrder: Int = 0,
    val timeTo: String? = "",
    val totalAmount: Double? = 0.0,
    val totalOrder: Int = 0,
    val isGuarantee: Boolean = false,
    val isAchievedStayingInTime: Boolean = false,
    val isAchievedStainingInZone: Boolean = false,
    val percentageOffStainingTime: Double = 0.0,
    val percentageOffStainingInZone: Double = 0.0,
) {
    fun amountStr() = actualAmount.toString()

    fun getAcceptRatio(): Float {
        if (totalOrder == 0)
            return 1f
        return (acceptOrder.toFloat() / totalOrder.toFloat())
    }

    fun getMissedRatio() = 1f - getAcceptRatio()
    fun getPercentageRatio(): String {
        return getAcceptRatio().toDouble().times(100).roundToInt().toString().plus("%    ")
    }

    fun getMissedColor(context: Context) = ContextCompat.getColor(context, R.color.white_smoke)
    fun getAcceptColor(context: Context) =
        ContextCompat.getColor(context, R.color.outrageous_orange)

    fun getShiftStateBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                if (isGuarantee) R.drawable.premuim_shift_pending else R.drawable.premuim_shift_pending,
                null
            )
        }
    }

    //staying in zone
    fun inZoneModel() =
        PieChartItem().color(R.color.red_orange).percentage("10%")
            .title(R.string.in_zone).textColor(R.color.taupe)

    fun outOfZoneModel() = PieChartItem().color(R.color.platinum).percentage("90%")
        .title(R.string.out_of_zone).textColor(R.color.manatee)

    //staying online
    fun onlineModel() = PieChartItem().color(R.color.shamrock).percentage("10%")
        .title(R.string.online).textColor(R.color.taupe)

    fun offlineModel() = PieChartItem().color(R.color.red_orange).percentage("10%")
        .title(R.string.offline).textColor(R.color.manatee)

    //orders pie chart
    fun completedModel(context: Context) =
        PieChartItem().color(R.color.red_orange).percentage("${acceptOrder}/${totalOrder}")
            .title(R.string.complete_shift).textColor(R.color.taupe).textSize(14f)

    fun rejectedModel() = PieChartItem().color(R.color.platinum).percentage("$declinedOrder")
        .title(R.string.reject_shift).textColor(R.color.manatee)

    fun canceledModel() = PieChartItem().color(R.color.platinum).percentage("$cancelOrder")
        .title(R.string.cancel_shift).textColor(R.color.manatee)

    fun timeoutModel() =PieChartItem().color(R.color.platinum).percentage("$timeOutOrder")
        .title(R.string.timeout_shift).textColor(R.color.manatee)

    fun getIsGuaranteeColor(context: Context) =
        ContextCompat.getColor(context, if (isGuarantee) R.color.white_smoke else R.color.shamrock)


    fun setOrdersPieChart(pieChart: PieChart, context: Context) {
        val slicesList = listOf(
            PieChart.Slice(
                getMissedRatio(),
                getMissedColor(context),
                label = String()
            ),
            PieChart.Slice(
                getAcceptRatio(),
                getAcceptColor(context),
                label = String()
            )
        )
        pieChart.apply {
            slices = slicesList
            this.centerLabel = getPercentageRatio()
            this.centerLabelSize = Dimension.PX(30f)
            this.holeRatio = 0.7f
            this.isCenterLabelEnabled = true
            this.isAnimationEnabled = true
            this.centerLabelFont = Typeface.DEFAULT_BOLD
            this.centerLabelSize = Dimension.PX(20f)
            this.centerLabelColor = ContextCompat.getColor(context, R.color.outer_space)

        }
    }

    fun setStayingInZonePieChart(pieChart: PieChart, context: Context) {
        val slicesList = listOf(
            PieChart.Slice(
                getMissedRatio(),
                getMissedColor(context),
                label = String()
            ),
            PieChart.Slice(
                getAcceptRatio(),
                getAcceptColor(context),
                label = String()
            )
        )
        pieChart.apply {
            slices = slicesList
            this.centerLabel = getPercentageRatio()
            this.centerLabelSize = Dimension.PX(30f)
            this.holeRatio = 0.7f
            this.isCenterLabelEnabled = true
            this.isAnimationEnabled = true
            this.centerLabelFont = Typeface.DEFAULT_BOLD
            this.centerLabelSize = Dimension.PX(20f)
            this.centerLabelColor = ContextCompat.getColor(context, R.color.outer_space)

        }
    }

    fun setStayingOnlinePieChart(pieChart: PieChart, context: Context) {
        val slicesList = listOf(
            PieChart.Slice(
                getMissedRatio(),
                getMissedColor(context),
                label = String()
            ),
            PieChart.Slice(
                getAcceptRatio(),
                getAcceptColor(context),
                label = String()
            )
        )
        pieChart.apply {
            slices = slicesList
            this.centerLabel = getPercentageRatio()
            this.centerLabelSize = Dimension.PX(30f)
            this.holeRatio = 0.7f
            this.isCenterLabelEnabled = true
            this.isAnimationEnabled = true
            this.centerLabelFont = Typeface.DEFAULT_BOLD
            this.centerLabelSize = Dimension.PX(20f)
            this.centerLabelColor = ContextCompat.getColor(context, R.color.outer_space)

        }
    }
}