package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogShiftsFilterBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.ShiftFilterAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ShiftFilter

class ShiftsFilterDialog(val context: Context,val  selectedFilter: Int?) {

    private var dialog: BottomSheetDialog? = null
    private var binding: DialogShiftsFilterBinding? = null


    fun showDialog(mCallback: ((ShiftFilter?) -> Unit)? =null) {
        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_shifts_filter, null, false
        )

        dialog?.setContentView(binding?.root!!)


        binding?.rv.apply {
            this?.layoutManager = GridLayoutManager(context, 2)
            this?.adapter = ShiftFilterAdapter(context, ShiftFilter.getFilters(context,selectedFilter)) {
                mCallback?.invoke(it)
                dialog?.dismiss()
            }
        }

        binding?.close?.setOnClickListener {
            dialog?.dismiss()
        }

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (dialog?.isShowing == false)
            dialog?.show()
    }

}