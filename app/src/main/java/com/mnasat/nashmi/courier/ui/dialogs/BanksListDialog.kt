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
import com.mnasat.nashmi.courier.adapters.BanksListAdapter
import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.model.banks_list.Response
import com.mnasat.nashmi.courier.model.regions.City
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 10/03/2018.
 */

class BanksListDialog : BanksListAdapter.OnBankListAdapterItemClick {

    override fun onBankListItemClick(bankName: String, bankId: String) {
        myListener!!.onBankListInteraction(bankName,bankId)
        dialog?.dismiss()
    }

    interface OnBanksListInteractListener {
        fun onBankListInteraction(bankName: String,bankId: String)
    }

    var dialog: Dialog? = null
    private var etSearch: EditText? = null
    private var banksList: androidx.recyclerview.widget.RecyclerView? = null
    var myListener: OnBanksListInteractListener? = null
    var context: Context? = null
    var adapter: BanksListAdapter? = null
    var id: Int = 1
    var banksArrayListData: ArrayList<Response> = ArrayList()

    fun showBanksDialog(banksListData: List<Response>, activity: Activity, onBanksListInteractListener: OnBanksListInteractListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.banks_list_layout)
        dialog?.setCancelable(true)

        banksArrayListData.addAll(banksListData)
        etSearch = dialog?.findViewById(R.id.etSearch)
        banksList = dialog?.findViewById(R.id.banksList)
        banksList?.setHasFixedSize(true)
        banksList?.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        this.myListener = onBanksListInteractListener
        adapter = BanksListAdapter(banksArrayListData , this)
        banksList?.adapter = adapter

        RxTextView.textChanges(etSearch!!).debounce(0, TimeUnit.SECONDS)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe {
                    if (etSearch!!.text.toString().isNotEmpty()) {
                        adapter?.getFilter()?.filter(it)
                    }else{
                        banksArrayListData.clear()
                        banksArrayListData.addAll(banksListData)
                        adapter?.notifyDataSetChanged()
                    }
                }
        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }
}
