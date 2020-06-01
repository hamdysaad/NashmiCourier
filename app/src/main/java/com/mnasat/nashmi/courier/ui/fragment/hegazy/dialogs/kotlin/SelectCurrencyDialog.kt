package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs.kotlin

import android.app.Activity
import android.app.Application
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.currency.CurrencyAdapter
import com.mnasat.nashmi.courier.model.currency.CurrencyItem
import com.mnasat.nashmi.courier.viewmodel.CurrencyViewModel
import kotlinx.android.synthetic.main.dialog_compensation_order_number.*
import kotlinx.android.synthetic.main.dialog_select_currency.*

class SelectCurrencyDialog : CurrencyAdapter.OnItemClickListener {

    interface SelectCurrencyListener {
        fun onSelectCurrency(currency: CurrencyItem)
    }

    var mListener: SelectCurrencyListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CurrencyAdapter? = null
    private var currencies = ArrayList<CurrencyItem>()
    var context: Context? = null
    var application: Application? = null

    //    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null


    // todo activity is redundant, context is used here
    fun showDialog(context: Context,
                   currencyList:ArrayList<CurrencyItem>,
                   listener: SelectCurrencyListener) {
        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_select_currency)
        mListener = listener
        this.currencies = currencyList
        this.context = context
//        ownerFragment = fragment

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
        initAdapter()
    }



    private fun initAdapter() {
        layoutManager = LinearLayoutManager(context!!)
        ordersNumberAdapter = CurrencyAdapter(currencies, context!!, this)
        dialog!!.rvSelectCurrency.layoutManager = layoutManager
        dialog!!.rvSelectCurrency.setHasFixedSize(true)
        dialog!!.rvSelectCurrency.adapter = ordersNumberAdapter
    }

    override fun onItemClick(pos: Int) {
        val currencyItem = currencies[pos]
        mListener!!.onSelectCurrency(currencyItem)
        dialog!!.dismiss()

    }


}


