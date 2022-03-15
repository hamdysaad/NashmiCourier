package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAllShiftsPremiumBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftsPremiumAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState

class AllShiftsPremiumActivity : BasePremiumProgramActivity<ActivityAllShiftsPremiumBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_all_shifts_premium

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()
    }

    private fun updateUI() {
        val response = vm.repo.response
        binding?.activity = this
        binding?.header?.activity = this

        showAllShifts(emptyList())

    }

    private fun showAllShifts(items: List<PremiumShiftUIState>?) {

        val adapter = AllShiftsPremiumAdapter(this, items)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }

    }

    fun add() {

    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, AllShiftsPremiumActivity::class.java))
        }
    }
}