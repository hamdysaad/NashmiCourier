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

class SelectCurrencyDialog : CurrencyAdapter.OnItemClickListener {

    interface SelectCurrencyListener {
        fun onSelectCurrency(currency: CurrencyItem)
    }

    var mListener: SelectCurrencyListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CurrencyAdapter? = null
    private var currencies = ArrayList<CurrencyItem>()
    var activity: Activity? = null
    var context: Context? = null
    var application: Application? = null

    //    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null


    fun showDialog(activity: Activity,
                   context: Context,
                   listener: SelectCurrencyListener) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_select_currency)
        mListener = listener
        this.activity = activity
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
        getCurrencies()
    }

    private fun getCurrencies() {
        val model = CurrencyViewModel()
        model.getAvailableCurrencies()
        model.currenciesLiveData.observe(activity, Observer {
            currencies.addAll(it)
            ordersNumberAdapter!!.notifyDataSetChanged()
        })
    }

    private fun initAdapter() {
        currencies.clear()
        layoutManager = LinearLayoutManager(activity!!)
        ordersNumberAdapter = CurrencyAdapter(currencies, activity!!, this)
        dialog!!.rvCompensationOrderNumbers.layoutManager = layoutManager
        dialog!!.rvCompensationOrderNumbers.setHasFixedSize(true)
        dialog!!.rvCompensationOrderNumbers.adapter = ordersNumberAdapter
    }

    override fun onItemClick(pos: Int) {
        val currencyItem = currencies[pos]
        mListener!!.onSelectCurrency(currencyItem)
        dialog!!.dismiss()

    }


}

private fun <T> MutableLiveData<T>.observe(activity: Activity?, observer: Observer<T>) {
    TODO("Not yet implemented")

}

