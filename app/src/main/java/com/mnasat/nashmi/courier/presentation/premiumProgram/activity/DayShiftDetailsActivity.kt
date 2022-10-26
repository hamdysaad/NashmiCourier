package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityDayShiftDetailsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayShiftDetails
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogShiftInfo
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DayShiftDetailsActivity : BasePremiumProgramActivity<ActivityDayShiftDetailsBinding>() {

    var dayShiftDetails: DayShiftDetails = DayShiftDetails()
    var request: ShiftDetailsForDateRequest = ShiftDetailsForDateRequest()

    override val layoutRes: Int
        get() = R.layout.activity_day_shift_details

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        binding.activity = this
        getPassedArgs()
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

    private fun setPieChart() {
        binding.orders.ordersChart.pieChart.slices =
            dayShiftDetails.getOrdersPieChartModel().getSlices(this)
        binding.staying.inZone.pieChart.slices =
            dayShiftDetails.getInZonePieChartModel().getSlices(this)
        binding.staying.Online.pieChart.slices =
            dayShiftDetails.getOnlinePieChartModel().getSlices(this)
    }

    private fun updateUI() {
        binding.activity = this
        setPieChart()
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