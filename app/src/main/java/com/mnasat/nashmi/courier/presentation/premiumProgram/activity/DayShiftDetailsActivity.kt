package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityDayShiftDetailsBinding

class DayShiftDetailsActivity : BasePremiumProgramActivity<ActivityDayShiftDetailsBinding>() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_day_shift_details)
    }

    override val layoutRes: Int
        get() = R.layout.activity_day_shift_details

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

        callApi()

    }

    private fun callApi() {

    }

    private fun updateUI() {

    }
}