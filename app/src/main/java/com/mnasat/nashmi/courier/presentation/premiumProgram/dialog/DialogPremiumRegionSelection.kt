package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogPremiumRegionSelectionBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.adapter.GenericSelectionAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import kotlinx.android.synthetic.main.dialog_premium_region_selection.*

class DialogPremiumRegionSelection {

    var dialog: BottomSheetDialog? = null
    var adapterRegions: GenericSelectionAdapter? = null
    var binding: DialogPremiumRegionSelectionBinding? = null


    fun showDialog(
        context: Context,
        list: List<BaseRegion>? = emptyList(),
        mCallback: ((BaseRegion) -> Unit)? = null
    ) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_premium_region_selection)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_premium_region_selection, null, false
        )

        dialog?.setContentView(binding?.root!!)


        adapterRegions =
            GenericSelectionAdapter(list?.map { it.toItemSelection() }
                ?: emptyList()) { itemSelection ->
                list?.firstOrNull { it.id == itemSelection.id.toIntOrNull() }
                    ?.let { mCallback?.invoke(it) }
                dialog?.dismiss()
            }

        binding?.rvRegions?.layoutManager = LinearLayoutManager(context)
        dialog?.rvRegions?.adapter = adapterRegions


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