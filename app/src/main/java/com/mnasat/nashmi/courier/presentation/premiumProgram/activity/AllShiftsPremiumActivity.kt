package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAllShiftsPremiumBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftsPremiumAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.ShiftsFilterDialog
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.PremiumShiftNotification
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills

class AllShiftsPremiumActivity : BasePremiumProgramActivity<ActivityAllShiftsPremiumBinding>() {
    private var adapter: AllShiftsPremiumAdapter? = null
    var selectedFilter: Int? = null
    override val layoutRes: Int
        get() = R.layout.activity_all_shifts_premium

    override fun initUI(savedInstanceState: Bundle?) {

        updateUI()

        callApi()

        PremiumShiftNotification.push()
    }

    private fun callApi() {
        showDialogLoading()
        vm.getPremiumShifts {
            if (it.isEmpty()) {
                VerifyGuaranteedActivity.start(this)
                finish()
                return@getPremiumShifts
            }

            hideDialogLoading()
            initAdapter(vm.getAllShifts())
            updateUI()
        }

        vm.emptyShiftsLD.observe(this) {
            VerifyGuaranteedActivity.start(this)
        }
    }

    private fun updateUI() {
        binding?.activity = this
        binding?.header?.activity = this
        binding?.vm = vm
    }

    private fun initAdapter(items: List<PremiumShiftUIState>?) {

        adapter = AllShiftsPremiumAdapter(this, items)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding?.rv.apply {
            this?.layoutManager = layoutManager
            this?.adapter = adapter
        }

    }

    fun onAddShift() {
        ClickUtills.canClick {
            VerifyGuaranteedActivity.start(this)
        }

    }

    fun onClickFilter() {

        ClickUtills.canClick {
            ShiftsFilterDialog(this, selectedFilter).showDialog {
                selectedFilter = it
                adapter?.filter(vm.filterAllShifts(selectedFilter))
            }
        }
    }


    companion object {

        fun start(context: Context) {
            context.startActivity(Intent(context, AllShiftsPremiumActivity::class.java))
        }
    }
}