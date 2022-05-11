package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityDayShiftDetailsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayShiftDetails
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogShiftInfo
import ir.mahozad.android.PieChart
import ir.mahozad.android.unit.Dimension

class DayShiftDetailsActivity : BasePremiumProgramActivity<ActivityDayShiftDetailsBinding>() {

    var dayShiftDetails: DayShiftDetails = DayShiftDetails()
    var request: ShiftDetailsForDateRequest = ShiftDetailsForDateRequest()

    override val layoutRes: Int
        get() = R.layout.activity_day_shift_details

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        getPassedArgs()

        updateUI()

        callApi()

    }

    fun openInfo() {
        DialogShiftInfo().showDialog(this)
    }

    private fun getPassedArgs() {
        intent.getStringExtra(ARG_DAY_SHIFT_REQUEST)?.let {
            ShiftDetailsForDateRequest.toModel(it)?.let { shiftDetailsForDateRequest ->
                request = shiftDetailsForDateRequest
            }
        }
    }

    private fun callApi() {
        showDialogLoading()
        vm.getShiftDetailsForDate(request) {
            dayShiftDetails = it
            updateUI()
            hideDialogLoading()
        }
    }

    private fun updatePieChart() {
        val slicesList = listOf(
            PieChart.Slice(
                dayShiftDetails.getMissedRatio(),
                dayShiftDetails.getMissedColor(this),
                label = ""
            ),
            PieChart.Slice(
                dayShiftDetails.getAcceptRatio(),
                dayShiftDetails.getAcceptColor(this),
                label = ""
            )
        )


        binding.orders.pieChartOrders.apply {
            slices = slicesList
            this.holeRatio = 0.6f
            this.centerLabel = dayShiftDetails.getPercentageRatio()
            this.isCenterLabelEnabled = true
            this.isAnimationEnabled = true
            this.centerLabelFont = Typeface.DEFAULT_BOLD
            this.centerLabelSize = Dimension.PX(70f)
            this.centerLabelColor = ContextCompat.getColor(context, R.color.outer_space)
        }
    }

    val Float.toSp get() = this * Resources.getSystem().displayMetrics.scaledDensity

    private fun updateUI() {
        binding.activity = this
        updatePieChart()
    }

    companion object {
        const val ARG_DAY_SHIFT_REQUEST = "argDayShiftRequest"

        fun start(context: Context, request: ShiftDetailsForDateRequest) {
            context.startActivity(Intent(context, DayShiftDetailsActivity::class.java).apply {
                putExtra(ARG_DAY_SHIFT_REQUEST, request.toString())
            })
        }
    }
}