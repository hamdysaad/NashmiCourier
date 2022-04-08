package com.mnasat.nashmi.courier.presentation.premiumProgram.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.utils.Timber
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityShiftDetailsBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.AllShiftDaysAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayUiState
import com.mnasat.nashmi.courier.presentation.premiumProgram.dialog.DialogShiftInfo

class ShiftDetailsActivity : BasePremiumProgramActivity<ActivityShiftDetailsBinding>() {
    private var shiftId: Int? = 0
    override val layoutRes: Int
        get() = R.layout.activity_shift_details

    private var shiftDetailsAdapter: AllShiftDaysAdapter? = null

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        updateUI()
        callApi()
    }

    fun onClickInfo() {
        DialogShiftInfo().showDialog(this)
    }

    private fun updateUI() {
        binding.activity = this
        binding.lifecycleOwner = this
    }

    private fun callApi() {
        shiftId = intent.getIntExtra(SHIFT_ID, 0)
        showDialogLoading()
        vm.getShiftDetails(shiftId) {
            hideDialogLoading()
            binding.item = it
            initAdapter(it?.shiftDays)
            updateUI()
        }

    }

    private fun initAdapter(items: List<DayUiState?>?) {

        shiftDetailsAdapter = AllShiftDaysAdapter(this, items) {
            // todo create new object and navigate to DiaShiftDetailsActivity
            Timber.d("${ShiftDetailsActivity::class.java.simpleName}ShiftId $shiftId")
            DayShiftDetailsActivity.start(this, ShiftDetailsForDateRequest  (shiftId,it?.day,it?.dayName))

        }

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        binding.rv.apply {
            this.layoutManager = layoutManager
            this.adapter = shiftDetailsAdapter
        }

    }

    companion object {
        const val SHIFT_ID = "shiftId"
        fun start(context: Context?, id: Int) {
            context?.startActivity(
                Intent(context, ShiftDetailsActivity::class.java).putExtra(SHIFT_ID, id)
            )
        }
    }
}