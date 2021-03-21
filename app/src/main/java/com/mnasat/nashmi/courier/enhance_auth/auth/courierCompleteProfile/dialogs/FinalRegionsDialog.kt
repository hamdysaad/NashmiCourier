package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.City
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.FinalCitiesAdapter
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.Response
import kotlinx.android.synthetic.main.dialog_final_regions.*

object FinalRegionsDialog {

    var dialog: BottomSheetDialog? = null

    var adapterAreas: FinalAreasAdapter? = null
    var adapterCities: FinalCitiesAdapter? = null


    fun showDialog(
            context: Context,
            response: List<Response>?,
            callback: ((Pair<Response?, City?>) -> Unit)? = null
    ) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_final_regions)

        adapterAreas = FinalAreasAdapter()
        adapterCities = FinalCitiesAdapter()

        dialog?.rv_regions?.layoutManager =
                androidx.recyclerview.widget.LinearLayoutManager(context)

        dialog?.iv_back_dialog?.setOnClickListener {
            dialog?.rv_regions?.adapter = adapterAreas
            dialog?.tvSelectedRegion?.text = "${context.getString(R.string.ksa)}"
            dialog?.iv_back_dialog?.visibility = View.GONE

        }

        adapterAreas?.setItems(response ?: return)
        dialog?.rv_regions?.adapter = adapterAreas

        adapterAreas?.setCallback { area ->
            dialog?.iv_back_dialog?.visibility = View.VISIBLE
            dialog?.tvSelectedRegion?.text = "${context.getString(R.string.ksa)}, ${area?.name},"
            adapterCities?.setCities(area?.cities ?: return@setCallback)
            dialog?.rv_regions?.adapter = adapterCities
            adapterCities?.setCallback { city ->
                dialog?.dismiss()
                callback?.invoke(Pair(area, city))
            }
        }


        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        //window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(base.shgardi.basestructure.R.style.DialogAnimationSlideUp)

        if (dialog?.isShowing == false)
            dialog?.show()

    }
}
