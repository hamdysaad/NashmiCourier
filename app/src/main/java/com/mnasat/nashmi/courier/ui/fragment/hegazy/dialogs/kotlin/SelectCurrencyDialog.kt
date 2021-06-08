package com.mnasat.nashmi.courier.ui.fragment.hegazy.dialogs.kotlin

import android.app.Application
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.currency.CurrencyAdapter
import com.mnasat.nashmi.courier.model.currency.CurrenciesResponse
import kotlinx.android.synthetic.main.dialog_select_currency.*

class SelectCurrencyDialog : CurrencyAdapter.OnItemClickListener {

    interface SelectCurrencyListener {
        fun onSelectCurrency(currency: CurrenciesResponse, pos: Int)
    }

    var mListener: SelectCurrencyListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CurrencyAdapter? = null
    private var currencies = ArrayList<CurrenciesResponse>()
    var context: Context? = null
    var application: Application? = null

    //    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null


    fun showDialog(context: Context,
                   currencyList:ArrayList<CurrenciesResponse>,
                   listener: SelectCurrencyListener,
                    selectedItemInAdapter: String) {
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
        initAdapter(selectedItemInAdapter)
    }



    private fun initAdapter(selectedItemInAdapter: String) {
        layoutManager = LinearLayoutManager(context!!)
        ordersNumberAdapter = CurrencyAdapter(currencies, context!!, this, selectedItemInAdapter)
        dialog!!.rvSelectCurrency.layoutManager = layoutManager
        dialog!!.rvSelectCurrency.adapter = ordersNumberAdapter
    }

    override fun onItemClick(pos: Int) {
        if (currencies.isNotEmpty()) {
            val currencyItem = currencies[pos]
            mListener!!.onSelectCurrency(currencyItem, pos)
            Log.d("SelectedPosition ", "in dialog " + pos.toString())
            dialog!!.dismiss()
        }

    }


}


