package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.Window
import android.widget.EditText

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.City
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.RegionResponse

/**
 * Created by Shehab on 10/03/2018.
 */

class RegionsCustomDialog : RegionsListAdapter.RegionItemListener {

    override fun onRegionItemClick(position: Int, regionObject: RegionResponse) {
        myListener!!.regionCities(regionObject)
        dialog?.dismiss()
    }


    interface RegionsListener {
        fun regionCities(regionObject: RegionResponse)
    }

    var dialog: Dialog? = null
    private var etSearch: EditText? = null
    private var regionList: RecyclerView? = null
    var region: RegionResponse = RegionResponse()

    var myListener: RegionsListener? = null

    var context: Context? = null
    var id: Int = 1

    fun showRegionDialog(regionListData: List<RegionResponse>, activity: Activity, regionsListener: RegionsListener) {
        initWidgets(activity, regionsListener)
        regionList?.adapter = RegionsListAdapter(regionListData, this)
        showDialog()
    }


    fun showCitiesDialog(cityListData: List<City>, activity: Activity, regionsListener: RegionsListener) {
        initWidgets(activity, regionsListener)
//        regionList?.adapter = RegionsListAdapter(regionListData, this)
        showDialog()
    }

    fun initWidgets(activity: Activity, regionsListener: RegionsListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.regions_layout)
        dialog?.setCancelable(true)
        etSearch = dialog?.findViewById(R.id.etSearch)
        regionList = dialog?.findViewById(R.id.regionList)
        regionList?.setHasFixedSize(true)
        regionList?.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        this.myListener = regionsListener
    }

    fun showDialog() {
        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }
}
