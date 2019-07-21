package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.Window
import android.widget.EditText
import com.jakewharton.rxbinding.widget.RxTextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.model.regions.City
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 10/03/2018.
 */

class RegionsCustomDialog : RegionsListAdapter.RegionItemListener {
    override fun onCitiesItemClick(position: Int, regionObject: RegionResponse, type: Int) {
        myListener!!.regionCities(regionObject, position, type)
        dialog?.dismiss()
    }

    override fun onRegionItemClick(position: Int, regionObject: RegionResponse, type: Int) {
        myListener!!.regionCities(regionObject, position, type)
        dialog?.dismiss()
    }

    interface RegionsListener {
        fun regionCities(regionObject: RegionResponse, position: Int, type: Int)
    }

    var dialog: Dialog? = null
    private var etSearch: EditText? = null
    private var regionList: androidx.recyclerview.widget.RecyclerView? = null
    var region: RegionResponse = RegionResponse()
    var myListener: RegionsListener? = null
    var context: Context? = null
    var adapter: RegionsListAdapter? = null
    var id: Int = 1
    var mType = 0;
    var regionArrayListData: ArrayList<RegionResponse> = ArrayList()
    //type = 1 --->Regions
    //type = 2 --->Cities
    fun showRegionDialog(regionListData: List<RegionResponse>, activity: Activity, type: Int, regionsListener: RegionsListener) {
        mType = type
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.regions_layout)
        dialog?.setCancelable(true)

        regionArrayListData.addAll(regionListData)
        etSearch = dialog?.findViewById(R.id.etSearch)
        regionList = dialog?.findViewById(R.id.regionList)
        regionList?.setHasFixedSize(true)
        regionList?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context, androidx.recyclerview.widget.LinearLayoutManager.VERTICAL, false)
        this.myListener = regionsListener
        adapter = RegionsListAdapter(regionArrayListData!!, mType, this)
        regionList?.adapter = adapter

        RxTextView.textChanges(etSearch!!).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    if (etSearch!!.text.toString().isNotEmpty()) {
                        adapter?.getFilter()?.filter(it)
                    }else{
                        regionArrayListData.clear()
                        regionArrayListData.addAll(regionListData)
                        adapter?.notifyDataSetChanged()
                    }
                }
        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }
}
