package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityDayShiftDetailsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest

class DayShiftDetailsActivity : BasePremiumProgramActivity<ActivityDayShiftDetailsBinding>() {


    override val layoutRes: Int
        get() = R.layout.activity_day_shift_details

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

        callApi()

    }

    private fun callApi() {
        val request = ShiftDetailsForDateRequest()
        vm.getShiftDetailsForDate(request) {

        }
    }

    private fun updateUI() {

    }

    companion object {
        fun start(context: Context) {
            context.startActivity(Intent(context, DayShiftDetailsActivity::class.java))
        }
    }
}