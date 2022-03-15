package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAllShiftsPremiumBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftsPremiumAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.ShiftsFilterDialog

class AllShiftsPremiumActivity : BasePremiumProgramActivity<ActivityAllShiftsPremiumBinding>() {
    var selectedFilter: Int? = null
    var isEnableAdd = false
    override val layoutRes: Int
        get() = R.layout.activity_all_shifts_premium

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this

        val accepted = PremiumShiftUIState()
        accepted.driverStatus = DriverShiftStatus.Approved.type
        accepted.city = Name("GisaAR", "Giza")
        accepted.zone = Name("GisaAR", "Giza")
        accepted.governorate = Name("GisaAR", "Giza")
        val pending = PremiumShiftUIState()
        pending.driverStatus = DriverShiftStatus.Pending.type
        pending.city = Name("GisaAR", "Giza")
        pending.zone = Name("GisaAR", "Giza")
        pending.governorate = Name("GisaAR", "Giza")
        val rejected = PremiumShiftUIState()
        rejected.driverStatus = DriverShiftStatus.Reject.type
        rejected.city = Name("GisaAR", "Giza")
        rejected.zone = Name("GisaAR", "Giza")
        rejected.governorate = Name("GisaAR", "Giza")
        val block = PremiumShiftUIState()
        block.driverStatus = DriverShiftStatus.Blocked.type
        block.city = Name("GisaAR", "Giza")
        block.zone = Name("GisaAR", "Giza")
        block.governorate = Name("GisaAR", "Giza")

        val list = arrayListOf(
           block, accepted,
            pending,
            rejected,
        accepted)

        if (list.lastOrNull()?.driverStatus == DriverShiftStatus.Reject.type
            || list.lastOrNull()?.driverStatus == DriverShiftStatus.Blocked.type
        )
            isEnableAdd = true
//        showAllShifts(vm.repo.premiumShiftsList)
        showAllShifts(list)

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
        PremiumProgramApplyActivity.start(this)
    }

    fun onClickFilter() {
        ShiftsFilterDialog(this, selectedFilter).showDialog {
            selectedFilter = it?.type
        }
    }

    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, AllShiftsPremiumActivity::class.java))
        }
    }
}