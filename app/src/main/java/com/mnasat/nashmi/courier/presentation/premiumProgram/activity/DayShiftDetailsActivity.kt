package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityDayShiftDetailsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayShiftDetails

class DayShiftDetailsActivity : BasePremiumProgramActivity<ActivityDayShiftDetailsBinding>() {

    var dayShiftDetails: DayShiftDetails = DayShiftDetails()

    override val layoutRes: Int
        get() = R.layout.activity_day_shift_details

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        updateUI()

        callApi()

    }

    private fun callApi() {
        showDialogLoading()
        val request = ShiftDetailsForDateRequest()
        vm.getShiftDetailsForDate(request) {
            dayShiftDetails = it
            updateUI()
            hideDialogLoading()
        }
    }

    private fun updateUI() {
        binding.activity = this
    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, DayShiftDetailsActivity::class.java))
        }
    }
}