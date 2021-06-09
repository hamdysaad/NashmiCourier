package com.mnasat.nashmi.courier.presentation.citiesandregions

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.domain.models.responses.City
import com.mnasat.nashmi.courier.domain.models.responses.CitiesList
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_final_regions.*

object FinalRegionsDialog {

    var dialog: BottomSheetDialog? = null

    var adapterAreas: RegionsAdapter? = null
    var adapterCities: CitiesAdapter? = null


    fun showDialog(
        context: Context,
        citiesList: List<CitiesList>?,
        callback: ((Pair<CitiesList?, City?>) -> Unit)? = null
    ) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_final_regions)

        adapterAreas = RegionsAdapter()
        adapterCities = CitiesAdapter()

        dialog?.rv_regions?.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(context)

        dialog?.iv_back_dialog?.setOnClickListener {
            dialog?.rv_regions?.adapter = adapterAreas
            dialog?.tvSelectedRegion?.text = "${context.getString(R.string.ksa)}"
            dialog?.iv_back_dialog?.visibility = View.GONE

        }

        adapterAreas?.setItems(citiesList ?: return)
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
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (dialog?.isShowing == false)
            dialog?.show()

    }
}
