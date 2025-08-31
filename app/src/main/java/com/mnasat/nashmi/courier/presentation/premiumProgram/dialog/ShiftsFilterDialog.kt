package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import base.coreresource.BaseStyles
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogShiftsFilterBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ShiftFilterAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ShiftFilter
import com.mnasat.nashmi.courier.presentation.utiles.textColor

class ShiftsFilterDialog(val context: Context, var selectedFilter: Int?) {

    private var dialog: BottomSheetDialog? = null
    private var binding: DialogShiftsFilterBinding? = null


    fun showDialog(mCallback: ((Int?) -> Unit)? = null) {
        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_shifts_filter, null, false
        )

        dialog?.setContentView(binding?.root!!)




        binding?.reset?.setOnClickListener {
            selectedFilter = null
            refresh()
        }

        binding?.done?.setOnClickListener {
            mCallback?.invoke(selectedFilter)
            dialog?.dismiss()
        }

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setWindowAnimations(BaseStyles.DialogAnimationSlideUp)

        refresh()


        if (dialog?.isShowing == false)
            dialog?.show()
    }

    private fun initAdapter() {
        binding?.rv.apply {
            this?.layoutManager = GridLayoutManager(context, 2)
            this?.adapter =
                ShiftFilterAdapter(context, ShiftFilter.getFilters(context, selectedFilter)) {
                    selectedFilter = it?.type
                    refresh()
                }
        }
    }

    private fun refresh() {
        initAdapter()
        updateUI()
    }

    private fun updateUI() {
        binding?.reset?.apply {
            isClickable = canReset()
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (canReset()) R.color.outer_space else R.color.lightgray
                )
            )
        }

    }

    private fun canReset() = selectedFilter != null

}