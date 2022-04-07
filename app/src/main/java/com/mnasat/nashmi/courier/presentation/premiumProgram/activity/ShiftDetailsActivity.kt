package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityShiftDetailsBinding

class ShiftDetailsActivity : BasePremiumProgramActivity<ActivityShiftDetailsBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_shift_details


    companion object {

        fun start(context: Context?) {
            context?.startActivity(Intent(context, ShiftDetailsActivity::class.java))
        }
    }
}